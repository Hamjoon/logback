package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#print(Context)}.
 */
public class StatusPrinter_print_5_STest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and provide a real StatusManager implementation
        Context context = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();

        // Create a status with a throwable
        RuntimeException exception = new RuntimeException("boom");
        ErrorStatus errorStatus = new ErrorStatus("test error", this, exception);
        List<Status> statusList = Collections.singletonList(errorStatus);

        // Populate the manager with the status and set a high level so it will be printed
        statusManager.add(errorStatus);
        statusManager.setLevel(Integer.MAX_VALUE);

        // Make the mocked Context return our manager
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(context);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // The printed output should contain the status message and the exception
        assertThat(output, Matchers.containsString("test error"));
        assertThat(output, Matchers.containsString("java.lang.RuntimeException: boom"));
    }
}
