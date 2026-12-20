package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link AppenderBase#isStarted()}.
 */
public class AppenderBase_isStarted_6_SBTest {

    /**
     * Verifies that the {@code started} flag of {@link AppenderBase}
     * reflects the lifecycle methods {@code start()} and {@code stop()}.
     */
    @Test
    public void testIsStarted() {
        // Create a minimal concrete AppenderBase implementation.
        class TestAppender extends AppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing.
            }
        }

        TestAppender appender = new TestAppender();

        // Initially the appender should not be started.
        assertThat("Appender should be stopped before start()", appender.isStarted(), is(false));

        // After calling start(), the appender must report started.
        appender.start();
        assertThat("Appender should be started after start()", appender.isStarted(), is(true));

        // After calling stop(), the appender must report not started again.
        appender.stop();
        assertThat("Appender should be stopped after stop()", appender.isStarted(), is(false));
    }
}
