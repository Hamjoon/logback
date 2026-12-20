package ch.qos.logback.core.net;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SMTPAppenderBase_setDiscriminator_26_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it. The generic type is {@code Object} because the discriminator
     * does not depend on the actual event type for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        /**
         * Provide a dummy layout for the subject. The concrete layout is irrelevant
         * for this test, so we simply return an empty string for any event.
         */
        @Override
        protected LayoutBase<Object> makeSubjectLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }

        /**
         * Provide a dummy layout for the "To" address pattern. Again, the actual
         * formatting is not needed for the discriminator test.
         */
        @Override
        protected LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create the appender and a discriminator instance
        TestSMTPAppender appender = new TestSMTPAppender();
        Discriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Act: set the discriminator
        appender.setDiscriminator(discriminator);

        // Assert: the private field "discriminator" now holds the same instance
        Field field = SMTPAppenderBase.class.getDeclaredField("discriminator");
        field.setAccessible(true);
        Object fieldValue = field.get(appender);
        assertSame("Discriminator should be stored unchanged", discriminator, fieldValue);

        // Act again: set discriminator to null
        appender.setDiscriminator(null);

        // Assert: the field is now null
        fieldValue = field.get(appender);
        assertNull("Discriminator should be null after setting null", fieldValue);
    }
}
