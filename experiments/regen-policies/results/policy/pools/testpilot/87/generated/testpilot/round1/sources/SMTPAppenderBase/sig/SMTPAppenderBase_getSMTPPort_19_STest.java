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
import ch.qos.logback.classic.net.SMTPAppender;   // concrete implementation for testing
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSMTPPort()}.
 */
public class SMTPAppenderBase_getSMTPPort_19_STest {

    @Test
    public void testGetSMTPPort() {
        // Use the concrete SMTPAppender (which extends SMTPAppenderBase) to exercise the method.
        SMTPAppender appender = new SMTPAppender();

        // By default Logback uses port 25 for SMTP.
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port via the public setter and verify the getter reflects the change.
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", newPort, appender.getSMTPPort());

        // Edge case: setting a non‑positive value should still be returned as‑is
        // (the class does not enforce validation in the getter).
        appender.setSMTPPort(0);
        assertEquals("SMTP port getter should return the exact value set, even if zero", 0, appender.getSMTPPort());
    }
}
