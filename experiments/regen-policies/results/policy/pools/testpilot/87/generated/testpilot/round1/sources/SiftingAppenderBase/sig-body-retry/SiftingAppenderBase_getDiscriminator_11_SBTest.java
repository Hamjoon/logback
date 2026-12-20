package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminator()}.
 */
public class SiftingAppenderBase_getDiscriminator_11_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a mock Discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Create a minimal concrete SiftingAppenderBase implementation
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test the lifecycle handling is irrelevant
                return false;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Set the mock discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminator returns the same instance that was set
        Discriminator<Object> returned = appender.getDiscriminator();
        assertSame("getDiscriminator should return the discriminator that was set", mockDiscriminator, returned);
    }
}
