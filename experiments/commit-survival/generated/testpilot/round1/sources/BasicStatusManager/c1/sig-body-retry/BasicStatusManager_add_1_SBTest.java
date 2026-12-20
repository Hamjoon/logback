package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SBTest {

    @Test
    public void testAdd() throws Exception {
        // -----------------------------------------------------------------
        // Setup manager and a mock listener to verify fireStatusAddEvent()
        // -----------------------------------------------------------------
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        // StatusManager defines add(StatusListener)
        manager.add(mockListener);

        // -----------------------------------------------------------------
        // Mock a Status instance
        // -----------------------------------------------------------------
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.getLevel()).thenReturn(200); // WARN level

        // -----------------------------------------------------------------
        // Capture initial private fields via reflection
        // -----------------------------------------------------------------
        Field countField = BasicStatusManager.class.getDeclaredField("count");
        countField.setAccessible(true);
        int initialCount = (int) countField.get(manager);

        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        int initialLevel = (int) levelField.get(manager);

        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> statusList = (CyclicBuffer<Status>) statusListField.get(manager);

        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);

        // -----------------------------------------------------------------
        // Add a single status and verify behaviour
        // -----------------------------------------------------------------
        manager.add(mockStatus);

        // listener should have been notified exactly once
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(mockStatus);

        // count must have increased by one
        int afterCount = (int) countField.get(manager);
        assertEquals(initialCount + 1, afterCount);

        // level must be updated to the status level (since initialLevel is 0)
        int afterLevel = (int) levelField.get(manager);
        assertEquals(mockStatus.getLevel(), afterLevel);

        // statusList should contain the newly added status (length == 1)
        assertEquals(1, statusList.length());
        assertSame(mockStatus, statusList.get(0));

        // tailBuffer must still be empty
        assertEquals(0, tailBuffer.length());

        // -----------------------------------------------------------------
        // Now test the overflow logic (MAX_HEADER_COUNT)
        // -----------------------------------------------------------------
        Field maxHeaderField = BasicStatusManager.class.getDeclaredField("MAX_HEADER_COUNT");
        maxHeaderField.setAccessible(true);
        int maxHeader = (int) maxHeaderField.get(null);

        // Add (maxHeader) more statuses so that we exceed the header limit by one
        for (int i = 0; i < maxHeader; i++) {
            Status extra = Mockito.mock(Status.class);
            Mockito.when(extra.getLevel()).thenReturn(100); // INFO level
            manager.add(extra);
        }

        // After adding maxHeader+1 total statuses:
        // - statusList length must be exactly MAX_HEADER_COUNT
        // - tailBuffer length must be 1 (the last overflowed status)
        assertEquals(maxHeader, statusList.length());
        assertEquals(1, tailBuffer.length());

        // Total count must be initialCount + 1 (first add) + maxHeader
        int finalCount = (int) countField.get(manager);
        assertEquals(initialCount + 1 + maxHeader, finalCount);
    }
}
