package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SiftingAppenderBase_getDiscriminator_11_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test – simply return false
                return false;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock Discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Set the discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminator returns the same instance that was set
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());

        // Additional assertion using Hamcrest for completeness
        assertThat(appender.getDiscriminator(), Matchers.sameInstance(mockDiscriminator));
    }
}
