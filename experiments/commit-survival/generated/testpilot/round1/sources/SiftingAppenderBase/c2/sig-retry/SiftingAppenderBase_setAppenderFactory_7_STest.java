package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)} method.
 */
public class SiftingAppenderBase_setAppenderFactory_7_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Discriminator<Object> buildDiscriminator() {
            // A very simple discriminator that always returns the same key.
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "constant-key";
                }

                @Override
                public String getKey() {
                    return "test-key";
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }
            };
        }

        /**
         * {@link SiftingAppenderBase} requires subclasses to define when an event marks the end of
         * the appender's life‑cycle. For the purpose of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        /**
         * Expose the (protected) {@code appenderFactory} field for verification in the test.
         */
        public AppenderFactory<Object> getAppenderFactory() {
            return this.appenderFactory;
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create the appender and a mock factory.
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory on the appender.
        appender.setAppenderFactory(mockFactory);

        // Assert: the getter should return the exact same instance that was set.
        assertSame(
                "The appenderFactory should be the one that was set via setAppenderFactory",
                mockFactory,
                appender.getAppenderFactory()
        );
    }
}
