package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.SimpleStatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printIfErrorsOccured_4_SDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // 1) No error statuses – nothing should be printed
            // -----------------------------------------------------------------
            Context ctxNoError = Mockito.mock(Context.class);
            SimpleStatusManager smNoError = new SimpleStatusManager();
            Mockito.when(ctxNoError.getStatusManager()).thenReturn(smNoError);

            StatusPrinter.printIfErrorsOccured(ctxNoError);
            String outputNoError = baos.toString();
            assertThat("When there are no error statuses nothing should be printed",
                    outputNoError, isEmptyString());

            // -----------------------------------------------------------------
            // 2) Add an error status – the printer should output it
            // -----------------------------------------------------------------
            // Reset the capture buffer
            baos.reset();

            Context ctxWithError = Mockito.mock(Context.class);
            SimpleStatusManager smWithError = new SimpleStatusManager();
            Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

            // Add an error status
            smWithError.add(new ErrorStatus("test error message", null));

            StatusPrinter.printIfErrorsOccured(ctxWithError);
            String outputWithError = baos.toString();

            // The printed output should contain the message we added
            assertThat("When an error status is present the message should be printed",
                    outputWithError, containsString("test error message"));
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
