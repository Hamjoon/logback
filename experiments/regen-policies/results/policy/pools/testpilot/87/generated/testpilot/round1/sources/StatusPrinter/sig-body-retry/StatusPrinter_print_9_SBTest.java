package ch.qos.logback.core.util;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link StatusPrinter#print(List)}.
 *
 * <p>The original test used Mockito mocks for {@link Status}.  The
 * {@code StatusPrinter} implementation accesses several methods
 * (e.g. {@code getOrigin()}, {@code getThrowableProxy()}, etc.) that
 * were not stubbed, resulting in a {@code null} value and consequently
 * no output being produced.  By using real {@link InfoStatus}
 * instances we guarantee that all required fields are correctly
 * initialised, allowing the printer to emit the expected messages.
 */
public class StatusPrinter_print_9_SBTest {

    @Test
    public void testPrint() {
        // Arrange – create two real Status objects with distinct messages
        Status status1 = new InfoStatus("first status message", this);
        Status status2 = new InfoStatus("second status message", this);
        List<Status> statusList = Arrays.asList(status1, status2);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Act – invoke the method under test
            StatusPrinter.print(statusList);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – the printed output should contain both messages
        String output = baos.toString();
        assertTrue("Output should contain first status message", output.contains("first status message"));
        assertTrue("Output should contain second status message", output.contains("second status message"));
    }
}
