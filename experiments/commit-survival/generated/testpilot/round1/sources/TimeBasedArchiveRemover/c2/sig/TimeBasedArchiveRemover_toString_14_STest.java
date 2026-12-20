package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimeBasedArchiveRemover#toString()}.
 */
public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() {
        // Instance with all configurable fields set
        TimeBasedArchiveRemover removerFull = new TimeBasedArchiveRemover();
        removerFull.setMaxHistory(7);
        removerFull.setTotalSizeCap(FileSize.valueOf("10MB"));
        removerFull.setCleanHistoryOnStart(true);

        String fullString = removerFull.toString();

        // Verify that the string contains the expected fragments
        assertThat(fullString, Matchers.startsWith("TimeBasedArchiveRemover["));
        assertThat(fullString, Matchers.containsString("maxHistory=7"));
        assertThat(fullString, Matchers.containsString("totalSizeCap=10MB"));
        assertThat(fullString, Matchers.containsString("cleanHistoryOnStart=true"));
        assertThat(fullString, Matchers.endsWith("]"));

        // Instance with only the mandatory fields (totalSizeCap left null)
        TimeBasedArchiveRemover removerPartial = new TimeBasedArchiveRemover();
        removerPartial.setMaxHistory(30);
        removerPartial.setCleanHistoryOnStart(false);

        String partialString = removerPartial.toString();

        // Verify that the string reflects the partial configuration
        assertThat(partialString, Matchers.startsWith("TimeBasedArchiveRemover["));
        assertThat(partialString, Matchers.containsString("maxHistory=30"));
        assertThat(partialString, Matchers.not(Matchers.containsString("totalSizeCap=")));
        assertThat(partialString, Matchers.containsString("cleanHistoryOnStart=false"));
        assertThat(partialString, Matchers.endsWith("]"));
    }
}
