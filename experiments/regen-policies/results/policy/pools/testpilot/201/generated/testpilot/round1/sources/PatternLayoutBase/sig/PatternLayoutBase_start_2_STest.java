package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link PatternLayoutBase#start()}.
 */
public class PatternLayoutBase_start_2_STest {

    @Test
    public void testStart() {
        // ---------- Successful start with a valid pattern ----------
        PatternLayout<Object> goodLayout = new PatternLayout<>();
        Context ctx = new ContextBase();
        goodLayout.setContext(ctx);
        goodLayout.setPattern("%msg");               // a simple, valid pattern
        goodLayout.start();

        // the layout must be started and retain the pattern
        assertTrue("Layout should be started", goodLayout.isStarted());
        assertEquals("%msg", goodLayout.getPattern());

        // no error status should have been recorded
        StatusManager goodSm = goodLayout.getStatusManager();
        List<Status> goodStatuses = goodSm.getCopyOfStatusList();
        assertTrue("No error statuses expected for a valid pattern", goodStatuses.isEmpty());

        // ---------- Failure start with a null/empty pattern ----------
        PatternLayout<Object> badLayout = new PatternLayout<>();
        badLayout.setContext(ctx);
        badLayout.setPattern(null);                  // null pattern triggers error handling
        badLayout.start();

        // the layout must not be started
        assertFalse("Layout should not be started when pattern is null", badLayout.isStarted());

        // an ErrorStatus with the appropriate message must be present
        StatusManager badSm = badLayout.getStatusManager();
        List<Status> badStatuses = badSm.getCopyOfStatusList();
        assertFalse("Error status should be recorded for null pattern", badStatuses.isEmpty());

        Status first = badStatuses.get(0);
        assertTrue("First status should be an ErrorStatus", first instanceof ErrorStatus);
        assertThat(first.getMessage(), Matchers.containsString("Empty or null pattern"));
    }
}
