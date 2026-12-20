package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SMTPAppenderBase_setDiscriminator_26_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and expose the protected {@code discriminator} field for
     * verification.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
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

        /**
         * The abstract factory methods required by {@link SMTPAppenderBase}.
         * For the purpose of this test they can simply return {@code null}
         * because the layout objects are never used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout(String pattern) {
            return null;
        }

        /**
         * Exposes the protected {@code discriminator} field.
         */
        public Discriminator<Object> getDiscriminator() {
            return this.discriminator;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the appender and a mock discriminator
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Pre‑condition: discriminator should be null
        assertNull("Discriminator should be null before setting", appender.getDiscriminator());

        // Act: set a non‑null discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the internal field is the same instance we passed
        assertSame("Discriminator should be set to the provided instance",
                mockDiscriminator, appender.getDiscriminator());

        // Act: set the discriminator to null
        appender.setDiscriminator(null);

        // Assert: the internal field is cleared
        assertNull("Discriminator should be null after setting null", appender.getDiscriminator());
    }
}
