package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SiftingAppenderBase_setDiscriminator_12_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise the {@code setDiscriminator} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> createAppender(String discriminatingValue) {
            // Return a very simple, started appender – its behaviour is irrelevant for this test.
            AppenderBase<Object> dummy = new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
            dummy.start();
            return dummy;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test the lifecycle of the event is irrelevant.
            // Returning false means the event does not signal the end of life of a
            // discriminated appender.
            return false;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the appender and a mock discriminator.
        TestSiftingAppender appender = new TestSiftingAppender();
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Pre‑condition: the discriminator should be null before we set it.
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Act: set a non‑null discriminator.
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the internal field must now reference the same instance we passed.
        assertSame("Discriminator should be the instance that was set", mockDiscriminator,
                appender.getDiscriminator());

        // Act: set the discriminator to null.
        appender.setDiscriminator(null);

        // Assert: the internal field must be cleared.
        assertNull("Discriminator should be null after being cleared", appender.getDiscriminator());
    }
}
