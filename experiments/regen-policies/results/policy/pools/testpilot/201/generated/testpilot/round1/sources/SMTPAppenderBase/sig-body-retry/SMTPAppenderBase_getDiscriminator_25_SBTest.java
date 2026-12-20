package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getDiscriminator()}.
 */
public class SMTPAppenderBase_getDiscriminator_25_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeBodyLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null; // not needed for this test
            }
        };

        // 1. Verify the default state (no discriminator set)
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // 2. Set a mock discriminator and verify the getter returns the same instance
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);
        assertSame("getDiscriminator() should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
