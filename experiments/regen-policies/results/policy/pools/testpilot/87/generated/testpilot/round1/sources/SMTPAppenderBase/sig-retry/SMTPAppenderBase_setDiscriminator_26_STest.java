package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 * The test creates a concrete subclass of {@link SMTPAppenderBase} (the class
 * is abstract) and verifies that the discriminator supplied to {@code setDiscriminator}
 * is stored correctly in the private field {@code discriminator}.
 */
public class SMTPAppenderBase_setDiscriminator_26_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * The generic type is {@code Object} because the discriminator we use does not depend
     * on a specific logging event type.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // The abstract methods of SMTPAppenderBase are implemented with trivial behaviour.

        @Override
        protected String makeSubject(Object event) {
            return "subject";
        }

        @Override
        protected String makeBody(Object event) {
            return "body";
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op – we are not testing sending logic.
        }

        @Override
        protected void send(String subject, String body) {
            // No‑op – we are not testing sending logic.
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // associate the layout with the same context as the appender
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create the appender and a discriminator instance.
        TestSMTPAppender appender = new TestSMTPAppender();
        Discriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Act: set the discriminator.
        appender.setDiscriminator(discriminator);

        // Use reflection to read the private field named "discriminator".
        Field discField = SMTPAppenderBase.class.getDeclaredField("discriminator");
        discField.setAccessible(true);
        Object fieldValue = discField.get(appender);

        // Assert: the field contains the exact same instance we passed.
        assertSame("The discriminator field should reference the instance supplied to setDiscriminator",
                discriminator, fieldValue);

        // Act again: set the discriminator to null.
        appender.setDiscriminator(null);
        Object nullValue = discField.get(appender);

        // Assert: the field is now null.
        assertNull("The discriminator field should be null after setting null", nullValue);
    }
}
