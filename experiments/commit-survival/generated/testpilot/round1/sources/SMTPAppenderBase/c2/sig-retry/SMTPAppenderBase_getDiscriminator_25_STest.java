package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getDiscriminator()}.
 */
public class SMTPAppenderBase_getDiscriminator_25_STest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it for testing. The generic type is {@code Object} because
     * the discriminator logic does not depend on the concrete event type.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for the purpose of this test.
        }

        @Override
        public void start() {
            // No‑op; we only need the object to be usable.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        /**
         * The only abstract method that {@link SMTPAppenderBase} requires
         * subclasses to implement. For the purposes of this test a trivial
         * layout that returns an empty string is sufficient.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testGetDiscriminator() {
        // -----------------------------------------------------------------
        // 1. When no discriminator has been set, getDiscriminator() should
        //    create a DefaultDiscriminator, start it and return it.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // The discriminator field is initially null, so the call must create one.
        Discriminator<Object> created = appender.getDiscriminator();

        assertNotNull("Discriminator should not be null", created);
        assertTrue("Discriminator should be an instance of DefaultDiscriminator",
                created instanceof DefaultDiscriminator);

        // The created discriminator must have been started.
        assertTrue("DefaultDiscriminator should be started",
                ((LifeCycle) created).isStarted());

        // -----------------------------------------------------------------
        // 2. When a custom discriminator is supplied via setDiscriminator(),
        //    getDiscriminator() must return exactly that instance.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDisc = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        // No need to stub start/stop; they are not invoked for a user‑supplied disc.

        appender.setDiscriminator(mockDisc);
        Discriminator<Object> retrieved = appender.getDiscriminator();

        assertSame("getDiscriminator should return the discriminator set via setDiscriminator",
                mockDisc, retrieved);
    }
}
