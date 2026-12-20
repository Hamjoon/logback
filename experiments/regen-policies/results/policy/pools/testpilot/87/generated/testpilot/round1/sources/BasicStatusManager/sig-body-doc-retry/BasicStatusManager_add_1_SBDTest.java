package ch.qos.logback.core;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicStatusManager_add_1_SBDTest {

    @Test
    public void testAdd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create manager and a mock listener to capture the fire
        // -----------------------------------------------------------------
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener); // registers the listener

        // -----------------------------------------------------------------
        // Arrange – create a mock Status with a known level
        // -----------------------------------------------------------------
        Status mockStatus = Mockito.mock(Status.class);
        // Use a level higher than the default (which is Status.DEBUG = 0)
        Mockito.when(mockStatus.getLevel()).thenReturn(Status.WARN); // WARN = 2 in logback

        // -----------------------------------------------------------------
        // Act – add the status
        // -----------------------------------------------------------------
        manager.add(mockStatus);

        // -----------------------------------------------------------------
        // Assert – the listener was notified (fireStatusAddEvent)
        // -----------------------------------------------------------------
        // In Logback the method is called addStatusEvent
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(mockStatus);

        // -----------------------------------------------------------------
        // Assert – internal count was incremented
        // -----------------------------------------------------------------
        Field countField = BasicStatusManager.class.getDeclaredField("count");
        countField.setAccessible(true);
        int count = (int) countField.get(manager);
        assertEquals("count should be 1 after a single add()", 1, count);

        // -----------------------------------------------------------------
        // Assert – level was updated to the status level
        // -----------------------------------------------------------------
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        int level = (int) levelField.get(manager);
        assertEquals("level should reflect the added status level", Status.WARN, level);

        // -----------------------------------------------------------------
        // Assert – status was stored in the header list (size < MAX_HEADER_COUNT)
        // -----------------------------------------------------------------
        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(manager);
        assertThat("statusList should contain the added status", statusList, hasItem(mockStatus));

        // -----------------------------------------------------------------
        // Assert – tail buffer is still empty
        // -----------------------------------------------------------------
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);
        assertEquals("tail buffer should be empty when header list not full", 0, tailBuffer.length());

        // -----------------------------------------------------------------
        // Additional check: when header list is full, new statuses go to tailBuffer
        // -----------------------------------------------------------------
        // Determine MAX_HEADER_COUNT (private static final)
        Field maxHeaderField = BasicStatusManager.class.getDeclaredField("MAX_HEADER_COUNT");
        maxHeaderField.setAccessible(true);
        int maxHeader = (int) maxHeaderField.get(null);

        // Fill the header list to its maximum capacity
        for (int i = 0; i < maxHeader - 1; i++) { // -1 because we already added one
            Status s = Mockito.mock(Status.class);
            // DEBUG constant may not be present in this version; use literal 0
            Mockito.when(s.getLevel()).thenReturn(0);
            manager.add(s);
        }

        // Verify header list is now at max capacity
        assertEquals("header list should be at max capacity", maxHeader, statusList.size());

        // Add one more status – it must go to the tail buffer
        Status overflowStatus = Mockito.mock(Status.class);
        Mockito.when(overflowStatus.getLevel()).thenReturn(Status.ERROR);
        manager.add(overflowStatus);

        // The overflow status should be the last element in the tail buffer
        assertEquals("tail buffer should contain exactly one element after overflow",
                1, tailBuffer.length());
        assertThat("tail buffer should now contain the overflow status",
                tailBuffer.get(tailBuffer.length() - 1), is(overflowStatus));
    }
}
