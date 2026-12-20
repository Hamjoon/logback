package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link ConfigurationWatchListUtil#addStatus(Context, Status)}.
 */
public class ConfigurationWatchListUtil_addStatus_6_SBTest {

    @Test
    public void testAddStatus() {
        // -------------------------------------------------
        // 1) Null context – should print a warning and return.
        // -------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));
        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", null));
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString();
        assertThat(output,
                Matchers.containsString("Null context in " + ConfigurationWatchList.class.getName()));

        // -------------------------------------------------
        // 2) Non‑null context but null StatusManager – nothing should happen.
        // -------------------------------------------------
        Context ctxNoSM = Mockito.mock(Context.class);
        Mockito.when(ctxNoSM.getStatusManager()).thenReturn(null);
        // No exception should be thrown.
        ConfigurationWatchListUtil.addStatus(ctxNoSM, new WarnStatus("warn", null));
        // Verify that getStatusManager was called but no add() on a manager (since it's null).
        Mockito.verify(ctxNoSM).getStatusManager();

        // -------------------------------------------------
        // 3) Valid context and StatusManager – the status must be added.
        // -------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);
        Status status = new InfoStatus("info", null);

        ConfigurationWatchListUtil.addStatus(ctx, status);

        // Verify that the status manager received exactly one add() call with the given status.
        Mockito.verify(sm).add(status);
        // Also verify that the context's getStatusManager() was queried.
        Mockito.verify(ctx).getStatusManager();
    }
}
