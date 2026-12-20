package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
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
public class StatusPrinter_printIfErrorsOccured_4_SBTest {

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Capture the output printed by StatusPrinter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // CoreConstants may not expose UTF_8, use the literal charset name instead
        PrintStream capturePs = new PrintStream(baos, true, "UTF-8");

        // Replace the private static PrintStream field 'ps' in StatusPrinter
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream originalPs = (PrintStream) psField.get(null);
        psField.set(null, capturePs);

        // Build a real StatusManager with an error status
        StatusManager sm = new BasicStatusManager();
        sm.add(new ErrorStatus("test error message", null));

        // Mock a Context that returns the above manager and a name
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(sm);
        Mockito.when(context.getName()).thenReturn("testContext");

        try {
            // --- act -----------------------------------------------------------
            StatusPrinter.printIfErrorsOccured(context);
        } finally {
            // --- cleanup -------------------------------------------------------
            // Restore the original PrintStream to avoid side‑effects for other tests
            psField.set(null, originalPs);
            capturePs.close();
        }

        // --- assert -----------------------------------------------------------
        String output = baos.toString("UTF-8");
        // The printed output should contain the error message we added
        assertThat(output, Matchers.containsString("test error message"));
        // It should also contain the word "ERROR" (the level of the status)
        assertThat(output, Matchers.containsString("ERROR"));
    }
}
