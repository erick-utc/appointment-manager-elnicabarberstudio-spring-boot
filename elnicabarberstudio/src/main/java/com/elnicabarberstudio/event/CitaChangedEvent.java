package com.elnicabarberstudio.event;

import com.elnicabarberstudio.model.Citas;
import org.springframework.context.ApplicationEvent;

/**
 * Event fired whenever a Cita is created, updated, or deleted
 */
public class CitaChangedEvent extends ApplicationEvent {

    private final Citas cita;
    private final ChangeType changeType;

    public enum ChangeType {
        CREATED, UPDATED, DELETED
    }

    public CitaChangedEvent(Object source, Citas cita, ChangeType changeType) {
        super(source);
        this.cita = cita;
        this.changeType = changeType;
    }

    public Citas getCita() {
        return cita;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    @Override
    public String toString() {
        return "CitaChangedEvent{" +
                "cita=" + cita.getId() +
                ", changeType=" + changeType +
                '}';
    }
}
