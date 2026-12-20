package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link StatusUtil#diff(Status, Status)}.
 */
public class StatusUtil_diff_20_STest {

    @Test
    public void testDiff() {
        // ------------------------------------------------------------
        // Prepare a mock Context – the diff method also compares the
        // context name, so we need a deterministic value.
        // ------------------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.getName()).thenReturn("testContext");

        // ------------------------------------------------------------
        // Build two identical Status objects.
        // ------------------------------------------------------------
        StatusBase left = new StatusBase() {};
        left.setLevel(Status.INFO);
        left.setMessage("identical message");
        left.setOrigin(ctx);          // origin is used by StatusUtil for context comparison
        left.setContext(ctx);

        StatusBase right = new StatusBase() {};
        right.setLevel(Status.INFO);
        right.setMessage("identical message");
        right.setOrigin(ctx);
        right.setContext(ctx);

        // Identical statuses → diff should be empty (null or empty string)
        String diffIdentical = StatusUtil.diff(left, right);
        assertThat(diffIdentical, Matchers.isEmptyOrNullString());

        // ------------------------------------------------------------
        // Change the level only – diff must mention the level difference.
        // ------------------------------------------------------------
        right.setLevel(Status.WARN);
        String diffLevel = StatusUtil.diff(left, right);
        assertThat(diffLevel, Matchers.containsString("level"));
        assertThat(diffLevel, Matchers.containsString("INFO"));
        assertThat(diffLevel, Matchers.containsString("WARN"));

        // ------------------------------------------------------------
        // Reset level, change the message – diff must mention the message.
        // ------------------------------------------------------------
        right.setLevel(Status.INFO);
        right.setMessage("different message");
        String diffMessage = StatusUtil.diff(left, right);
        assertThat(diffMessage, Matchers.containsString("message"));
        assertThat(diffMessage, Matchers.containsString("identical message"));
        assertThat(diffMessage, Matchers.containsString("different message"));
    }
}
