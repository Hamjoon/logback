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
 * Test class for {@link SMTPAppenderBase#getUsername()}.
 */
public class SMTPAppenderBase_getUsername_36_SBTest {

    @Test
    public void testGetUsername() {
        // Create a real‑method mock of the abstract class so that the concrete
        // getter/setter logic is exercised while abstract methods are ignored.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the username should be null.
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that the getter returns the same value.
        String expectedUsername = "alice@example.com";
        appender.setUsername(expectedUsername);
        assertEquals("Getter should return the username that was set", expectedUsername, appender.getUsername());
    }
}
