package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#getDiscriminator()}.
 */
public class SiftingAppenderBase_getDiscriminator_11_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase}
     * required for instantiation in the test.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * The abstract method introduced in newer Logback versions.
         * For the purpose of this test its implementation can be trivial.
         */
        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            // No special end‑of‑life handling needed for this test.
            return false;
        }
    }

    @Test
    public void testGetDiscriminator() {
        // Arrange: create the concrete appender and a mock discriminator.
        TestSiftingAppender appender = new TestSiftingAppender();
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Pre‑condition: before setting, the discriminator should be null.
        assertNull("Discriminator should be null before it is set", appender.getDiscriminator());

        // Act: set the mock discriminator.
        appender.setDiscriminator(mockDiscriminator);

        // Assert: getDiscriminator must return the exact instance that was set.
        assertSame("getDiscriminator should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}
