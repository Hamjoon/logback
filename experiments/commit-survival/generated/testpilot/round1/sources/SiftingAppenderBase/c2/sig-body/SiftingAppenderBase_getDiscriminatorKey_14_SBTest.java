package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_SBTest {

    /**
     * Verifies that {@code getDiscriminatorKey()} returns {@code null}
     * when no discriminator is configured and returns the key supplied by
     * the discriminator after it has been set.
     */
    @Test
    public void testGetDiscriminatorKey() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        class ConcreteSiftingAppender extends SiftingAppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }

            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // not needed for this test
                return null;
            }
        }

        ConcreteSiftingAppender appender = new ConcreteSiftingAppender();

        // 1. No discriminator set → should return null
        assertNull("Discriminator key should be null when discriminator is not set",
                appender.getDiscriminatorKey());

        // 2. Set a mock discriminator and verify the key is returned
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");

        // The protected setter is accessible from the subclass instance
        appender.setDiscriminator(mockDiscriminator);

        assertEquals("Discriminator key should be the value provided by the discriminator",
                "myTestKey", appender.getDiscriminatorKey());
    }
}
