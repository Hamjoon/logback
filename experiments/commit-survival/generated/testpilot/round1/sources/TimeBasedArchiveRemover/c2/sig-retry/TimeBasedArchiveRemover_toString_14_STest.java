package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#toString()}.
 */
public class TimeBasedArchiveRemover_toString_14_STest {

    /**
     * Helper that creates a {@link TimeBasedArchiveRemover} with the required
     * constructor arguments.
     */
    private TimeBasedArchiveRemover createRemover() {
        // a minimal, valid pattern – the actual pattern does not matter for the test
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", false);
        RollingCalendar rollingCalendar = new RollingCalendar();
        return new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    /**
     * Sets the private {@code cleanHistoryOnStart} field via reflection.
     */
    private void setCleanHistoryOnStart(TimeBasedArchiveRemover remover, boolean value) throws Exception {
        Field f = TimeBasedArchiveRemover.class.getDeclaredField("cleanHistoryOnStart");
        f.setAccessible(true);
        f.setBoolean(remover, value);
    }

    @Test
    public void testToString() throws Exception {
        // Instance with all configurable fields set
        TimeBasedArchiveRemover removerFull = createRemover();
        removerFull.setMaxHistory(7);
        // setTotalSizeCap expects a long in this version of Logback
        removerFull.setTotalSizeCap(FileSize.valueOf("10MB").getSize());
        setCleanHistoryOnStart(removerFull, true);

        String fullString = removerFull.toString();

        // Verify that the string contains the expected fragments
        assertThat(fullString, Matchers.startsWith("TimeBasedArchiveRemover["));
        assertThat(fullString, Matchers.containsString("maxHistory=7"));
        assertThat(fullString, Matchers.containsString("totalSizeCap=10MB"));
        assertThat(fullString, Matchers.containsString("cleanHistoryOnStart=true"));
        assertThat(fullString, Matchers.endsWith("]"));

        // Instance with only the mandatory fields (totalSizeCap left null / zero)
        TimeBasedArchiveRemover removerPartial = createRemover();
        removerPartial.setMaxHistory(30);
        setCleanHistoryOnStart(removerPartial, false);
        // we deliberately do NOT set totalSizeCap

        String partialString = removerPartial.toString();

        // Verify that the string reflects the partial configuration
        assertThat(partialString, Matchers.startsWith("TimeBasedArchiveRemover["));
        assertThat(partialString, Matchers.containsString("maxHistory=30"));
        assertThat(partialString, Matchers.not(Matchers.containsString("totalSizeCap=")));
        assertThat(partialString, Matchers.containsString("cleanHistoryOnStart=false"));
        assertThat(partialString, Matchers.endsWith("]"));
    }
}
