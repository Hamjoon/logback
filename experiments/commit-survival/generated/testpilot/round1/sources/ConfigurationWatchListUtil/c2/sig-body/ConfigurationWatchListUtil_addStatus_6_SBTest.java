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

public class ConfigurationWatchListUtil_addStatus_6_SBTest {

    @Test
    public void testAddStatus() {
        // ---------- Scenario 1: normal flow, status should be added ----------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(mockStatus);

        // ---------- Scenario 2: null context, should print a message ----------
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        try {
            ConfigurationWatchListUtil.addStatus(null, mockStatus);
        } finally {
            System.setOut(originalOut);
        }
        String expectedMessage = "Null context in " + ConfigurationWatchList.class.getName();
        assertThat(outContent.toString().trim(), Matchers.containsString(expectedMessage));

        // ---------- Scenario 3: context with null StatusManager, nothing happens ----------
        Context ctxWithNullSM = Mockito.mock(Context.class);
        Mockito.when(ctxWithNullSM.getStatusManager()).thenReturn(null);
        // No exception should be thrown and no interaction with a StatusManager occurs
        ConfigurationWatchListUtil.addStatus(ctxWithNullSM, mockStatus);
        // Verify that getStatusManager was called but add was never invoked (nothing to verify on null)
        Mockito.verify(ctxWithNullSM, Mockito.times(1)).getStatusManager();
    }
}
