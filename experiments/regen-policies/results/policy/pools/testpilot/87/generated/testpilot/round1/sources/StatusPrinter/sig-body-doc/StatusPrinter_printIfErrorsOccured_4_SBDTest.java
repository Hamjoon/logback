package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_SBDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Save original System.out
        PrintStream originalOut = System.out;
        try {
            // ---------- Scenario 1: an error status is present ----------
            ByteArrayOutputStream outContent1 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outContent1));

            // Mock Context and StatusManager
            Context ctx = Mockito.mock(Context.class);
            StatusManager sm = Mockito.mock(StatusManager.class);
            Mockito.when(ctx.getStatusManager()).thenReturn(sm);

            // Create a list containing an error status
            Status errorStatus = new ErrorStatus("error occurred", this);
            List<Status> errorList = Collections.singletonList(errorStatus);
            Mockito.when(sm.getCopyOfStatusList()).thenReturn(errorList);

            // Invoke the method under test
            StatusPrinter.printIfErrorsOccured(ctx);

            // Verify that the error message was printed
            String output1 = outContent1.toString();
            assertTrue("Output should contain the error message", output1.contains("error occurred"));

            // ---------- Scenario 2: no error status ----------
            ByteArrayOutputStream outContent2 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outContent2));

            // Create a list containing only an info status
            Status infoStatus = new InfoStatus("just info", this);
            List<Status> infoList = Collections.singletonList(infoStatus);
            Mockito.when(sm.getCopyOfStatusList()).thenReturn(infoList);

            // Invoke the method again
            StatusPrinter.printIfErrorsOccured(ctx);

            // Verify that nothing was printed
            String output2 = outContent2.toString();
            assertTrue("Output should be empty when no error status is present", output2.isEmpty());

        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
