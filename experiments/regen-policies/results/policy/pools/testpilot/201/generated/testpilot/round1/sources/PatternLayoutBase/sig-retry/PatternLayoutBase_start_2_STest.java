package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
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

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} that
     * returns {@code null} for any converter.  This is sufficient for the
     * {@code start()} tests which only verify handling of a valid/invalid
     * pattern string and do not actually perform formatting.
     */
    private static class MinimalPatternLayout<E> extends PatternLayoutBase<E> {
        @Override
        protected Converter<E> getConverter(String key) {
            // No real converters are needed for the start‑up tests.
            return null;
        }
    }

    @Test
    public void testStart() {
        // ---------- Successful start with a valid pattern ----------
        MinimalPatternLayout<Object> goodLayout = new MinimalPatternLayout<>();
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
        MinimalPatternLayout<Object> badLayout = new MinimalPatternLayout<>();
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
