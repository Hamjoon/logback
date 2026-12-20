package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#isWarningOrErrorFree(long)}.
 * The test creates a mocked {@link Context} and {@link StatusManager}
 * and supplies different {@link Status} lists to verify the method
 * returns {@code true} only when no {@code WARN} or higher level
 * status is present.
 */
public class StatusUtil_isWarningOrErrorFree_11_SBTest {

    @Test
    public void testIsWarningOrErrorFree() {
        // -----------------------------------------------------------------
        // Arrange – common mocks
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        StatusUtil util = new StatusUtil(mockContext);

        // -----------------------------------------------------------------
        // Scenario 1: a WARN status is present → should be NOT warning‑free
        // -----------------------------------------------------------------
        List<Status> warnList = new ArrayList<>();
        warnList.add(new InfoStatus("info message", this));
        warnList.add(new WarnStatus("warn message", this));
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(warnList);

        assertFalse("Expected false when a WARN status exists", util.isWarningOrErrorFree(0L));

        // -----------------------------------------------------------------
        // Scenario 2: only INFO statuses → should be warning‑free
        // -----------------------------------------------------------------
        List<Status> infoOnlyList = new ArrayList<>();
        infoOnlyList.add(new InfoStatus("first info", this));
        infoOnlyList.add(new InfoStatus("second info", this));
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(infoOnlyList);

        assertTrue("Expected true when no WARN/ERROR status exists", util.isWarningOrErrorFree(0L));
    }
}
