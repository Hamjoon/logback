package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that satisfies
     * all abstract methods in the current Logback version.
     */
    private static class MinimalAppender extends SiftingAppenderBase<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected void buildAppender(Object eventObject) {
            // no‑op
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test the event never marks end‑of‑life.
            return false;
        }
    }

    @Test
    public void testGetDiscriminatorKey() throws Exception {
        // 1. When no discriminator is set, the method should return null.
        MinimalAppender appender = new MinimalAppender();
        assertNull("Discriminator key should be null when discriminator is not set",
                appender.getDiscriminatorKey());

        // 2. When a discriminator is set, the method should return its key.
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator =
                (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myKey");

        // Inject the mock discriminator via reflection (the field is package‑private/protected).
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        discriminatorField.set(appender, mockDiscriminator);

        assertEquals("Discriminator key should be the one provided by the discriminator",
                "myKey", appender.getDiscriminatorKey());
    }
}
