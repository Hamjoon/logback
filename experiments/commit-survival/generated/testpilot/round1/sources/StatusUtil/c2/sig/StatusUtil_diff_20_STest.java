package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_diff_20_STest {

    @Test
    public void testDiff() {
        // two identical INFO statuses – diff should be empty
        InfoStatus left = new InfoStatus("same message", "origin");
        InfoStatus right = new InfoStatus("same message", "origin");
        String diff = StatusUtil.diff(left, right);
        assertTrue("Diff of identical statuses should be empty", diff.isEmpty());

        // change the message – diff must mention the differing messages
        right = new InfoStatus("different message", "origin");
        diff = StatusUtil.diff(left, right);
        assertThat(diff, containsString("message"));
        assertThat(diff, both(containsString("same message")).and(containsString("different message")));

        // change the origin – diff must mention the differing origins
        right = new InfoStatus("same message", "other origin");
        diff = StatusUtil.diff(left, right);
        assertThat(diff, containsString("origin"));
        assertThat(diff, both(containsString("origin")).and(containsString("other origin")));

        // change the level (use WARN instead of INFO) – diff must mention the level values
        right = new WarnStatus("same message", "origin");
        diff = StatusUtil.diff(left, right);
        assertThat(diff, containsString("level"));
        // INFO level is 0, WARN level is 1 in Logback
        assertThat(diff, both(containsString("0")).and(containsString("1")));

        // add different throwables – diff must mention the throwable messages
        left.setThrowable(new IllegalArgumentException("left ex"));
        right.setThrowable(new IllegalArgumentException("right ex"));
        diff = StatusUtil.diff(left, right);
        assertThat(diff, containsString("throwable"));
        assertThat(diff, both(containsString("left ex")).and(containsString("right ex")));

        // sanity check: when all fields differ, diff contains all sections separated by line separators
        String[] expectedSections = {"level", "message", "origin", "throwable"};
        for (String section : expectedSections) {
            assertThat("Diff should contain section: " + section, diff, containsString(section));
        }
        // ensure the diff uses the standard line separator defined by Logback
        assertThat(diff, containsString(CoreConstants.LINE_SEPARATOR));
    }
}
