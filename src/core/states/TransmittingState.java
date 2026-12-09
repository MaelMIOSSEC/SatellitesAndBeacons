package core.states;

import core.elements.*;

import java.util.ArrayList;

public class TransmittingState implements BeaconState {

    @Override
    public void update(Beacon beacon, double timeStep, Board board, double nextElapsed) {
        for (BoardElement boardElement : board.getBoardElements()) {
            if (!(boardElement instanceof Satellite sat)) continue;
            if (Boolean.FALSE.equals(sat.getAvailable())) continue;

            double satX = sat.getPosition().getX();
            double beaconX = beacon.getPosition().getX();
            if (Math.abs(satX - beaconX) <= sat.getCommunicationRange()) {
                sat.setMeasures(beacon.getMeasures());

                beacon.setMeasures(new ArrayList<>());
                beacon.setState(new TopDownState());

                break;
            }
        }
    }
}
