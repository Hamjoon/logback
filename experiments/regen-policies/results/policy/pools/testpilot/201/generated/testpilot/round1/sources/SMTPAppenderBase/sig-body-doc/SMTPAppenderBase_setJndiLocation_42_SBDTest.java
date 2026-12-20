package ch.qos.logback.core.net;

// Use this package and copy the imports your test needs.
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
import ch.qos.logback.classic.net.SMTPAppender;   // concrete implementation to test against
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SMTPAppenderBase_setJndiLocation_42_SBDTest {

    @Test
    public void testSetJndiLocation() {
        // Create a concrete SMTPAppender (a subclass of SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Verify that the default JNDI location is non‑null (the class supplies a default)
        String defaultLocation = appender.getJndiLocation();
        assertNotNull("Default JNDI location should be non‑null", defaultLocation);

        // Set a custom JNDI location
        String customLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(customLocation);

        // The getter should now return the value we set
        assertEquals("JNDI location should be updated to the custom value",
                     customLocation, appender.getJndiLocation());
    }
}
