package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_STest {

    @Test
    public void testGetDiscriminatorKey() {
        // Create a mock discriminator that returns a known key.
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");

        // Create a concrete instance of the abstract SiftingAppenderBase.
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> getAppender(String discriminatingValue) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test.
                return false;
            }
        };

        // Inject the mock discriminator.
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminatorKey() returns the key supplied by the discriminator.
        String key = appender.getDiscriminatorKey();
        assertEquals("myTestKey", key);
    }
}
