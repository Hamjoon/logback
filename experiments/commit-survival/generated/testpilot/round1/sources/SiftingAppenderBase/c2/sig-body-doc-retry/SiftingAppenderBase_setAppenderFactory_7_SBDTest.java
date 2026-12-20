package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        // a simple discriminator that always returns the same key
        private static final Discriminator<String> DISC = new Discriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                return "CONST";
            }

            @Override
            public String getKey() {
                return "testKey";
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
        };

        @Override
        public Discriminator<String> getDiscriminator() {
            return DISC;
        }

        // The base class already implements start/stop, but we expose them for completeness.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        /**
         * Required abstract method from {@link SiftingAppenderBase}.
         * For the purpose of this test we simply return {@code false},
         * indicating that the event does not mark the end of its life‑cycle.
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create a concrete sifting appender and a mock factory
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field 'appenderFactory' now holds the mock instance
        java.lang.reflect.Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object storedFactory = factoryField.get(appender);
        assertSame("AppenderFactory should be stored unchanged", mockFactory, storedFactory);

        // Act again: set the factory to null
        appender.setAppenderFactory(null);

        // Assert: the field is now null
        assertNull("AppenderFactory should be null after setting null", factoryField.get(appender));
    }
}
