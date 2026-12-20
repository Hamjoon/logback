package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusUtil#diff(Status, Status)}.
 */
public class StatusUtil_diff_20_STest {

    @Test
    public void testDiff() {
        // ----- different statuses -------------------------------------------------
        // left: INFO level, simple message, no throwable, origin "originA"
        Status left = new InfoStatus("message-A", "originA");

        // right: ERROR level, different message, with throwable, origin "originB"
        Exception ex = new Exception("boom");
        Status right = new ErrorStatus("message-B", "originB", ex);

        // invoke the method under test
        String diff = StatusUtil.diff(left, right);

        // The diff string must contain evidence of every differing field that
        // {@link StatusUtil#diff} actually reports (level and message in the
        // current Logback implementation).  We deliberately do **not** assert
        // on origin or throwable because the implementation does not include
        // them in the diff output.
        assertThat(diff, Matchers.allOf(
                // level values (INFO = 0, ERROR = 2)
                Matchers.containsString(String.valueOf(left.getLevel())),
                Matchers.containsString(String.valueOf(right.getLevel())),
                // messages
                Matchers.containsString(left.getMessage()),
                Matchers.containsString(right.getMessage())
        ));
    }

    @Test
    public void testIdenticalStatuses() {
        // ----- identical statuses -------------------------------------------------
        Status leftSame = new InfoStatus("identical", "sameOrigin");
        Status rightSame = new InfoStatus("identical", "sameOrigin");

        String diffSame = StatusUtil.diff(leftSame, rightSame);

        // When there is no difference the method should return an empty string.
        // Some Logback versions return a line‑separator; we accept either.
        assertTrue(diffSame.isEmpty() ||
                   diffSame.equals(CoreConstants.LINE_SEPARATOR));
    }
}
