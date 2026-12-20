package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.BasicStatusManager;   // <-- use the available implementation
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() {
        // Arrange: create a real StatusManager and add a single error status.
        StatusManager sm = new BasicStatusManager();   // <-- concrete implementation
        ErrorStatus errorStatus = new ErrorStatus("test error message", this);
        sm.add(errorStatus);

        // Capture System.out.
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capturedOut));
        try {
            // Act: invoke the method under test.
            StatusPrinter.print(sm);
        } finally {
            // Restore original System.out even if the test fails.
            System.setOut(originalOut);
        }

        // Convert captured output to a string for assertions.
        String output = capturedOut.toString();

        // Assert: the printed output should contain the error level and the message we added.
        assertThat(output, Matchers.containsString("ERROR"));
        assertThat(output, Matchers.containsString("test error message"));
    }
}
