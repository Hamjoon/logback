package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link StatusPrinter#print(Context)}.
 */
public class StatusPrinter_print_5_SBDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Create a real StatusManager and add a known status entry.
        BasicStatusManager statusManager = new BasicStatusManager();
        statusManager.add(new ErrorStatus("test error message", null));

        // Mock a Context that returns the above manager.
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Capture System.out.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(context);
        } finally {
            // ----- cleanup ----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = captured.toString();
        assertThat("The printed output should contain the error message added to the StatusManager",
                output, containsString("test error message"));
    }
}
