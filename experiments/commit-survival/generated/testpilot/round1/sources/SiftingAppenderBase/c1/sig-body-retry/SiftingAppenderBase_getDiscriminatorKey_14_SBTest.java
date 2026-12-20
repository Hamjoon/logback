package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes a setter for the protected {@code discriminator} field.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the base functionality for the test.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test we consider that events never mark end‑of‑life.
            return false;
        }

        public void setDiscriminator(Discriminator<Object> d) {
            this.discriminator = d;
        }
    }

    @Test
    public void testGetDiscriminatorKey() {
        // Arrange: create the test appender.
        TestSiftingAppender appender = new TestSiftingAppender();

        // 1. When no discriminator is set, the method should return null.
        assertNull("Discriminator key should be null when discriminator is not set",
                appender.getDiscriminatorKey());

        // 2. When a discriminator is present, its key should be returned.
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");
        appender.setDiscriminator(mockDiscriminator);

        assertEquals("Discriminator key should be delegated to the discriminator",
                "myTestKey", appender.getDiscriminatorKey());
    }
}
