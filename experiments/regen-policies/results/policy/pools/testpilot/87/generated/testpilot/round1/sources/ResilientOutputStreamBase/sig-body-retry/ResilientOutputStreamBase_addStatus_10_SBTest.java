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
import java.io.PrintStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link ResilientOutputStreamBase#addStatus(Status)}.
 */
public class ResilientOutputStreamBase_addStatus_10_SBTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>When the {@code Context} is {@code null}, a warning is printed once and the status is not added.</li>
     *   <li>When a {@code Context} with a {@code StatusManager} is set, the status is delegated to the manager.</li>
     * </ul>
     */
    @Test
    public void testAddStatus() {
        // -----------------------------------------------------------------
        // 1. Prepare a concrete instance of the abstract ResilientOutputStreamBase
        // -----------------------------------------------------------------
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op – we only need the addStatus behaviour
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // no‑op implementation for the abstract method
                return null;
            }
        };

        // -----------------------------------------------------------------
        // 2. Capture System.out to verify the "no context" warning
        // -----------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // 3. Call addStatus while context is null – expect a warning printed
            // -----------------------------------------------------------------
            Status info = new InfoStatus("info message", ros);
            ros.addStatus(info);

            String out = baos.toString();
            assertThat(out, Matchers.containsString("LOGBACK: No context given for " + ros));

            // -----------------------------------------------------------------
            // 4. Call addStatus a second time with null context – warning should NOT be printed again
            // -----------------------------------------------------------------
            baos.reset();
            ros.addStatus(new InfoStatus("second info", ros));
            assertEquals("", baos.toString());

            // -----------------------------------------------------------------
            // 5. Set a mock Context with a mock StatusManager and verify delegation
            // -----------------------------------------------------------------
            Context mockContext = Mockito.mock(Context.class);
            StatusManager mockSM = Mockito.mock(StatusManager.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);
            ros.setContext(mockContext);

            Status error = new ErrorStatus("error message", ros);
            ros.addStatus(error);

            // Verify that the status manager received exactly one add(...) call with the error status
            Mockito.verify(mockSM, Mockito.times(1)).add(error);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
