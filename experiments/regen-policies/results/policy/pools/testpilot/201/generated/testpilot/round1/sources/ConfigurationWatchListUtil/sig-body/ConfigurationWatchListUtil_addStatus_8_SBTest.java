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
public class ConfigurationWatchListUtil_addStatus_8_SBTest {

    @Test
    public void testAddStatus() {
        // -------------------------------------------------
        // 1. Null context – should print a warning and return
        // -------------------------------------------------
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capturedOut));
        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", null));
        } finally {
            System.setOut(originalOut);
        }
        String output = capturedOut.toString().trim();
        assertTrue("Expected warning about null context",
                output.contains("Null context in " + ConfigurationWatchList.class.getName()));

        // -------------------------------------------------
        // 2. Valid context with a non‑null StatusManager – should delegate to StatusManager.add(...)
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        Status status = new WarnStatus("warn", null);
        ConfigurationWatchListUtil.addStatus(mockContext, status);

        // Verify that the status was added exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status);
    }
}
