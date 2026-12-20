package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#start()}.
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
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(WarnStatus.class))));

        // ----- act: second start (should be a no‑op with a warning) ----------
        appender.start();

        // ----- assert: a WarnStatus about already‑started appender appears ----
        List<Status> secondStatuses = context.getStatusManager().getCopyOfStatusList();

        boolean warnFound = secondStatuses.stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("already started"));

        assertTrue("A WarnStatus indicating the appender was already started should be logged",
                warnFound);
    }
}
