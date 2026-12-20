package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SiftingAppenderBase_setDiscriminator_12_STest {

    /**
     * Verifies that {@code setDiscriminator} stores the supplied discriminator
     * in the internal {@code discriminator} field.
     */
    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create a concrete SiftingAppenderBase instance and a dummy discriminator
        TestSiftingAppender appender = new TestSiftingAppender();

        DummyDiscriminator dummyDiscriminator = new DummyDiscriminator();

        // Act: set the discriminator
        appender.setDiscriminator(dummyDiscriminator);

        // Assert: the private field "discriminator" now references the same instance
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object fieldValue = discriminatorField.get(appender);
        assertSame("The discriminator field should contain the instance passed to setDiscriminator",
                dummyDiscriminator, fieldValue);
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for instantiation.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> getAppender(String discriminatingValue) {
            // For this test we never need a real appender, so return null.
            return null;
        }

        /**
         * Indicates whether the supplied event marks the end of its life‑cycle.
         * For the purpose of this test we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }
    }

    /**
     * Simple {@link Discriminator} implementation that returns a constant key/value.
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
}
