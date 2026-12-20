package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicStatusManager_add_1_SBTest {

    @Test
    public void testAdd() throws Exception {
        // create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // first status – low level
        Status lowStatus = Mockito.mock(Status.class);
        Mockito.when(lowStatus.getLevel()).thenReturn(1);

        // second status – higher level
        Status highStatus = Mockito.mock(Status.class);
        Mockito.when(highStatus.getLevel()).thenReturn(5);

        // add both statuses
        manager.add(lowStatus);
        manager.add(highStatus);

        // verify that the listener was notified for each status
        Mockito.verify(listener).statusAdded(lowStatus);
        Mockito.verify(listener).statusAdded(highStatus);

        // ---- internal state checks via reflection ----

        // count must be 2
        Field countField = BasicStatusManager.class.getDeclaredField("count");
        countField.setAccessible(true);
        int count = (int) countField.get(manager);
        assertEquals("count should reflect number of added statuses", 2, count);

        // level must be the highest level added (5)
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        int level = (int) levelField.get(manager);
        assertEquals("level should be the highest status level added", 5, level);

        // statusList should contain both statuses (header not exceeded)
        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> statusList = (CyclicBuffer<Status>) statusListField.get(manager);
        assertThat("statusList should contain the two added statuses",
                statusList, contains(lowStatus, highStatus));

        // tailBuffer should be empty because we never exceeded MAX_HEADER_COUNT
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);
        assertEquals("tailBuffer should be empty when header limit not reached", 0, tailBuffer.size());
    }
}
