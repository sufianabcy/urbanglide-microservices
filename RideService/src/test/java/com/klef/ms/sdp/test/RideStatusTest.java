package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.entity.RideStatus;

// Which status changes a ride may make: REQUESTED -> ACCEPTED -> IN_PROGRESS -> COMPLETED -> PAID,
// and CANCELLED only from REQUESTED or ACCEPTED
public class RideStatusTest
{
    @Test
    void testAllowedMoves()
    {
        assertTrue(RideStatus.REQUESTED.canMoveTo(RideStatus.ACCEPTED));
        assertTrue(RideStatus.REQUESTED.canMoveTo(RideStatus.CANCELLED));
        assertTrue(RideStatus.ACCEPTED.canMoveTo(RideStatus.IN_PROGRESS));
        assertTrue(RideStatus.ACCEPTED.canMoveTo(RideStatus.CANCELLED));
        assertTrue(RideStatus.IN_PROGRESS.canMoveTo(RideStatus.COMPLETED));
        assertTrue(RideStatus.COMPLETED.canMoveTo(RideStatus.PAID));
    }

    @Test
    void testSkippingAStepIsRefused()
    {
        assertFalse(RideStatus.REQUESTED.canMoveTo(RideStatus.IN_PROGRESS));
        assertFalse(RideStatus.REQUESTED.canMoveTo(RideStatus.COMPLETED));
        assertFalse(RideStatus.ACCEPTED.canMoveTo(RideStatus.COMPLETED));
        assertFalse(RideStatus.IN_PROGRESS.canMoveTo(RideStatus.PAID));
    }

    @Test
    void testCancelOnlyBeforeTheRideStarts()
    {
        assertFalse(RideStatus.IN_PROGRESS.canMoveTo(RideStatus.CANCELLED));
        assertFalse(RideStatus.COMPLETED.canMoveTo(RideStatus.CANCELLED));
        assertFalse(RideStatus.PAID.canMoveTo(RideStatus.CANCELLED));
    }

    @Test
    void testFinishedRidesCannotMove()
    {
        for (RideStatus next : RideStatus.values())
        {
            assertFalse(RideStatus.PAID.canMoveTo(next), "PAID -> " + next);
            assertFalse(RideStatus.CANCELLED.canMoveTo(next), "CANCELLED -> " + next);
        }
    }

    @Test
    void testNoStatusMovesBackwards()
    {
        assertFalse(RideStatus.ACCEPTED.canMoveTo(RideStatus.REQUESTED));
        assertFalse(RideStatus.IN_PROGRESS.canMoveTo(RideStatus.ACCEPTED));
        assertFalse(RideStatus.COMPLETED.canMoveTo(RideStatus.IN_PROGRESS));
    }
}
