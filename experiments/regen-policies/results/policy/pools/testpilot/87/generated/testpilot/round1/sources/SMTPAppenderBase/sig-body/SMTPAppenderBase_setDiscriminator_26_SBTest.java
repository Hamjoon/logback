package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setDiscriminator_26_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * exposes the protected {@code discriminator} field via a getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject() {
            return null;
        }

        @Override
        protected String getBody() {
            return null;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        /** Expose the protected discriminator for verification. */
        public Discriminator<Object> getDiscriminator() {
            return this.discriminator;
        }
    }

    @Test
    public void testSetDiscriminator() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // initially no discriminator is set
        assertNull("Discriminator should be null before setting", appender.getDiscriminator());

        // set a concrete discriminator and verify it is stored
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame("Discriminator should be the same instance that was set", disc, appender.getDiscriminator());

        // setting null should clear the discriminator
        appender.setDiscriminator(null);
        assertNull("Discriminator should be null after setting null", appender.getDiscriminator());
    }
}
