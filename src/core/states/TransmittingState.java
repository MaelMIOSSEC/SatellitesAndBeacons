package core.states;

import core.elements.*;

/**
 * Operational state in which a surfaced {@link Beacon} waits for an available {@link Satellite}
 * within communication range, transfers its stored measures to that satellite, clears its own
 * memory, and transitions to {@link TopDownState}.
 */
public class TransmittingState implements BeaconState {
    private static final double TRANSFER_RATE = 25.0;

    private Satellite targetSatellite;
    private double transferBuffer;

    public Satellite getTargetSatellite() {
        return targetSatellite;
    }

    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        if (this.targetSatellite == null) {
            for (BoardElement boardElement : board.getBoardElements()) {
                if (!(boardElement instanceof Satellite sat)) continue;
                if (!sat.getAvailable()) continue;

                if (isInRange(beacon, sat)) {
                    this.targetSatellite = sat;
                    this.targetSatellite.setAvailable(false);
                    break;
                }
            }
        }

        if (this.targetSatellite == null) {
            return;
        }

        if (!isInRange(beacon, this.targetSatellite)) {
            this.targetSatellite.setAvailable(true);
            this.targetSatellite = null;
            this.transferBuffer = 0;
            return;
        }

        this.transferBuffer += TRANSFER_RATE * timeStep;
        int toSend = Math.min((int) this.transferBuffer, beacon.getMeasures().size());

        if (toSend > 0) {
            for (int i = 0; i < toSend; i++) {
                this.targetSatellite.getMeasures().add(beacon.getMeasures().remove(0));
            }
            this.transferBuffer -= toSend;
        }

        if (beacon.getMeasures().isEmpty()) {
            this.targetSatellite.setAvailable(true);
            this.targetSatellite = null;
            this.transferBuffer = 0;
            beacon.setState(new TopDownState());
        }
    }

    private boolean isInRange(Beacon beacon, Satellite satellite) {
        double satX = satellite.getPosition().getX();
        double beaconX = beacon.getPosition().getX();
        return Math.abs(satX - beaconX) <= satellite.getCommunicationRange();
    }
}
