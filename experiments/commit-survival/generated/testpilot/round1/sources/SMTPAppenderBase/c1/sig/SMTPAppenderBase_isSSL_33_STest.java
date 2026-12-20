package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code isSSL()} / {@code setSSL()} methods.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        protected Layout<ILoggingEvent> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // No‑op – sending email is out of scope for this unit test
        }
    }

    @Test
    public void testIsSSL() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the SSL flag should be false
        assertFalse("SSL should be false by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change
        appender.setSSL(true);
        assertTrue("SSL should be true after setting true", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setting false", appender.isSSL());
    }
}
