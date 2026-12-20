package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftingAppenderBase#getDiscriminator()}.
 */
public class SiftingAppenderBase_getDiscriminator_11_STest {

    /**
     * Verifies that {@code getDiscriminator()} returns the discriminator that was
     * previously set via {@code setDiscriminator(...)} and that it is {@code null}
     * before any discriminator is assigned.
     */
    @Test
    public void testGetDiscriminator() {
        // Create a concrete instance of the abstract SiftingAppenderBase.
        class ConcreteSiftingAppender extends SiftingAppenderBase<String> {
            @Override
            protected Appender<String> buildAppender(String discriminatingValue) {
                // For this test the actual appender construction is irrelevant.
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(String event) {
                // The test does not depend on this logic; simply return false.
                return false;
            }
        }

        ConcreteSiftingAppender appender = new ConcreteSiftingAppender();

        // Initially no discriminator should be present.
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and assign it.
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // The getter must return the exact instance that was set.
        assertSame("Getter should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
