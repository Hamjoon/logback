package ch.qos.logback.core.net;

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
 * Tests for {@link SMTPAppenderBase#setSMTPHost(String)}.
 */
public class SMTPAppenderBase_setSMTPHost_13_SDTest {

    @Test
    public void testSetSMTPHost() {
        // Create a mock of the abstract class that calls real methods.
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify default value is null.
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // Set a normal host name and verify the getter returns the same value.
        String host = "mail.example.com";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be set to the provided value", host, appender.getSMTPHost());

        // Set a different host name (including whitespace) and verify it is stored unchanged.
        String hostWithSpaces = "  smtp.test.org  ";
        appender.setSMTPHost(hostWithSpaces);
        assertEquals("SMTP host should retain the exact string passed to the setter",
                hostWithSpaces, appender.getSMTPHost());

        // Setting the host to null should result in a null value.
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", appender.getSMTPHost());
    }
}
