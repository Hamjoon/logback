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
 * Tests for {@link SMTPAppenderBase#getCharsetEncoding()}.
 */
public class SMTPAppenderBase_getCharsetEncoding_40_SDTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the charset encoding should be null.
        assertNull("Default charset encoding should be null", appender.getCharsetEncoding());

        // Set a concrete charset and verify the getter returns it.
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("Getter should return the charset that was set", charset, appender.getCharsetEncoding());

        // Setting the charset back to null should be reflected by the getter.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after resetting the charset", appender.getCharsetEncoding());
    }
}
