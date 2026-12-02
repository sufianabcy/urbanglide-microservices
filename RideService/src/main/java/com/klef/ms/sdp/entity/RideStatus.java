package com.klef.ms.sdp.entity;

// REQUESTED -> ACCEPTED -> IN_PROGRESS -> COMPLETED -> PAID, and CANCELLED from REQUESTED or ACCEPTED
public enum RideStatus {
    REQUESTED, ACCEPTED, IN_PROGRESS, COMPLETED, PAID, CANCELLED;

    public boolean canMoveTo(RideStatus next) {
        return switch (this) {
            case REQUESTED -> next == ACCEPTED || next == CANCELLED;
            case ACCEPTED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED;
            case COMPLETED -> next == PAID;
            case PAID, CANCELLED -> false;
        };
    }
}
