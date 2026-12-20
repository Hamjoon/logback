package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class StatusPrinter_printIfErrorsOccured_4_SBTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // 1. null context should throw IllegalArgumentException
        try {
            StatusPrinter.printIfErrorsOccured(null);
            fail("Expected IllegalArgumentException for null context");
        } catch (IllegalArgumentException e) {
            assertEquals("Context argument cannot be null", e.getMessage());
        }

        // Helper to capture System.out
        PrintStream originalOut = System.out;
        try {
            // 2. Context without a StatusManager -> warning message
            ByteArrayOutputStream outNoSM = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outNoSM));

            ContextBase ctxNoSM = new ContextBase();
            ctxNoSM.setName("NoSMContext");
            // do NOT set a StatusManager -> getStatusManager() returns null
            StatusPrinter.printIfErrorsOccured(ctxNoSM);
            String outputNoSM = outNoSM.toString();
            assertTrue("Expected warning about missing StatusManager",
                    outputNoSM.contains("WARN: Context named \"NoSMContext\" has no status manager"));

            // 3. Context with an ErrorStatus -> should print the error
            ByteArrayOutputStream outWithError = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outWithError));

            ContextBase ctxWithError = new ContextBase();
            ctxWithError.setName("ErrorContext");
            BasicStatusManager sm = new BasicStatusManager();
            ctxWithError.setStatusManager(sm);
            // add an error status
            sm.add(new ErrorStatus("simulated error", this));

            StatusPrinter.printIfErrorsOccured(ctxWithError);
            String outputWithError = outWithError.toString();
            assertTrue("Expected error status to be printed",
                    outputWithError.contains("ERROR") && outputWithError.contains("simulated error"));
        } finally {
            // restore original System.out
            System.setOut(originalOut);
        }
    }
}
