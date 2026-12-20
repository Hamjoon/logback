package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code addStatus(Status)} method of {@link ResilientOutputStreamBase}.
 */
public class ResilientOutputStreamBase_addStatus_10_SBTest {

    @Test
    public void testAddStatus() {
        // Capture System.out to verify the warning printed when context is null.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));

        try {
            // Create a minimal concrete instance of the abstract class.
            ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
                @Override public void write(int b) { /* no‑op */ }
            };

            // -----------------------------------------------------------------
            // 1. Behaviour when no Context is set.
            // -----------------------------------------------------------------
            // First call – should print the warning.
            ros.addStatus(new InfoStatus("first call", ros));
            // Second call – warning must NOT be printed again.
            ros.addStatus(new InfoStatus("second call", ros));

            String captured = outCapture.toString();
            // The warning text must be present.
            assertThat(captured, containsString("LOGBACK: No context given for"));
            // It must appear exactly once.
            int occurrences = captured.split("LOGBACK: No context given for").length - 1;
            assertEquals("Warning should be printed only once", 1, occurrences);

            // -----------------------------------------------------------------
            // 2. Behaviour when a Context (with a StatusManager) is present.
            // -----------------------------------------------------------------
            // Mock Context and its StatusManager.
            Context mockContext = Mockito.mock(Context.class);
            StatusManager mockSM = Mockito.mock(StatusManager.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

            // Inject the mock context.
            ros.setContext(mockContext);

            // Create a status and invoke addStatus.
            Status errorStatus = new ErrorStatus("something went wrong", ros);
            ros.addStatus(errorStatus);

            // Verify that the status was delegated to the StatusManager.
            Mockito.verify(mockSM).add(errorStatus);
        } finally {
            // Restore original System.out regardless of test outcome.
            System.setOut(originalOut);
        }
    }
}
