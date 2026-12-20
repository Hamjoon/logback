package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: invoke the method under test
        String testMessage = "watch list warning";
        ConfigurationWatchListUtil.addWarn(mockContext, testMessage);

        // Assert: verify that a WarnStatus was added with the correct message
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat("Added status should be a WarnStatus", capturedStatus, instanceOf(WarnStatus.class));
        assertThat("Message of the WarnStatus should match the supplied text",
                capturedStatus.getMessage(), is(testMessage));
        // The origin object is internal to ConfigurationWatchListUtil; we only assert it is non‑null
        assertNotNull("Origin of the WarnStatus should not be null", capturedStatus.getOrigin());
    }
}
