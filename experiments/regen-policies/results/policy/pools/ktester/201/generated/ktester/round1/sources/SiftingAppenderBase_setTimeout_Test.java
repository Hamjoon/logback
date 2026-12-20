package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setTimeout_Test {

    private SiftingAppenderBase<String> appender;

    /**
     * Minimal concrete implementation of the abstract {@link SiftingAppenderBase}.
     * It also provides a dummy {@link Discriminator} so that {@code start()}
     * does not throw NPE.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        /**
         * A no‑op discriminator that always returns a constant key/value.
         */
        private static final Discriminator<String> DUMMY_DISCRIMINATOR = new Discriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "default";
            }

            @Override
            public String getKey() {
                // The key is used only for naming purposes; any constant works.
                return "dummyKey";
            }

            // -----------------------------------------------------------------
            // LifeCycle methods required by the Discriminator interface.
            // The dummy implementation is always considered started.
            // -----------------------------------------------------------------
            @Override
            public void start() {
                // No‑op
            }

            @Override
            public void stop() {
                // No‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        @Override
        public void start() {
            // Ensure the base class sees a non‑null, started discriminator.
            this.discriminator = DUMMY_DISCRIMINATOR;
            super.start();
        }

        @Override
        protected void append(String event) {
            // No‑op – not needed for timeout tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // Never ends life in this simple test.
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // instantiate a fresh concrete appender before each test
        appender = new TestSiftingAppender();
        // start the appender so that internal state is initialised as in real usage
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the appender to release any internal resources (tracker, etc.)
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void setTimeout_ShouldReplaceExistingTimeout() {
        // given: a distinct Duration instance (5 seconds)
        Duration newTimeout = new Duration(5_000L);
        // when: setTimeout is invoked
        appender.setTimeout(newTimeout);
        // then: the getter must return the *same* instance (reference equality)
        assertSame(newTimeout, appender.getTimeout(), "setTimeout should store the provided Duration instance");
    }

    @Test
    void setTimeout_WithNull_ShouldAllowNullValue() {
        // given: a null Duration
        Duration nullTimeout = null;
        // when: setTimeout is called with null
        appender.setTimeout(nullTimeout);
        // then: getTimeout should return null (the method does not guard against null)
        assertNull(appender.getTimeout(), "setTimeout should accept null and reflect it in getTimeout");
    }

    @Test
    void defaultTimeout_ShouldBeInitializedToAppenderTrackerDefault() {
        // The default timeout is initialised to AppenderTracker.DEFAULT_TIMEOUT
        // which is a constant defined in AppenderTracker. We only verify that it
        // is non‑null and has a positive millisecond value.
        Duration defaultTimeout = appender.getTimeout();
        assertNotNull(defaultTimeout, "Default timeout must not be null");
        assertTrue(defaultTimeout.getMilliseconds() > 0, "Default timeout should be a positive duration");
    }

    @Test
    void setTimeout_ShouldSurviveStopAndStartCycle() {
        // given: a custom timeout set before stopping the appender (12 seconds)
        Duration customTimeout = new Duration(12_000L);
        appender.setTimeout(customTimeout);
        // when: the appender is stopped and started again
        appender.stop();
        appender.start();
        // then: the previously set timeout must still be present
        assertSame(customTimeout, appender.getTimeout(), "Timeout set before stop/start should be retained after restart");
    }
}
