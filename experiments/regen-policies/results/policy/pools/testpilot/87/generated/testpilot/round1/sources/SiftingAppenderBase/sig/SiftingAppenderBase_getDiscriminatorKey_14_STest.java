package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_getDiscriminatorKey_14_STest {

    @Test
    public void testGetDiscriminatorKey() {
        // Arrange: create a mock discriminator that returns a known key
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = mock(Discriminator.class);
        when(mockDiscriminator.getKey()).thenReturn("expectedKey");

        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }

            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }
        };

        // Inject the mock discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Act: retrieve the discriminator key via the method under test
        String actualKey = appender.getDiscriminatorKey();

        // Assert: the returned key matches the one supplied by the mock
        assertEquals("expectedKey", actualKey);
        // Verify that the appender indeed queried the discriminator for its key
        verify(mockDiscriminator, times(1)).getKey();
    }
}
