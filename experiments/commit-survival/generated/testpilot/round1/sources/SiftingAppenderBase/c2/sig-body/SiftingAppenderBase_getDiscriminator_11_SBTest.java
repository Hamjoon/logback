package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminator()}.
 */
public class SiftingAppenderBase_getDiscriminator_11_SBTest {

    /**
     * Simple concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> getAppender(String discriminatingValue) {
            // For this test we don't need a real appender.
            return null;
        }
    }

    /**
     * Minimal {@link Discriminator} implementation used as a test double.
     */
    private static class DummyDiscriminator implements Discriminator<Object> {
        @Override
        public String getKey() {
            return "dummyKey";
        }

        @Override
        public String getDiscriminatingValue(Object event) {
            return "dummyValue";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testGetDiscriminator() {
        // Arrange: create the appender and a dummy discriminator.
        TestSiftingAppender appender = new TestSiftingAppender();
        DummyDiscriminator dummy = new DummyDiscriminator();

        // Pre‑condition: discriminator should be null before being set.
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Act: set the discriminator.
        appender.setDiscriminator(dummy);

        // Assert: getDiscriminator returns the exact instance that was set.
        assertSame("getDiscriminator should return the discriminator that was set", dummy, appender.getDiscriminator());
    }
}
