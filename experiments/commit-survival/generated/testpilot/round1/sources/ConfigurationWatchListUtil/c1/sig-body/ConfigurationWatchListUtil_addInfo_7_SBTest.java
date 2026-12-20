package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String testMessage = "test info message";

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addInfo(mockContext, testMessage);

        // Assert: verify that a single InfoStatus with the correct message was added
        verify(mockStatusManager, times(1)).add(argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                // Must be an InfoStatus and contain the exact message we supplied
                return status instanceof InfoStatus && testMessage.equals(status.getMessage());
            }

            @Override
            public String toString() {
                return "InfoStatus with message \"" + testMessage + "\"";
            }
        }));
    }
}
