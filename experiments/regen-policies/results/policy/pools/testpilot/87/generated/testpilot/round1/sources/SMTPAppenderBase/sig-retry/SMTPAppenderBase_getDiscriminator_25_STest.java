package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getDiscriminator()}.
 */
public class SMTPAppenderBase_getDiscriminator_25_STest {

    @Test
    public void testGetDiscriminator() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            // The abstract method that must be implemented for the test to compile.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Return null – the layout is not needed for this particular test.
                return null;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // Create a mock discriminator and set it on the appender
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // After setting, getDiscriminator must return the same instance
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());

        // Verify that the returned object implements the Discriminator interface
        assertTrue("Returned object must be a Discriminator",
                appender.getDiscriminator() instanceof Discriminator);
    }
}
