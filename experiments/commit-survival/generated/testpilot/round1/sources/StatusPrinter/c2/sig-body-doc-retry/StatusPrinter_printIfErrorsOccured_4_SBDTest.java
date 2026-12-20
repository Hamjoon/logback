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
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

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
            StatusManager smInfo = Mockito.mock(StatusManager.class);
            List<Status> infoList = Collections.<Status>singletonList(new InfoStatus("just info", null));
            Mockito.when(smInfo.getCopyOfStatusList()).thenReturn(infoList);

            Context ctxInfo = Mockito.mock(Context.class);
            Mockito.when(ctxInfo.getName()).thenReturn("infoCtx");
            Mockito.when(ctxInfo.getStatusManager()).thenReturn(smInfo);

            StatusPrinter.printIfErrorsOccured(ctxInfo);
            out = baos.toString("UTF-8");
            assertEquals("", out);
            baos.reset();

            // 4. context with an error status → the error is printed
            StatusManager smError = Mockito.mock(StatusManager.class);
            List<Status> errorList = Collections.<Status>singletonList(new ErrorStatus("error occurred", null));
            Mockito.when(smError.getCopyOfStatusList()).thenReturn(errorList);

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
