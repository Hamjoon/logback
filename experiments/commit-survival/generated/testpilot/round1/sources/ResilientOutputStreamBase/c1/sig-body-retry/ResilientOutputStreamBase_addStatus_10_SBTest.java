package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Tests the {@link ResilientOutputStreamBase#addStatus(Status)} method.
 * The test covers both the case where the instance has no {@link Context}
 * (a warning should be printed) and the case where a {@link Context}
 * with a {@link StatusManager} is present (the status should be delegated
 * to the manager).
 */
public class ResilientOutputStreamBase_addStatus_10_SBTest {

    @Test
    public void testAddStatus() {
        // Capture System.out to verify the warning printed when no context is set.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));

        // Create a minimal concrete instance of the abstract class.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op implementation for the abstract write method
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // simple stub that returns a fresh ByteArrayOutputStream
                return new ByteArrayOutputStream();
            }
        };

        // -----------------------------------------------------------------
        // 1. No context: addStatus should print a warning and do nothing else.
        // -----------------------------------------------------------------
        Status statusNoContext = new InfoStatus("no‑context", ros);
        ros.addStatus(statusNoContext);

        String warning = outCapture.toString();
        assertThat("Expected a warning about missing context",
                warning, Matchers.containsString("LOGBACK: No context given for"));

        // Reset the captured output for the next part of the test.
        outCapture.reset();

        // -----------------------------------------------------------------
        // 2. With a mock Context and StatusManager: addStatus should delegate.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);
        ros.setContext(mockContext);

        Status statusWithContext = new ErrorStatus("with‑context", ros);
        ros.addStatus(statusWithContext);

        // Verify that the status manager received exactly one call with the given status.
        Mockito.verify(mockSM, Mockito.times(1)).add(statusWithContext);

        // No warning should have been printed this time.
        assertEquals("No warning should be printed when context is present",
                "", outCapture.toString());

        // Restore the original System.out to avoid side effects for other tests.
        System.setOut(originalOut);
    }
}
