package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SBDTest {

    @Test
    public void testAdd() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare manager, mock status and a mock listener
        // -----------------------------------------------------------------
        BasicStatusManager manager = new BasicStatusManager();

        Status mockStatus = Mockito.mock(Status.class);
        // give the status a distinct level so we can verify level handling
        Mockito.when(mockStatus.getLevel()).thenReturn(300);

        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener); // register listener

        // -----------------------------------------------------------------
        // 2. Add a single status and verify basic behaviour
        // -----------------------------------------------------------------
        manager.add(mockStatus);

        // listener must be notified exactly once
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(mockStatus);

        // use reflection to inspect private fields
        Field countField = BasicStatusManager.class.getDeclaredField("count");
        countField.setAccessible(true);
        assertEquals(1, countField.getInt(manager));

        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        assertEquals(300, levelField.getInt(manager));

        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(manager);
        assertEquals(1, statusList.size());
        assertSame(mockStatus, statusList.get(0));

        // -----------------------------------------------------------------
        // 3. Add enough statuses to overflow the header buffer and verify
        //    that excess entries go to the tail buffer (CyclicBuffer)
        // -----------------------------------------------------------------
        // obtain the constant MAX_HEADER_COUNT via reflection
        Field maxHeaderField = BasicStatusManager.class.getDeclaredField("MAX_HEADER_COUNT");
        maxHeaderField.setAccessible(true);
        int maxHeader = (int) maxHeaderField.get(null);

        // add (maxHeader + 2) more statuses (total will be maxHeader+3)
        for (int i = 0; i < maxHeader + 2; i++) {
            Status extra = Mockito.mock(Status.class);
            Mockito.when(extra.getLevel()).thenReturn(100);
            manager.add(extra);
        }

        // after the loop the header list must contain exactly MAX_HEADER_COUNT entries
        assertEquals(maxHeader, statusList.size());

        // the tail buffer must contain the overflow entries (2 in this case)
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);
        assertEquals(2, tailBuffer.length());

        // also verify that the listener received the correct total number of callbacks
        // (1 from step 2 + maxHeader + 2 from the loop)
        int expectedCalls = 1 + (maxHeader + 2);
        Mockito.verify(mockListener, Mockito.times(expectedCalls)).addStatusEvent(Mockito.any(Status.class));
    }
}
