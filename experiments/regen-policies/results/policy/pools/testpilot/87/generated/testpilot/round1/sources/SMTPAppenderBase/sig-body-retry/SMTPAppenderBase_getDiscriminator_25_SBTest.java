package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getDiscriminator_25_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of this test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<String> cb) {
                // No‑op for the purpose of this test
            }

            // The abstract methods required by SMTPAppenderBase
            @Override
            protected Layout<String> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }

            @Override
            protected Layout<String> makeSubjectLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }

            @Override
            protected Layout<String> makeBodyLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // Set a discriminator and verify that the getter returns the same instance
        Discriminator<String> discriminator = new DefaultDiscriminator<>();
        appender.setDiscriminator(discriminator);
        assertSame("Getter should return the discriminator that was set", discriminator, appender.getDiscriminator());
    }
}
