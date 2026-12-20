package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String testMessage = "test info message";

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addInfo(mockContext, testMessage);

        // Assert: a single InfoStatus was added with the correct message and origin
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());

        // The origin should be an instance of ConfigurationWatchListUtil (the class that created the status)
        Object origin = ((InfoStatus) capturedStatus).getOrigin();
        assertTrue("Origin should be an instance of ConfigurationWatchListUtil",
                origin instanceof ConfigurationWatchListUtil);
        // Optional stricter check: compare the exact class
        assertEquals("Origin's class should be ConfigurationWatchListUtil",
                ConfigurationWatchListUtil.class, origin.getClass());
    }
}
