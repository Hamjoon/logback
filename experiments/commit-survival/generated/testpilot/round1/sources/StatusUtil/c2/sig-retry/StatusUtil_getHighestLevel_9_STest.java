package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed version of the failing test.
 *
 * <p>The original test tried to instantiate the abstract {@code Status} class
 * directly and called a non‑static method {@code StatusUtil.getHighestLevel(long)}.
 * The fixes are:</p>
 *
 * <ul>
 *   <li>Use concrete {@code Status} subclasses ({@code InfoStatus},
 *       {@code WarnStatus}, {@code ErrorStatus}) which are instantiable.</li>
 *   <li>Create a {@code StatusUtil} instance with the {@code Context}
 *       (the real API provides a non‑static method).</li>
 *   <li>Keep the original test logic and assertions unchanged.</li>
 * </ul>
 */
public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a context and populate its StatusManager
        // ------------------------------------------------------------
        Context context = new ContextBase(); // a concrete Context implementation

        // first status (INFO) – will be *before* the threshold
        context.getStatusManager().add(new InfoStatus("first info", context));

        // capture the moment just after the first status has been recorded
        long threshold = System.currentTimeMillis();

        // ensure a measurable time gap so that the timestamp of the next
        // statuses is definitely greater than the threshold
        Thread.sleep(10);

        // second status (WARN) – after the threshold
        context.getStatusManager().add(new WarnStatus("second warn", context));

        // third status (ERROR) – also after the threshold and the highest level
        context.getStatusManager().add(new ErrorStatus("third error", context));

        // ------------------------------------------------------------
        // Act – ask StatusUtil for the highest level after the threshold
        // ------------------------------------------------------------
        StatusUtil statusUtil = new StatusUtil(context);
        int highestLevel = statusUtil.getHighestLevel(threshold);

        // ------------------------------------------------------------
        // Assert – the highest level should be ERROR (the greatest level
        // among the statuses whose timestamp is >= the supplied threshold)
        // ------------------------------------------------------------
        assertThat("Highest level after the threshold should be ERROR",
                highestLevel, is(Status.ERROR));
    }
}
