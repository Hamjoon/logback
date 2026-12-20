package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a context and populate its StatusManager
        // ------------------------------------------------------------
        Context context = new ContextBase();               // a concrete Context implementation
        // first status (INFO) – will be *before* the threshold
        context.getStatusManager().add(new Status(Status.INFO, "first info"));
        // capture the moment just after the first status has been recorded
        long threshold = System.currentTimeMillis();

        // ensure a measurable time gap so that the timestamp of the next
        // statuses is definitely greater than the threshold
        Thread.sleep(10);

        // second status (WARN) – after the threshold
        context.getStatusManager().add(new Status(Status.WARN, "second warn"));
        // third status (ERROR) – also after the threshold and the highest level
        context.getStatusManager().add(new Status(Status.ERROR, "third error"));

        // ------------------------------------------------------------
        // Act – ask StatusUtil for the highest level after the threshold
        // ------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(threshold);

        // ------------------------------------------------------------
        // Assert – the highest level should be ERROR (the greatest level
        // among the statuses whose timestamp is >= the supplied threshold)
        // ------------------------------------------------------------
        assertThat("Highest level after the threshold should be ERROR",
                highestLevel, is(Status.ERROR));
    }
}
