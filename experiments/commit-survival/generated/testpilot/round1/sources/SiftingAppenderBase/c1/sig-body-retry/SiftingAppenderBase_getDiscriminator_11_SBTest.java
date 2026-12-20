package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SiftingAppenderBase_getDiscriminator_11_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // no‑op for testing – simply indicate the event does not mark end‑of‑life
                return false;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and set it on the appender
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminator returns the same instance that was set
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
