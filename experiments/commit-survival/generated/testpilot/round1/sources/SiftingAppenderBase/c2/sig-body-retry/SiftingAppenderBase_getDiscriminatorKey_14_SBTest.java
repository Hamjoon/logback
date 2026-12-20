package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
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
        // Minimal concrete subclass of the abstract SiftingAppenderBase
        class ConcreteSiftingAppender extends SiftingAppenderBase<Object> {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not needed for this test – simply return false
                return false;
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

        // The protected setter is accessible because the test resides in the same package
        appender.setDiscriminator(mockDiscriminator);

        assertEquals("Discriminator key should be the value provided by the discriminator",
                "myTestKey", appender.getDiscriminatorKey());
    }
}
