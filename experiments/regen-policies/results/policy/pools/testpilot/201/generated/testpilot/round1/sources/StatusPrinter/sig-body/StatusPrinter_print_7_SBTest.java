package ch.qos.logback.core.util;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8.name()));

        try {
            // Prepare a real StatusManager with a known status
            StatusManager sm = new BasicStatusManager();
            sm.add(new InfoStatus("JUnit test status message", this));

            // Invoke the method under test
            StatusPrinter.print(sm);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Verify that the printed output contains the message we added
        String output = captured.toString(StandardCharsets.UTF_8.name());
        assertThat(output, containsString("JUnit test status message"));
    }
}
