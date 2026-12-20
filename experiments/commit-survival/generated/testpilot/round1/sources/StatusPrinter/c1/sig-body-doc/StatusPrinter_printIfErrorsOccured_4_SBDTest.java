package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.BasicStatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link StatusPrinter#printIfErrorsOccured(Context)}.
 */
public class StatusPrinter_printIfErrorsOccured_4_SBDTest {

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a controllable PrintStream for StatusPrinter (it uses a
        // private static field named "ps").
        // -----------------------------------------------------------------
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream originalPs = (PrintStream) psField.get(null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPs = new PrintStream(baos);
        psField.set(null, testPs);

        try {
            // -------------------------------------------------------------
            // 1) Context with an error status → output must contain the error.
            // -------------------------------------------------------------
            Context errorContext = Mockito.mock(Context.class);
            BasicStatusManager errorSm = new BasicStatusManager();
            errorSm.add(new ErrorStatus("simulated error", null));
            Mockito.when(errorContext.getStatusManager()).thenReturn(errorSm);
            Mockito.when(errorContext.getName()).thenReturn("errorCtx");

            StatusPrinter.printIfErrorsOccured(errorContext);
            String outWithError = baos.toString(CoreConstants.UTF_8);
            assertThat("Output should contain the error message", outWithError,
                    Matchers.containsString("simulated error"));

            // -------------------------------------------------------------
            // 2) Context with only INFO status → nothing should be printed.
            // -------------------------------------------------------------
            baos.reset();
            Context infoContext = Mockito.mock(Context.class);
            BasicStatusManager infoSm = new BasicStatusManager();
            infoSm.add(new InfoStatus("just info", null));
            Mockito.when(infoContext.getStatusManager()).thenReturn(infoSm);
            Mockito.when(infoContext.getName()).thenReturn("infoCtx");

            StatusPrinter.printIfErrorsOccured(infoContext);
            String outWithoutError = baos.toString(CoreConstants.UTF_8);
            assertTrue("No output expected when there are no error statuses", outWithoutError.isEmpty());

            // -------------------------------------------------------------
            // 3) Null context → IllegalArgumentException must be thrown.
            // -------------------------------------------------------------
            try {
                StatusPrinter.printIfErrorsOccured(null);
                fail("Expected IllegalArgumentException for null context");
            } catch (IllegalArgumentException e) {
                assertEquals("Context argument cannot be null", e.getMessage());
            }

        } finally {
            // Restore the original PrintStream so other tests are not affected.
            psField.set(null, originalPs);
        }
    }
}
