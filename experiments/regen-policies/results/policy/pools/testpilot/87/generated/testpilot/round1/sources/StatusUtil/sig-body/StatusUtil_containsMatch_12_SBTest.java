package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

public class StatusUtil_containsMatch_12_SBTest {

    @Test
    public void testContainsMatch() {
        // ------------------------------------------------------------
        // Arrange – mock the Logback infrastructure (Context & StatusManager)
        // ------------------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);

        // ------------------------------------------------------------
        // Arrange – create two mock Status objects with deterministic data
        // ------------------------------------------------------------
        long now = System.currentTimeMillis();

        // A recent INFO status whose message matches the regex "Hello.*"
        Status recentInfo = Mockito.mock(Status.class);
        Mockito.when(recentInfo.getLevel()).thenReturn(Status.INFO);
        Mockito.when(recentInfo.getMessage()).thenReturn("Hello world");
        Mockito.when(recentInfo.getTimestamp()).thenReturn(now);

        // An older WARN status whose message would match "Error.*" but is
        // older than the threshold we will use.
        Status oldWarn = Mockito.mock(Status.class);
        Mockito.when(oldWarn.getLevel()).thenReturn(Status.WARN);
        Mockito.when(oldWarn.getMessage()).thenReturn("Error occurred");
        Mockito.when(oldWarn.getTimestamp()).thenReturn(now - 1000L); // 1 s older

        // The StatusManager returns both statuses.
        List<Status> allStatuses = Arrays.asList(recentInfo, oldWarn);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(allStatuses);

        // ------------------------------------------------------------
        // Act – create the utility under test
        // ------------------------------------------------------------
        StatusUtil util = new StatusUtil(ctx);

        // Threshold that excludes the old status but includes the recent one.
        long threshold = now - 500L; // 0.5 s ago

        // ------------------------------------------------------------
        // Assert – positive match
        // ------------------------------------------------------------
        assertTrue(
            "Should find a matching INFO status",
            util.containsMatch(threshold, Status.INFO, "Hello.*")
        );

        // ------------------------------------------------------------
        // Assert – negative matches
        // ------------------------------------------------------------
        // 1. Level matches the old status, but it is filtered out by the threshold.
        assertFalse(
            "Old WARN status should be filtered out by the threshold",
            util.containsMatch(threshold, Status.WARN, "Error.*")
        );

        // 2. Level matches the recent status, but the regex does not.
        assertFalse(
            "Regex does not match the recent INFO message",
            util.containsMatch(threshold, Status.INFO, "Goodbye.*")
        );
    }
}
