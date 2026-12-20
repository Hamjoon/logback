package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusUtil#isErrorFree(long)}.
 */
public class StatusUtil_isErrorFree_10_SBTest {

    @Test
    public void testIsErrorFree() {
        // Arrange: a fresh StatusUtil with a simple Context implementation
        ContextBase context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // No statuses added yet → should be error‑free for any threshold
        assertThat("Empty status list should be error‑free", statusUtil.isErrorFree(0L), is(true));

        // Add an INFO level status (below ERROR) and verify still error‑free
        context.getStatusManager().add(new InfoStatus("just an info", this));
        assertThat("Only INFO status should be error‑free", statusUtil.isErrorFree(0L), is(true));

        // Add an ERROR level status and verify that the util is no longer error‑free
        context.getStatusManager().add(new ErrorStatus("something went wrong", this));
        assertThat("Presence of ERROR status should make isErrorFree return false", statusUtil.isErrorFree(0L), is(false));

        // Verify that a future threshold (greater than any status timestamp) still reports error‑free,
        // because no status meets the threshold condition.
        long futureThreshold = System.currentTimeMillis() + 10_000L;
        assertThat("Future threshold should ignore existing statuses", statusUtil.isErrorFree(futureThreshold), is(true));
    }
}
