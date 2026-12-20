package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AppenderBase#isStarted()}.
 */
public class AppenderBase_isStarted_6_STest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * exercise the lifecycle methods.
     */
    private static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only care about the lifecycle behaviour.
        }
    }

    @Test
    public void testIsStarted() {
        DummyAppender appender = new DummyAppender();

        // Initially the appender has not been started.
        assertThat("Appender should not be started before start()", appender.isStarted(),
                Matchers.is(false));

        // After calling start() it must report as started.
        appender.start();
        assertThat("Appender should be started after start()", appender.isStarted(),
                Matchers.is(true));

        // After calling stop() it must report as not started again.
        appender.stop();
        assertThat("Appender should not be started after stop()", appender.isStarted(),
                Matchers.is(false));
    }
}
