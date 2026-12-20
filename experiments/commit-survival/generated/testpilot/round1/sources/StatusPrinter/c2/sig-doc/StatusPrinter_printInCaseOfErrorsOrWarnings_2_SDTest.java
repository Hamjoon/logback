package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;

        try {
            // -----------------------------------------------------------------
            // 1. No warnings or errors – nothing should be printed
            // -----------------------------------------------------------------
            ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos1));

            Context contextNoProblems = new ContextBase(); // empty status manager
            StatusPrinter.printInCaseOfErrorsOrWarnings(contextNoProblems);

            String outputNoProblems = baos1.toString().trim();
            assertEquals("When there are no WARN/ERROR statuses the printer must produce no output",
                    "", outputNoProblems);

            // -----------------------------------------------------------------
            // 2. Add a warning – the printer must now emit something containing the
            //    warning message
            // -----------------------------------------------------------------
            ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos2));

            Context contextWithWarning = new ContextBase();
            // source object can be the test class itself
            contextWithWarning.getStatusManager().add(new WarnStatus("test warning message", this));
            // also add an INFO status to ensure it does not affect the decision
            contextWithWarning.getStatusManager().add(new ErrorStatus("test error message", this)); // we add an error to be sure it prints

            StatusPrinter.printInCaseOfErrorsOrWarnings(contextWithWarning);

            String outputWithWarning = baos2.toString();
            // The output should contain the warning (or error) text we added
            assertTrue("Output should contain the warning message",
                    outputWithWarning.contains("test warning message"));
            // It should also contain the error message (since we added one)
            assertTrue("Output should contain the error message",
                    outputWithWarning.contains("test error message"));
        } finally {
            // Restore original System.out no matter what happens
            System.setOut(originalOut);
        }
    }
}
