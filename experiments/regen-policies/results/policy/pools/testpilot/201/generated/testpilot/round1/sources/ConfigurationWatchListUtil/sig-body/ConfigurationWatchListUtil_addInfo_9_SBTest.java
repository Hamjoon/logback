package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addInfo_9_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        String testMessage = "test info message";

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addInfo(context, testMessage);

        // Assert: verify that an InfoStatus was added with the correct message and origin
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be an instance of InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());

        // The origin field is package‑private in ConfigurationWatchListUtil, so we can access it directly
        assertEquals("Origin should be the ORIGIN constant from ConfigurationWatchListUtil",
                ConfigurationWatchListUtil.ORIGIN, capturedStatus.getOrigin());
    }
}
