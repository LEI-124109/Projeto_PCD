package events.sensor;

import descricao.Area;

import events.Event;

public abstract class SensorEvent extends Event {

    public abstract float getValue();

    protected SensorEvent(Area area) {
        super(area);
    }
}
