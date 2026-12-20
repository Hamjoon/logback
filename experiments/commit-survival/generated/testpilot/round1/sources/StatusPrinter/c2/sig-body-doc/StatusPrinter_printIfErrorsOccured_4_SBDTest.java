package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_printIfErrorsOccured_4_SBDTest {

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        // ---- replace the private static PrintStream used by StatusPrinter ----
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream originalPs = (PrintStream) psField.get(null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPs = new PrintStream(baos);
        psField.set(null, testPs);

        try {
            // 1. null context → IllegalArgumentException
            try {
                StatusPrinter.printIfErrorsOccured(null);
                fail("Expected IllegalArgumentException for null context");
            } catch (IllegalArgumentException ignored) {
                // expected
            }

            // 2. context with no StatusManager → warning message
            Context ctxNoSM = Mockito.mock(Context.class);
            Mockito.when(ctxNoSM.getName()).thenReturn("myContext");
            Mockito.when(ctxNoSM.getStatusManager()).thenReturn(null);

            StatusPrinter.printIfErrorsOccured(ctxNoSM);
            String out = baos.toString("UTF-8");
            assertThat(out, containsString("WARN: Context named \"myContext\" has no status manager"));
            baos.reset();

            // 3. context with a StatusManager that contains only non‑error statuses → no output
            BasicStatusManager smInfo = new BasicStatusManager();
            smInfo.add(new InfoStatus("just info", null));

            Context ctxInfo = Mockito.mock(Context.class);
            Mockito.when(ctxInfo.getName()).thenReturn("infoCtx");
            Mockito.when(ctxInfo.getStatusManager()).thenReturn(smInfo);

            StatusPrinter.printIfErrorsOccured(ctxInfo);
            out = baos.toString("UTF-8");
            assertEquals("", out);
            baos.reset();

            // 4. context with an error status → the error is printed
            BasicStatusManager smError = new BasicStatusManager();
            smError.add(new ErrorStatus("error occurred", null));

            Context ctxError = Mockito.mock(Context.class);
            Mockito.when(ctxError.getName()).thenReturn("errorCtx");
            Mockito.when(ctxError.getStatusManager()).thenReturn(smError);

            StatusPrinter.printIfErrorsOccured(ctxError);
            out = baos.toString("UTF-8");
            assertThat(out, containsString("error occurred"));
        } finally {
            // ---- restore original PrintStream ----
            psField.set(null, originalPs);
        }
    }
}
