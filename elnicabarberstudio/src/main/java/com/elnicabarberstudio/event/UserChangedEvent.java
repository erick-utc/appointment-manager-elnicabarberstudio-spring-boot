package com.elnicabarberstudio.event;

import com.elnicabarberstudio.model.User;
import org.springframework.context.ApplicationEvent;

/**
 * Event fired whenever a User is created, updated, or deleted
 */
public class UserChangedEvent extends ApplicationEvent {

    private final User user;
    private final ChangeType changeType;

    public enum ChangeType {
        CREATED, UPDATED, DELETED
    }

    public UserChangedEvent(Object source, User user, ChangeType changeType) {
        super(source);
        this.user = user;
        this.changeType = changeType;
    }

    public User getUser() {
        return user;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    @Override
    public String toString() {
        return "UserChangedEvent{" +
                "userId=" + user.getId() +
                ", changeType=" + changeType +
                '}';
    }
}
