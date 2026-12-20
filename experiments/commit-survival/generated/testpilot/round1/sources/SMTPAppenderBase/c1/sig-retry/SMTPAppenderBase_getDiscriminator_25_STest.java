package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getDiscriminator()}.
 */
public class SMTPAppenderBase_getDiscriminator_25_STest {

    /**
     * Verifies that {@code getDiscriminator()} returns {@code null} when no discriminator
     * has been set and returns the exact instance that was supplied via {@code setDiscriminator}
     * after it has been set.
     */
    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // The concrete implementation is not needed for this test.
                return null;
            }
        };

        // Initially no discriminator should be configured
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // Create a mock discriminator and set it on the appender
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // After setting, getDiscriminator must return the same instance
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
