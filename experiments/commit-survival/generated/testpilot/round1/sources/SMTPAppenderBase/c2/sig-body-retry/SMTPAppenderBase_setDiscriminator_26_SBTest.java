package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SMTPAppenderBase_setDiscriminator_26_SBTest {

    @Test
    public void testSetDiscriminator() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object event) {
                return null;
            }

            @Override
            protected String getBody(Object event) {
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple stub implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                return layout;
            }
        };

        // Prepare a discriminator instance
        Discriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Invoke the method under test
        appender.setDiscriminator(discriminator);

        // Use reflection to verify that the private field was set correctly
        Field field = SMTPAppenderBase.class.getDeclaredField("discriminator");
        field.setAccessible(true);
        Object actual = field.get(appender);

        assertSame(
                "The discriminator field should reference the instance passed to setDiscriminator",
                discriminator,
                actual);
    }
}
