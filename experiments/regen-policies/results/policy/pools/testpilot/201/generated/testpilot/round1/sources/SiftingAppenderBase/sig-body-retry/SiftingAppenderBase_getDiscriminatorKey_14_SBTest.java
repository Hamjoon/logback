package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise the {@code getDiscriminatorKey()} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // No real appender needed for this test.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test we never consider an event to mark end‑of‑life.
            return false;
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }
    }

    @Test
    public void testGetDiscriminatorKey() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // 1. When no discriminator is set the method must return null.
        assertNull("Discriminator key should be null when discriminator is not configured",
                appender.getDiscriminatorKey());

        // 2. When a discriminator is set the method must return the key supplied by it.
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");

        appender.setDiscriminator(mockDiscriminator);

        assertEquals("Discriminator key should be delegated to the configured discriminator",
                "myTestKey", appender.getDiscriminatorKey());
    }
}
