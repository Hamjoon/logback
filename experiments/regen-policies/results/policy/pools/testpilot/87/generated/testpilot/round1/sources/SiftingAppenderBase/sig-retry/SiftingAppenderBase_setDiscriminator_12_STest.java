package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SiftingAppenderBase_setDiscriminator_12_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code setDiscriminator}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // No real appender is needed for this test.
            return null;
        }

        @Override
        protected void stopAppender(Appender<Object> appender) {
            // No‑op for the test.
        }

        @Override
        protected Appender<Object> getAppender(String discriminatingValue) {
            // No real appender is needed for this test.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test the event never marks end‑of‑life.
            return false;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the appender and a mock discriminator.
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator on the appender.
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the discriminator stored inside the appender is the same instance we passed.
        assertSame("The discriminator should be stored unchanged", mockDiscriminator, appender.getDiscriminator());
    }
}
