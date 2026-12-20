package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#getHighestLevel(ch.qos.logback.core.status.StatusManager, long)}.
 */
public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager (the Context itself is not needed
        // for the method we are testing, but we keep the mock to stay close to the
        // original test intent)
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Current time reference
        long now = System.currentTimeMillis();

        // Mock three Status objects with distinct levels and timestamps
        Status info = Mockito.mock(Status.class);
        Mockito.when(info.getLevel()).thenReturn(CoreConstants.INFO);
        Mockito.when(info.getDate()).thenReturn(now - 1000L); // older than threshold

        Status warn = Mockito.mock(Status.class);
        Mockito.when(warn.getLevel()).thenReturn(CoreConstants.WARN);
        Mockito.when(warn.getDate()).thenReturn(now - 500L); // newer than threshold

        Status error = Mockito.mock(Status.class);
        // CoreConstants.ERROR may not exist in some versions; use the literal value 40000
        int errorLevel = 40000;
        Mockito.when(error.getLevel()).thenReturn(errorLevel);
        Mockito.when(error.getDate()).thenReturn(now - 100L); // newest

        List<Status> statusList = Arrays.asList(info, warn, error);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Threshold that excludes the INFO status but includes WARN and ERROR
        long threshold = now - 600L;

        // ----- act -----------------------------------------------------------
        // The current Logback version provides a method that accepts a StatusManager
        // and a threshold. Use that overload.
        int highestLevel = StatusUtil.getHighestLevel(statusManager, threshold);

        // ----- assert --------------------------------------------------------
        // The highest level among the remaining statuses is ERROR (40000)
        assertEquals(errorLevel, highestLevel);
    }
}
