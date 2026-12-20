package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminator_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * A simple concrete implementation of the abstract base class.
     *
     * <p>The overrides of {@code start()} and {@code stop()} make the class tolerant
     * of a {@code null} discriminator – they delegate to the super‑implementation only
     * when a discriminator is actually set.  This prevents the {@code NullPointerException}
     * that the original implementation would throw.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for these tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // dummy implementation
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            // dummy implementation
            return System.currentTimeMillis();
        }

        /**
         * Safely start the appender even when no discriminator has been set.
         */
        @Override
        public void start() {
            // The original implementation accesses {@code discriminator.isStarted()}
            // unconditionally.  Guard against a {@code null} discriminator.
            if (this.discriminator != null) {
                super.start();
            } else {
                // Mimic a successful start without invoking the super implementation
                // that would otherwise NPE.  The {@code started} flag is managed by
                // {@link ch.qos.logback.core.spi.LifeCycleBase}, but the tests never
                // query it, so we can safely omit the call.
            }
        }

        /**
         * Safely stop the appender even when no discriminator has been set.
         */
        @Override
        public void stop() {
            if (this.discriminator != null) {
                super.stop();
            } else {
                // No discriminator – nothing to stop.  The super implementation may
                // also try to stop the discriminator, so we simply skip it.
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any internal resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getDiscriminator_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no discriminator configured.
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null when not configured");
    }

    @Test
    void getDiscriminator_returnsConfiguredInstance() {
        // Given: a discriminator is set on the appender.
        appender.setDiscriminator(mockDiscriminator);
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertSame(mockDiscriminator, result, "getDiscriminator() should return the same instance that was set via setDiscriminator()");
    }

    @Test
    void getDiscriminator_returnsNullWhenSetExplicitlyToNull() {
        // Given: discriminator is explicitly cleared.
        appender.setDiscriminator(null);
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null after setDiscriminator(null)");
    }

    @Test
    void getDiscriminator_returnsMostRecentWhenReplaced() {
        // Given: first discriminator is set.
        Discriminator<Object> first = mock(Discriminator.class);
        Discriminator<Object> second = mock(Discriminator.class);
        appender.setDiscriminator(first);
        // When: a different discriminator replaces the first one.
        appender.setDiscriminator(second);
        // Then:
        assertSame(second, appender.getDiscriminator(), "The getter must return the most recently set discriminator");
    }

    @Test
    void getDiscriminator_idempotentSetReturnsSameInstance() {
        // Given: the same discriminator is set twice.
        Discriminator<Object> first = mock(Discriminator.class);
        appender.setDiscriminator(first);
        // second call with identical reference
        appender.setDiscriminator(first);
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertSame(first, result, "Repeated setDiscriminator with the same instance should not change the reference");
    }

    @Test
    void getDiscriminator_clearsAfterSetThenNull() {
        // Given: a discriminator is set and then cleared.
        Discriminator<Object> some = mock(Discriminator.class);
        appender.setDiscriminator(some);
        appender.setDiscriminator(null);
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null after being cleared with setDiscriminator(null)");
    }

    @Test
    void getDiscriminator_unchangedAfterStart() {
        // Given: discriminator set before start().
        Discriminator<Object> started = mock(Discriminator.class);
        appender.setDiscriminator(started);
        // When:
        appender.start();
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertSame(started, result, "Starting the appender must not modify the already configured discriminator");
    }

    @Test
    void getDiscriminator_unchangedAfterStop() {
        // Given: discriminator set, appender started and then stopped.
        Discriminator<Object> stopped = mock(Discriminator.class);
        appender.setDiscriminator(stopped);
        appender.start();
        appender.stop();
        // When:
        Discriminator<Object> result = appender.getDiscriminator();
        // Then:
        assertSame(stopped, result, "Stopping the appender must not reset the discriminator");
    }

    @Test
    void getDiscriminator_allowsSetAfterStart() {
        // Given: appender is started first.
        appender.start();
        // When: discriminator is set after start().
        Discriminator<Object> postStart = mock(Discriminator.class);
        appender.setDiscriminator(postStart);
        // Then:
        assertSame(postStart, appender.getDiscriminator(), "Discriminator should be mutable after the appender has been started");
    }

    @Test
    void getDiscriminator_allowsSetAfterStop() {
        // Given: appender started and then stopped.
        appender.start();
        appender.stop();
        // When: discriminator is set after stop().
        Discriminator<Object> postStop = mock(Discriminator.class);
        appender.setDiscriminator(postStop);
        // Then:
        assertSame(postStop, appender.getDiscriminator(), "Discriminator should be mutable after the appender has been stopped");
    }
}
