package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code setAppenderFactory} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBTest {

    /**
     * Verifies that {@code setAppenderFactory} stores the supplied factory
     * in the private {@code appenderFactory} field.
     */
    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender appender = new TestSiftingAppender();

        // Create a mock AppenderFactory
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field holds the same reference
        Field field = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        field.setAccessible(true);
        Object storedFactory = field.get(appender);
        assertSame("The appenderFactory field should contain the factory passed to setAppenderFactory",
                mockFactory, storedFactory);
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        public Discriminator<String> getDiscriminator() {
            // Simple discriminator that always returns the same key.
            return new Discriminator<String>() {
                @Override
                public String getDiscriminatingValue(String event) {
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
         * Required abstract method from {@link SiftingAppenderBase}.
         * For the purpose of this test we simply return {@code false},
         * indicating that the event does not mark the end of its life.
         */
        @Override
        public boolean eventMarksEndOfLife(String event) {
            return false;
        }
    }
}
