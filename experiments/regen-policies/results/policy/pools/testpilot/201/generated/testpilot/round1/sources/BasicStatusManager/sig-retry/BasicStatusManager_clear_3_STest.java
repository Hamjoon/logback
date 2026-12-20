package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#clear()}.
 */
public class BasicStatusManager_clear_3_STest {

    @Test
    public void testClear() {
        // create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // add a status and verify it is recorded and the listener is notified
        Status first = new InfoStatus("first message", null);
        manager.add(first);
        assertThat(manager.getCopyOfStatusList().size(), Matchers.is(1));
        Mockito.verify(listener).addStatusEvent(first);

        // clear the manager – the status buffer should be empty but the listener stays registered
        manager.clear();
        assertTrue(manager.getCopyOfStatusList().isEmpty());

        // add another status after clear and verify normal behaviour resumes
        Status second = new WarnStatus("second message", null);
        manager.add(second);
        assertThat(manager.getCopyOfStatusList().size(), Matchers.is(1));
        Mockito.verify(listener).addStatusEvent(second);
    }
}
