package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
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
 * Test for {@link SMTPAppenderBase#getSmtpHost()}.
 */
public class SMTPAppenderBase_getSmtpHost_16_SBTest {

    @Test
    public void testGetSmtpHost() {
        // Create a partial mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Define a test host name.
        String expectedHost = "smtp.example.org";

        // Use the public setter to assign the host.
        appender.setSmtpHost(expectedHost);

        // Verify that the getter returns the same value.
        assertEquals("The SMTP host returned by getSmtpHost() should match the value set via setSmtpHost().",
                expectedHost, appender.getSmtpHost());
    }
}
