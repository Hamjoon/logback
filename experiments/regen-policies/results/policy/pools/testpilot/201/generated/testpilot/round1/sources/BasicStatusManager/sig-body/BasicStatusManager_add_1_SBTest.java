package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the behaviour of {@link BasicStatusManager#add(Status)}.
 * The test verifies that:
 * <ul>
 *   <li>registered {@link StatusListener}s are notified</li>
 *   <li>the internal count is incremented</li>
 *   <li>the manager's level reflects the highest status level seen so far</li>
 *   <li>added statuses are stored in the manager's status list</li>
 * </ul>
 */
public class BasicStatusManager_add_1_SBTest {

    @Test
    public void testAdd() {
        // create the manager under test
        BasicStatusManager manager = new BasicStatusManager();

        // -----------------------------------------------------------------
        // 1. Register a mock listener and verify it receives events
        // -----------------------------------------------------------------
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener); // StatusManager API: add(StatusListener)

        // -----------------------------------------------------------------
        // 2. Add a first status (INFO) and check state
        // -----------------------------------------------------------------
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getMessage()).thenReturn("first info");

        manager.add(infoStatus);

        // listener should have been called exactly once with the info status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(infoStatus);

        // internal counters/level must reflect the addition
        assertEquals("count after first add", 1, manager.getCount());
        assertEquals("level after first add", Status.INFO, manager.getLevel());

        // the status list must contain the added status
        assertThat("status list after first add", manager.getCopyOfStatusList(),
                Matchers.hasItem(infoStatus));

        // -----------------------------------------------------------------
        // 3. Add a second status (ERROR) – higher level – and re‑check
        // -----------------------------------------------------------------
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getMessage()).thenReturn("second error");

        manager.add(errorStatus);

        // listener should have been called once for each status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(infoStatus);
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(errorStatus);

        // count must be 2 and level must have been upgraded to ERROR
        assertEquals("count after second add", 2, manager.getCount());
        assertEquals("level after second add", Status.ERROR, manager.getLevel());

        // both statuses must be present in the status list
        assertThat("status list after second add", manager.getCopyOfStatusList(),
                Matchers.hasItems(infoStatus, errorStatus));
    }
}
