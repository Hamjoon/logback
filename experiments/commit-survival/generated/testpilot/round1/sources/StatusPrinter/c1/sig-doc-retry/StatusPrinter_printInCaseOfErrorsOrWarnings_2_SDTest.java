package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ------------------------------------------------------------
        // 1. Prepare a mock Context that returns a real BasicStatusManager
        // ------------------------------------------------------------
        BasicStatusManager statusManager = new BasicStatusManager();
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(statusManager);

        // ------------------------------------------------------------
        // 2. Capture System.out
        // ------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ------------------------------------------------------------
            // 3. No warnings/errors – only an INFO status.
            //    The printer must NOT output anything.
            // ------------------------------------------------------------
            statusManager.add(new InfoStatus("just info", this));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
            String outputInfoOnly = baos.toString();
            assertThat("Output should be empty when only INFO statuses are present",
                    outputInfoOnly, isEmptyString());

            // ------------------------------------------------------------
            // 4. Add a WARN status and invoke the printer again.
            //    Now it must print the accumulated statuses.
            // ------------------------------------------------------------
            baos.reset(); // clear previous content
            statusManager.add(new WarnStatus("a warning", this));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
            String outputWithWarn = baos.toString();

            // The printed text should contain the warning level and the message.
            assertThat(outputWithWarn, both(containsString("WARN"))
                    .and(containsString("a warning")));

            // ------------------------------------------------------------
            // 5. Add an ERROR status and verify that it is also printed.
            // ------------------------------------------------------------
            baos.reset();
            statusManager.add(new ErrorStatus("an error occurred", this));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
            String outputWithError = baos.toString();

            assertThat(outputWithError, both(containsString("ERROR"))
                    .and(containsString("an error occurred")));
        } finally {
            // ------------------------------------------------------------
            // 6. Restore original System.out even if the test fails.
            // ------------------------------------------------------------
            System.setOut(originalOut);
        }
    }
}
