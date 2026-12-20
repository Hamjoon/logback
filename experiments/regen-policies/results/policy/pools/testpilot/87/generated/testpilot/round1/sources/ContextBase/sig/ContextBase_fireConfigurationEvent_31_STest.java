package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextBase_fireConfigurationEvent_31_STest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange – a fresh ContextBase and a normal listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener normalListener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(normalListener);

        // A simple configuration event (source can be the test class itself)
        ConfigurationEvent event = new ConfigurationEvent(this, "test-event", null);

        // Act – fire the event once, only the normal listener is present
        context.fireConfigurationEvent(event);

        // Assert – the normal listener received the event exactly once
        Mockito.verify(normalListener, Mockito.times(1)).onConfigurationEvent(event);

        // The status manager should contain no error/info statuses at this point
        StatusManager sm = context.getStatusManager();
        List<Status> initialStatuses = sm.getCopyOfStatusList();
        assertTrue("No statuses should be recorded when listeners succeed", initialStatuses.isEmpty());

        // Arrange – a second listener that throws an exception when notified
        ConfigurationEventListener badListener = Mockito.mock(ConfigurationEventListener.class);
        Mockito.doThrow(new RuntimeException("boom")).when(badListener).onConfigurationEvent(Mockito.any(ConfigurationEvent.class));
        context.addConfigurationEventListener(badListener);

        // Act – fire the event again; both listeners will be invoked
        context.fireConfigurationEvent(event);

        // Assert – normal listener is invoked a second time
        Mockito.verify(normalListener, Mockito.times(2)).onConfigurationEvent(event);
        // bad listener should have been invoked once (the second fire)
        Mockito.verify(badListener, Mockito.times(1)).onConfigurationEvent(event);

        // The status manager must now contain an InfoStatus describing the exception
        List<Status> afterExceptionStatuses = sm.getCopyOfStatusList();
        assertThat("At least one status should be recorded after exception", afterExceptionStatuses, hasSize(greaterThanOrEqualTo(1)));

        // Find an InfoStatus whose message mentions the bad listener class name
        boolean foundInfo = afterExceptionStatuses.stream()
                .anyMatch(s -> s instanceof InfoStatus &&
                        s.getMessage().contains(badListener.getClass().getName()));
        assertTrue("An InfoStatus describing the listener exception should be present", foundInfo);
    }
}
