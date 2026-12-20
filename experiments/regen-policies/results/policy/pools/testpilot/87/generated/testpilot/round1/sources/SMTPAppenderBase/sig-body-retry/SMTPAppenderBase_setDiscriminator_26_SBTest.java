package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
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
        public String getSubject() {
            return null;
        }

        @Override
        public String getBody() {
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

        /**
         * {@inheritDoc}
         * <p>
         * The real {@code SMTPAppenderBase} creates a {@link PatternLayout}
         * for the supplied pattern. For the purpose of this test a minimal
         * implementation that returns a correctly initialised {@code PatternLayout}
         * is sufficient.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // the context is provided by the parent AppenderBase class
            layout.setContext(getContext());
            layout.start();
            return layout;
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
