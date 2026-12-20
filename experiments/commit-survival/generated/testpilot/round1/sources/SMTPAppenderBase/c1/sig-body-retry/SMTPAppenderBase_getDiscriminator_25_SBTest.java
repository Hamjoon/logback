package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SMTPAppenderBase#getDiscriminator()}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li> {@code CyclicBuffer} resides in {@code ch.qos.logback.core.helpers}, not directly under {@code ch.qos.logback.core}.</li>
 *   <li> {@code SMTPAppenderBase} is abstract and requires implementations of several layout‑creation methods.</li>
 * </ul>
 * This version provides a minimal concrete subclass that implements the missing abstract methods
 * (returning {@code null} as they are irrelevant for the discriminator test) and uses the correct import
 * for {@code CyclicBuffer}.
 */
public class SMTPAppenderBase_getDiscriminator_25_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Minimal concrete subclass of the abstract SMTPAppenderBase
        class TestAppender extends SMTPAppenderBase<String> {
            @Override
            protected void sendBuffer(CyclicBuffer<String> cb) {
                // No‑op implementation for testing purposes
            }

            // The following abstract methods are required by SMTPAppenderBase.
            // They are not needed for this test, so we return null.
            @Override
            protected Layout<String> makeSubjectLayout(String pattern) {
                return null;
            }

            @Override
            protected Layout<String> makeBodyLayout(String pattern) {
                return null;
            }

            @Override
            protected Layout<String> makeNewToPatternLayout(String pattern) {
                return null;
            }
        }

        TestAppender appender = new TestAppender();

        // Before any discriminator is set, the getter should return null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and assign it to the appender
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // The getter must return the exact instance that was set
        assertSame("getDiscriminator() should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
