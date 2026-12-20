package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setSmtpPort(int)}.
 */
public class SMTPAppenderBase_setSmtpPort_18_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSmtpPort} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: we are not testing sending logic here.
        }
    }

    @Test
    public void testSetSmtpPort() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default port (as defined in SMTPAppenderBase) is 25.
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port to a typical alternative (e.g., 587) and verify.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSmtpPort", newPort,
                appender.getSmtpPort());

        // Edge case: set to zero (some SMTP servers accept 0 as “any” port). Ensure the
        // value is stored unchanged.
        int zeroPort = 0;
        appender.setSmtpPort(zeroPort);
        assertEquals("SMTP port should accept zero as a valid value", zeroPort,
                appender.getSmtpPort());

        // Edge case: negative port – the setter does not validate, so the value should be stored as‑is.
        int negativePort = -1;
        appender.setSmtpPort(negativePort);
        assertEquals("SMTP port should store negative values unchanged", negativePort,
                appender.getSmtpPort());
    }
}
