package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_addStatus_6_SBTest {

    @Test
    public void testAddStatus() {
        // -------------------------------------------------
        // 1. Normal case: non‑null context and non‑null StatusManager
        // -------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Status status = new InfoStatus("info", null);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);

        ConfigurationWatchListUtil.addStatus(ctx, status);
        // verify that the status was added exactly once
        Mockito.verify(sm, Mockito.times(1)).add(status);

        // -------------------------------------------------
        // 2. Context with a null StatusManager – should be a no‑op
        // -------------------------------------------------
        Context ctxWithNullSM = Mockito.mock(Context.class);
        Mockito.when(ctxWithNullSM.getStatusManager()).thenReturn(null);

        // No exception should be thrown and no interaction with any manager
        ConfigurationWatchListUtil.addStatus(ctxWithNullSM, status);
        // (nothing to verify – just ensuring no NPE)

        // -------------------------------------------------
        // 3. Null context – should print a warning and return
        // -------------------------------------------------
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(baos));
        try {
            ConfigurationWatchListUtil.addStatus(null, status);
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString().trim();
        assertThat(output, Matchers.containsString("Null context in"));
        // also ensure the message mentions the ConfigurationWatchList class name
        assertThat(output, Matchers.containsString(ConfigurationWatchList.class.getName()));
    }
}
