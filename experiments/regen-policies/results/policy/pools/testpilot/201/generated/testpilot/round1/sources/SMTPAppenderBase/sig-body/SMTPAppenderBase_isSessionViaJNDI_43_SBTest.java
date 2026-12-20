package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SMTPAppenderBase;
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

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#isSessionViaJNDI()}.
 */
public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    @Test
    public void testIsSessionViaJNDI() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance for the getter test
            }
        };

        // By default the flag should be false
        assertFalse("sessionViaJNDI should be false by default", appender.isSessionViaJNDI());

        // Use reflection to flip the private field to true
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);
        sessionViaJNDIField.set(appender, true);

        // Now the getter must reflect the updated value
        assertTrue("sessionViaJNDI should be true after reflective update", appender.isSessionViaJNDI());
    }
}
