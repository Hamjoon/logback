package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_isWarningOrErrorFree_11_STest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Arrange – common objects
        Context context = Mockito.mock(Context.class);
        StatusManager manager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(manager);

        long now = System.currentTimeMillis();
        long before = now - 1_000L;   // 1 second before now
        long after  = now + 1_000L;   // 1 second after now
        long threshold = now;

        // First scenario: a WARN status after the threshold → should be NOT warning‑or‑error‑free
        Status infoBefore = new InfoStatus("info before", null, before);
        Status warnAfter  = new WarnStatus("warn after", null, after);
        List<Status> listWithWarn = Arrays.asList(infoBefore, warnAfter);
        Mockito.when(manager.getCopyOfStatusList()).thenReturn(listWithWarn);

        StatusUtil util = new StatusUtil(context);
        assertFalse("Expected false when a WARN status exists after the threshold",
                util.isWarningOrErrorFree(threshold));

        // Second scenario: only INFO statuses after the threshold → should be warning‑or‑error‑free
        Status infoAfter = new InfoStatus("info after", null, after);
        List<Status> listInfoOnly = Arrays.asList(infoBefore, infoAfter);
        Mockito.when(manager.getCopyOfStatusList()).thenReturn(listInfoOnly);

        assertTrue("Expected true when no WARN/ERROR statuses exist after the threshold",
                util.isWarningOrErrorFree(threshold));
    }
}
