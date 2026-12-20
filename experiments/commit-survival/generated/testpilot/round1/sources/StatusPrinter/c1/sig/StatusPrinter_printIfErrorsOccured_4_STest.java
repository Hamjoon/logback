package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printIfErrorsOccured_4_STest {

    @Test
    public void testPrintIfErrorsOccured() {
        // -------------------------------------------------
        // 1. Verify that nothing is printed when there are no errors
        // -------------------------------------------------
        Context ctxNoError = Mockito.mock(Context.class);
        BasicStatusManager smNoError = new BasicStatusManager();
        smNoError.setContext(ctxNoError);
        // add a non‑error status (INFO) – should NOT trigger printing
        smNoError.add(new InfoStatus("just info", ctxNoError));
        Mockito.when(ctxNoError.getStatusManager()).thenReturn(smNoError);

        ByteArrayOutputStream outNoError = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outNoError));
        try {
            StatusPrinter.printIfErrorsOccured(ctxNoError);
        } finally {
            System.setOut(originalOut);
        }
        String resultNoError = outNoError.toString();
        assertThat("No output should be produced when there are no error statuses",
                resultNoError, isEmptyString());

        // -------------------------------------------------
        // 2. Verify that an error status causes output to be printed
        // -------------------------------------------------
        Context ctxWithError = Mockito.mock(Context.class);
        BasicStatusManager smWithError = new BasicStatusManager();
        smWithError.setContext(ctxWithError);
        // add an error status – this should trigger printing
        ErrorStatus error = new ErrorStatus("test error", ctxWithError);
        smWithError.add(error);
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        ByteArrayOutputStream outWithError = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outWithError));
        try {
            StatusPrinter.printIfErrorsOccured(ctxWithError);
        } finally {
            System.setOut(originalOut);
        }
        String resultWithError = outWithError.toString();

        // The printed output should contain the message we supplied and the level "ERROR"
        assertThat("Output should contain the error message", resultWithError, containsString("test error"));
        assertThat("Output should contain the word ERROR indicating the level", resultWithError, containsString("ERROR"));
    }
}
