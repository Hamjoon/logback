package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.classic.spi.ILoggingEvent;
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
        Discriminator<ILoggingEvent> mockDiscriminator = (Discriminator<ILoggingEvent>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");

        // Create a concrete instance of the abstract SiftingAppenderBase.
        SiftingAppenderBase<ILoggingEvent> appender = new SiftingAppenderBase<ILoggingEvent>() {
            @Override
            protected Appender<ILoggingEvent> getAppender(String discriminatingValue) {
                // Not needed for this test.
                return null;
            }
        };

        // Inject the mock discriminator.
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminatorKey() returns the key supplied by the discriminator.
        String key = appender.getDiscriminatorKey();
        assertEquals("myTestKey", key);
    }
}
