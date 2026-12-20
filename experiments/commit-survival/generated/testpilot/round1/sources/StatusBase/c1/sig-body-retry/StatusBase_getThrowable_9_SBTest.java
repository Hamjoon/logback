package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link StatusBase#getThrowable()}.
 */
public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // ----- scenario 1: throwable is supplied -----
        Throwable supplied = new IllegalArgumentException("supplied");
        StatusBase withThrowable = new StatusBase(0, "msg with throwable", supplied) {
            @Override
            public boolean add(Status status) { /* no‑op */ return false; }

            @Override
            public boolean remove(Status status) { /* no‑op */ return false; }

            @Override
            public List<Status> getCopyOfStatusList() { return null; }

            @Override
            public int size() { return 0; }
        };
        // The getter should return the exact same instance that was passed to the constructor.
        assertSame("getThrowable() should return the supplied throwable", supplied, withThrowable.getThrowable());

        // ----- scenario 2: no throwable (null) -----
        StatusBase withoutThrowable = new StatusBase(0, "msg without throwable", null) {
            @Override
            public boolean add(Status status) { /* no‑op */ return false; }

            @Override
            public boolean remove(Status status) { /* no‑op */ return false; }

            @Override
            public List<Status> getCopyOfStatusList() { return null; }

            @Override
            public int size() { return 0; }
        };
        // The getter should return null when no throwable was supplied.
        assertNull("getThrowable() should return null when no throwable was set", withoutThrowable.getThrowable());
    }
}
