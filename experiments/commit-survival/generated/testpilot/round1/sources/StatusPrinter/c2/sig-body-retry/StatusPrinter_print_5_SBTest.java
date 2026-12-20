package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_5_SBTest {

    @Test
    public void testPrint() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Mock a Context
            Context context = Mockito.mock(Context.class);
            Mockito.when(context.getName()).thenReturn("testContext");

            // Create an ErrorStatus
            Status errorStatus = new ErrorStatus("test error message", context);

            // Mock a StatusManager that returns the error status
            StatusManager statusManager = Mockito.mock(StatusManager.class);
            Mockito.when(statusManager.getCopyOfStatusList())
                   .thenReturn(Collections.singletonList(errorStatus));

            // Wire the mocked manager into the context
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);

            // Invoke the method under test
            StatusPrinter.print(context);

            // Convert output to String
            String output = baos.toString();

            // Verify that the context name and the error message appear in the printed output
            assertThat(output, containsString("testContext"));
            assertThat(output, containsString("test error message"));
            // The printer always ends lines with the platform line separator
            assertThat(output, containsString(CoreConstants.LINE_SEPARATOR));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
