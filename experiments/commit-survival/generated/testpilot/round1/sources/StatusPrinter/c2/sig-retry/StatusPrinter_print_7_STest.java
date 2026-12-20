package ch.qos.logback.core.util;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_STest {

    @Test
    public void testPrint() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // -------------------------------------------------
            // Prepare a mock StatusManager with a single error
            // -------------------------------------------------
            StatusManager mockManager = Mockito.mock(StatusManager.class);

            List<Status> statusList = new ArrayList<>();
            IllegalArgumentException iae = new IllegalArgumentException("bad argument");
            // Use the constructor that accepts a throwable
            ErrorStatus error = new ErrorStatus("test error message", this, iae);
            statusList.add(error);

            Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

            // -------------------------------------------------
            // Invoke the method under test
            // -------------------------------------------------
            StatusPrinter.print(mockManager);

            // -------------------------------------------------
            // Verify the printed output
            // -------------------------------------------------
            String output = captured.toString("UTF-8");

            // The message we added must appear
            assertThat(output, containsString("test error message"));
            // The exception class name must appear (stack‑trace line)
            assertThat(output, containsString(IllegalArgumentException.class.getSimpleName()));
            // The level string (ERROR) must appear
            assertThat(output, containsString("ERROR"));
        } catch (Exception e) {
            // If anything unexpected happens, fail the test
            throw new AssertionError("Unexpected exception while testing StatusPrinter.print", e);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
