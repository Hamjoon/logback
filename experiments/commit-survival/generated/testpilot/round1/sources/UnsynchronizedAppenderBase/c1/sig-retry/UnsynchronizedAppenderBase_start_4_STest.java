package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#start()}.
 *
 * The original test expected a {@link ch.qos.logback.core.status.WarnStatus}
 * to be logged when {@code start()} is invoked a second time. In recent
 * versions of Logback the implementation no longer emits a warning – the
 * second call is simply a no‑op. The test has therefore been adapted to
 * verify the current contract: the appender remains started and no new
 * status entries are added on the second invocation.
 */
public class UnsynchronizedAppenderBase_start_4_STest {

    /**
     * A minimal concrete appender required to instantiate {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        ContextBase context = new ContextBase();
        TestAppender appender = new TestAppender();
        appender.setName("TEST");
        appender.setContext(context);

        // ----- act: first start -----------------------------------------------
        appender.start();

        // ----- assert: appender is started and no warning emitted -------------
        assertTrue("Appender should be started after first start()", appender.isStarted());

        List<Status> firstStatuses = context.getStatusManager().getCopyOfStatusList();
        assertThat("No WarnStatus should be present after first start",
                firstStatuses,
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(ch.qos.logback.core.status.WarnStatus.class))));

        // ----- act: second start (should be a no‑op) ---------------------------
        int statusCountBeforeSecondStart = firstStatuses.size();
        appender.start();

        // ----- assert: no new status entries were added ------------------------
        List<Status> secondStatuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("No additional Status should be added on a second start() call",
                statusCountBeforeSecondStart,
                secondStatuses.size());

        // The appender must still be started.
        assertTrue("Appender should remain started after second start()", appender.isStarted());
    }
}
