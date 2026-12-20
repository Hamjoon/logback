package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link StatusPrinter#print(Context)}.
 */
public class StatusPrinter_print_5_SDTest {

    @Test
    public void testPrint() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8.name()));
        try {
            // Prepare a mock Context with a real StatusManager containing one error status
            Context context = Mockito.mock(Context.class);
            StatusManager statusManager = new StatusManager();
            statusManager.add(new ErrorStatus("test error message", this));
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);
            // The printer also checks for a status listener list; returning null is fine
            Mockito.when(context.getObject(CoreConstants.STATUS_LISTENER_LIST)).thenReturn(null);

            // Invoke the method under test
            StatusPrinter.print(context);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Verify that the printed output contains the expected status information
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertThat(output, containsString("ERROR"));
        assertThat(output, containsString("test error message"));
    }
}
