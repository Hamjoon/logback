package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminator()}.
 */
public class SiftingAppenderBase_getDiscriminator_11_STest {

    @Test
    public void testGetDiscriminator() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            protected Appender<String> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(String event) {
                // Not needed for this test – simply return false
                return false;
            }
        };

        // By default the discriminator should be null
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // Create a mock Discriminator and set it on the appender
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // The getter must return the exact instance that was set
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
