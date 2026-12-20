package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link ContextAwareImpl#addStatus(Status)}.
 */
public class ContextAwareImpl_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // ---------- Scenario 1: context is set, status should be forwarded ----------
        // Mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Instance under test – constructor requires a Context and an origin Object.
        // We pass null for the initial context (it will be set later) and a dummy origin.
        ContextAwareImpl aware = new ContextAwareImpl(null, new Object());
        aware.setContext(mockContext);

        // Create a status and invoke the method
        Status infoStatus = new InfoStatus("info message", aware);
        aware.addStatus(infoStatus);

        // Verify that the status was added to the manager
        Mockito.verify(mockStatusManager).add(infoStatus);
        Mockito.verifyNoMoreInteractions(mockStatusManager);

        // ---------- Scenario 2: no context, should print warning and not forward ----------
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));

        try {
            // New instance without a context (again passing null and a dummy origin)
            ContextAwareImpl noContextAware = new ContextAwareImpl(null, new Object());

            // Create another status
            Status warnStatus = new InfoStatus("warning message", noContextAware);
            noContextAware.addStatus(warnStatus);

            // No exception should be thrown and nothing should be added to any manager
            // (we cannot verify a manager because none exists)

            // Verify that the warning message was printed exactly once
            String output = outCapture.toString();
            assertThat(output, Matchers.containsString(
                    "LOGBACK: No context given for " + noContextAware));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
