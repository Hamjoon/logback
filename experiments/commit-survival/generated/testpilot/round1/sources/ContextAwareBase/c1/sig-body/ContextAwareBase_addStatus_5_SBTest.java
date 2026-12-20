package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link ContextAwareBase#addStatus(Status)}.
 */
public class ContextAwareBase_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // ----- 1. Verify that a status is added when a context with a StatusManager is present -----
        // Create a concrete instance of ContextAwareBase via an anonymous subclass
        ContextAwareBase aware = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context
        aware.setContext(mockContext);

        // Create a real Status instance
        Status infoStatus = new InfoStatus("info message", aware);

        // Call addStatus – should delegate to the mocked StatusManager
        aware.addStatus(infoStatus);

        // Verify that the status manager received the status exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);

        // ----- 2. Verify behavior when no context is set (null) -----
        // Capture System.out to inspect the warning message
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Remove the context (set to null)
            aware.setContext(null);

            // Call addStatus again – should not throw and should print a warning
            aware.addStatus(infoStatus);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // The warning should have been printed exactly once
        String output = baos.toString();
        assertThat(output, Matchers.containsString("LOGBACK: No context given for " + aware));

        // Ensure that no interaction with the (now null) status manager occurred
        // Since the context is null, the previously mocked status manager should not receive another call
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
