package core.states;

import core.elements.*;

import java.util.ArrayList;

/**
 * Operational state in which a surfaced {@link Beacon} waits for an available {@link Satellite}
 * within communication range, transfers its stored measures to that satellite, clears its own
 * memory, and transitions to {@link TopDownState}.
 */
public class TransmittingState implements BeaconState {

    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        for (BoardElement boardElement : board.getBoardElements()) {
            if (!(boardElement instanceof Satellite sat)) continue;
            if (!sat.getAvailable()) continue;

            double satX = sat.getPosition().getX();
            double beaconX = beacon.getPosition().getX();
            if (Math.abs(satX - beaconX) <= sat.getCommunicationRange()) {
                sat.getMeasures().addAll(beacon.getMeasures());

                beacon.setMeasures(new ArrayList<>());
                beacon.setState(new TopDownState());

                break;
            }
        }
    }
}
