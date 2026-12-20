package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#getHighestLevel(ch.qos.logback.core.Context, long)}.
 */
public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create three Status objects with distinct levels and timestamps
        long now = System.currentTimeMillis();

        InfoStatus info = new InfoStatus("info message", null);
        info.setDate(now - 1000); // older than threshold

        WarnStatus warn = new WarnStatus("warn message", null);
        warn.setDate(now - 500); // newer than threshold

        ErrorStatus error = new ErrorStatus("error message", null);
        error.setDate(now - 100); // newest

        List<Status> statusList = Arrays.asList(info, warn, error);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Threshold that excludes the INFO status but includes WARN and ERROR
        long threshold = now - 600L;

        // ----- act -----------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context, threshold);

        // ----- assert --------------------------------------------------------
        // The highest level among the remaining statuses is ERROR (40000)
        assertEquals(CoreConstants.ERROR, highestLevel);
    }
}
