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
 * Tests for {@link SMTPAppenderBase#getLocalhost()}.
 */
public class SMTPAppenderBase_getLocalhost_21_STest {

    @Test
    public void testGetLocalhost() {
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When no explicit localhost is set, the method should fall back to OptionHelper.getLocalHostName().
        String fallback = OptionHelper.getLocalHostName();
        assertNotNull("OptionHelper.getLocalHostName() must not return null", fallback);
        assertEquals("Default localhost should be the system host name", fallback, appender.getLocalhost());

        // 2. After setting a custom localhost, the getter must return the supplied value.
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("Getter should return the value set via setLocalhost()", customHost, appender.getLocalhost());
    }
}
