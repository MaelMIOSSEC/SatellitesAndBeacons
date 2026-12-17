package core.events;

import core.elements.Beacon;
import core.elements.Satellite;
import core.eventHandler.AbstractEvent;
import core.interfaces.SatellitesAndBeaconsListener;

import java.io.Serial;

/**
 * Domain event emitted whenever one or more measures are transferred from a {@link Beacon}
 * to a {@link Satellite}.
 */
public class DataTransferredEvent extends AbstractEvent {
    @Serial
    private static final long serialVersionUID = 5109936372774821519L;

    /** Beacon sending the measures. */
    private transient Beacon beacon;
    /** Satellite receiving the measures. */
    private transient Satellite satellite;
    /** Number of measures transferred in this batch. */
    private int count;

    /**
     * Creates a data transferred event originating from the transmitting beacon.
     *
     * @param beacon    transmitting beacon
     * @param satellite receiving satellite
     * @param count     number of measures transferred
     */
    public DataTransferredEvent(Beacon beacon, Satellite satellite, int count) {
        super(beacon);
        this.beacon = beacon;
        this.satellite = satellite;
        this.count = count;
    }

    /**
     * Returns the beacon that transmitted the measures.
     *
     * @return transmitting beacon
     */
    public Beacon getBeacon() {
        return beacon;
    }

    /**
     * Updates the beacon associated with this event.
     *
     * @param beacon transmitting beacon
     */
    public void setBeacon(Beacon beacon) {
        this.beacon = beacon;
    }

    /**
     * Returns the satellite that received the measures.
     *
     * @return receiving satellite
     */
    public Satellite getSatellite() {
        return satellite;
    }

    /**
     * Updates the satellite associated with this event.
     *
     * @param satellite receiving satellite
     */
    public void setSatellite(Satellite satellite) {
        this.satellite = satellite;
    }

    /**
     * Returns the number of measures transferred during this batch.
     *
     * @return transferred measure count
     */
    public int getCount() {
        return count;
    }

    /**
     * Updates the transferred measure count.
     *
     * @param count transferred measure count
     */
    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public void sendTo(Object target) {
        if (target instanceof SatellitesAndBeaconsListener listener) {
            listener.dataTransferred(this);
        }
    }
}
