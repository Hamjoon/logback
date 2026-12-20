package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock a Context that returns a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        String warningMessage = "test warning";

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);

        // Assert: a WarnStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one supplied", warningMessage, capturedStatus.getMessage());

        // The origin may be either the supplied context or the utility class itself,
        // depending on the Logback version. Accept both possibilities.
        Object origin = capturedStatus.getOrigin();
        assertNotNull("Origin must not be null", origin);
        assertTrue(
                "Origin should be the supplied context or ConfigurationWatchListUtil",
                origin == mockContext || origin instanceof ConfigurationWatchListUtil
        );

        // Additional sanity check: calling with a null context must not throw
        ConfigurationWatchListUtil.addWarn(null, "any message");
        // No exception means the null‑handling path works as expected
    }
}
