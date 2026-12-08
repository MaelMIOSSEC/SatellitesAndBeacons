package core.states;

import core.elements.*;

import java.util.ArrayList;

public class TransmittingState implements BeaconState {

    @Override
    public void update(Beacon beacon, double timeStep, Board board) {
        // No specific behavior for TransmittingState in this implementation
        for (BoardElement boardElement : board.getBoardElements()) {
            if (boardElement instanceof Satellite sat) {
                if (sat.getPosition().getX() == beacon.getPosition().getX()) {
                    beacon.rememberMovement();
                    beacon.setCapacity(0);
                    beacon.setMeasures(new ArrayList<Measure>());
                }
            }
        }
    }
}
