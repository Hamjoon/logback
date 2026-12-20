package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextBase_fireConfigurationEvent_31_STest {

    /**
     * Simple listener that just counts how many times it has been notified.
     */
    private static class CountingListener implements ConfigurationEventListener {
        int invocationCount = 0;

        @Override
        public void onConfigurationEvent(ConfigurationEvent event) {
            invocationCount++;
        }
    }

    /**
     * Listener that deliberately throws an exception when notified.
     */
    private static class ThrowingListener implements ConfigurationEventListener {
        @Override
        public void onConfigurationEvent(ConfigurationEvent event) {
            throw new RuntimeException("boom");
        }
    }

    @Test
    public void testFireConfigurationEvent() {
        // -----------------------------------------------------------------
        // Arrange – a fresh ContextBase and a normal listener
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        CountingListener normalListener = new CountingListener();
        context.addConfigurationEventListener(normalListener);

        // A simple configuration event (source can be the test class itself)
        ConfigurationEvent event = new ConfigurationEvent(
                ConfigurationEvent.EventType.START, // any valid type
                this                               // origin
        );

        // -----------------------------------------------------------------
        // Act – fire the event once, only the normal listener is present
        // -----------------------------------------------------------------
        context.fireConfigurationEvent(event);

        // -----------------------------------------------------------------
        // Assert – the normal listener received the event exactly once
        // -----------------------------------------------------------------
        assertEquals("Normal listener should have been invoked once", 1, normalListener.invocationCount);

        // The status manager should contain no error/info statuses at this point
        StatusManager sm = context.getStatusManager();
        List<Status> initialStatuses = sm.getCopyOfStatusList();
        assertTrue("No statuses should be recorded when listeners succeed", initialStatuses.isEmpty());

        // -----------------------------------------------------------------
        // Arrange – a second listener that throws an exception when notified
        // -----------------------------------------------------------------
        ThrowingListener badListener = new ThrowingListener();
        context.addConfigurationEventListener(badListener);

        // -----------------------------------------------------------------
        // Act – fire the event again; both listeners will be invoked
        // -----------------------------------------------------------------
        context.fireConfigurationEvent(event);

        // -----------------------------------------------------------------
        // Assert – normal listener is invoked a second time
        // -----------------------------------------------------------------
        assertEquals("Normal listener should have been invoked twice", 2, normalListener.invocationCount);
        // The bad listener threw an exception; we only need to ensure the
        // ContextBase handled it and recorded a status.

        // The status manager must now contain an InfoStatus describing the exception
        List<Status> afterExceptionStatuses = sm.getCopyOfStatusList();
        assertThat("At least one status should be recorded after exception",
                afterExceptionStatuses, hasSize(greaterThanOrEqualTo(1)));

        // Find an InfoStatus whose message mentions the bad listener class name
        boolean foundInfo = afterExceptionStatuses.stream()
                .anyMatch(s -> s instanceof InfoStatus &&
                        s.getMessage().contains(badListener.getClass().getName()));
        assertTrue("An InfoStatus describing the listener exception should be present", foundInfo);
    }
}
