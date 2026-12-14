package events;

import descricao.Area;

public class ConfirmationEvent extends Event {

    private static final long serialVersionUID = 1L;

    public ConfirmationEvent(Area area) {
        super(area);
    }
}
