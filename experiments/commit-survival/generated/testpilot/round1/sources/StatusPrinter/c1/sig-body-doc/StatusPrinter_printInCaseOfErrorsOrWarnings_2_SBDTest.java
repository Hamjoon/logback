package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // -----------------------------------------------------------------
        // 1. Prepare a Context with only an INFO status – nothing should be printed
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("just an info", this));

        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outCapture));

        // invoke the method under test
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        // restore original System.out
        System.setOut(originalOut);

        // No warnings or errors → output must be empty
        assertEquals("Output should be empty when there are no warnings or errors",
                "", outCapture.toString().trim());

        // -----------------------------------------------------------------
        // 2. Add a WARN and an ERROR status – both should appear in the output
        // -----------------------------------------------------------------
        ctx.getStatusManager().add(new WarnStatus("a warning occurred", this));
        ctx.getStatusManager().add(new ErrorStatus("an error occurred", this));

        outCapture.reset();
        System.setOut(new PrintStream(outCapture));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        System.setOut(originalOut);

        String printed = outCapture.toString();

        // The printed text must contain the messages of the warning and error
        assertTrue("Printed output should contain the warning message",
                printed.contains("a warning occurred"));
        assertTrue("Printed output should contain the error message",
                printed.contains("an error occurred"));

        // It should also contain the status level identifiers (WARN / ERROR)
        assertTrue("Printed output should contain the word WARN",
                printed.matches("(?s).*WARN.*"));
        assertTrue("Printed output should contain the word ERROR",
                printed.matches("(?s).*ERROR.*"));
    }
}
