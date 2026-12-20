package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#getDiscriminator()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * The anonymous subclass now provides a minimal implementation that simply
 * returns {@code null}, which is sufficient for this unit‑test.
 */
public class SMTPAppenderBase_getDiscriminator_25_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected ch.qos.logback.core.Layout<Object> makeNewToPatternLayout(String pattern) {
                // The test does not need a real layout, so we return null.
                return null;
            }
        };

        // Before any discriminator is set, the getter should return null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and assign it to the appender
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // The getter must now return the exact instance that was set
        assertSame("getDiscriminator() should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
