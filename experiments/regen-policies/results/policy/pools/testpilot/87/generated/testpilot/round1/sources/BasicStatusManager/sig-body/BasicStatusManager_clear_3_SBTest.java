package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link BasicStatusManager#clear()} method.
 */
public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a manager and add a few status objects
        BasicStatusManager manager = new BasicStatusManager();
        Status s1 = new InfoStatus("first message", this);
        Status s2 = new InfoStatus("second message", this);
        manager.add(s1);
        manager.add(s2);

        // Verify that the manager holds the added statuses
        assertEquals("pre‑condition: count must be 2", 2, manager.getCount());
        assertEquals("pre‑condition: list size must be 2", 2, manager.getCopyOfStatusList().size());

        // Act: clear the manager
        manager.clear();

        // Assert: count and list are reset
        assertEquals("after clear: count must be 0", 0, manager.getCount());
        assertTrue("after clear: status list must be empty", manager.getCopyOfStatusList().isEmpty());

        // Assert: the internal tail buffer is also cleared.
        // The tail buffer is a private field; we reach it via reflection.
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ch.qos.logback.core.helpers.CyclicBuffer<Status> tailBuffer =
                (ch.qos.logback.core.helpers.CyclicBuffer<Status>) tailBufferField.get(manager);
        assertEquals("after clear: tail buffer must be empty", 0, tailBuffer.length());
    }
}
