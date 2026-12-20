package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // Preserve the original PrintStream so we can restore it after the test
        PrintStream originalPs = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPs = new PrintStream(baos);
        try {
            // -----------------------------------------------------------------
            // 1. Context with a null StatusManager → expect a specific warning
            // -----------------------------------------------------------------
            Context nullSmContext = Mockito.mock(Context.class);
            Mockito.when(nullSmContext.getName()).thenReturn("nullSmContext");
            Mockito.when(nullSmContext.getStatusManager()).thenReturn(null);

            // redirect the printer output
            StatusPrinter.setPrintStream(testPs);
            // invoke the method
            StatusPrinter.printInCaseOfErrorsOrWarnings(nullSmContext, 0L);
            // verify output
            String out1 = baos.toString();
            assertThat(out1, containsString(
                    "WARN: Context named \"nullSmContext\" has no status manager"));

            // -----------------------------------------------------------------
            // 2. Context with a WARN status → expect the status to be printed
            // -----------------------------------------------------------------
            // reset the buffer
            baos.reset();

            ContextBase ctx = new ContextBase();
            ctx.setName("realContext");
            // add a WARN status (level WARN) to the status manager
            ctx.getStatusManager().add(new WarnStatus("a warning message", null));

            // invoke again
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
            // verify that the warning message appears in the output
            String out2 = baos.toString();
            assertThat(out2, containsString("WARN"));
            assertThat(out2, containsString("a warning message"));
        } finally {
            // restore the original PrintStream to avoid side‑effects for other tests
            StatusPrinter.setPrintStream(originalPs);
        }
    }
}
