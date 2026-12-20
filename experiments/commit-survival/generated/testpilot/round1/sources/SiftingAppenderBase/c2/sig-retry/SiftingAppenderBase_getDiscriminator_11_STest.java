package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#getDiscriminator()}.
 * <p>
 * The original test failed because {@link SiftingAppenderBase} has an additional
 * abstract method {@code eventMarksEndOfLife(E)} that was not overridden in the
 * anonymous subclass.  This implementation provides a trivial override so the
 * subclass can be instantiated.
 * </p>
 */
public class SiftingAppenderBase_getDiscriminator_11_STest {

    @Test
    public void testGetDiscriminator() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }

            @Override
            protected boolean eventMarksEndOfLife(String eventObject) {
                // For the purpose of this test the event never marks end‑of‑life
                return false;
            }
        };

        // Initially the discriminator should be null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and set it
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // Verify that getDiscriminator returns the same instance that was set
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
