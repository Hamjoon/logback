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
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_STest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected String makeSubjectStr(ILoggingEvent event) {
                return null;
            }

            @Override
            protected String makeBody(ILoggingEvent event) {
                return null;
            }
        };

        // Access the private field that stores the JNDI location
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // Initially the field should be null
        assertNull("Initial jndiLocation should be null", jndiField.get(appender));

        // Set a non‑null JNDI location and verify the field is updated
        String testLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(testLocation);
        assertEquals("jndiLocation should be set to the provided value",
                testLocation, jndiField.get(appender));

        // Set the location to null again and verify it is cleared
        appender.setJndiLocation(null);
        assertNull("jndiLocation should be null after setting null", jndiField.get(appender));
    }
}
