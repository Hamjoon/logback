package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusUtil#diff(Status, Status)}.
 */
public class StatusUtil_diff_20_SBTest {

    @Test
    public void testDiff() {
        // -----------------------------------------------------------------
        // 1) When both Status objects are identical the diff should be empty.
        // -----------------------------------------------------------------
        InfoStatus s1 = new InfoStatus("identical", new Object());
        s1.setTimestamp(123L);
        InfoStatus s2 = new InfoStatus("identical", new Object());
        s2.setTimestamp(123L);

        String diffEqual = StatusUtil.diff(s1, s2);
        assertEquals("Diff of identical statuses should be empty", "", diffEqual);

        // -----------------------------------------------------------------
        // 2) When the two Status objects differ in level, timestamp and message
        //    the diff string must contain all three differences.
        // -----------------------------------------------------------------
        InfoStatus left = new InfoStatus("leftMessage", new Object());
        left.setTimestamp(100L);               // INFO level (default)
        ErrorStatus right = new ErrorStatus("rightMessage", new Object());
        right.setTimestamp(200L);              // ERROR level

        String diff = StatusUtil.diff(left, right);

        // Verify that each part of the diff is present.
        assertThat(diff, Matchers.containsString(" left.level "));
        assertThat(diff, Matchers.containsString(" left.timestamp "));
        assertThat(diff, Matchers.containsString(" left.message "));

        // Verify concrete values appear in the diff.
        assertThat(diff, Matchers.containsString(String.valueOf(left.getLevel())));
        assertThat(diff, Matchers.containsString(String.valueOf(right.getLevel())));
        assertThat(diff, Matchers.containsString(String.valueOf(left.getTimestamp())));
        assertThat(diff, Matchers.containsString(String.valueOf(right.getTimestamp())));
        assertThat(diff, Matchers.containsString(left.getMessage()));
        assertThat(diff, Matchers.containsString(right.getMessage()));
    }
}
