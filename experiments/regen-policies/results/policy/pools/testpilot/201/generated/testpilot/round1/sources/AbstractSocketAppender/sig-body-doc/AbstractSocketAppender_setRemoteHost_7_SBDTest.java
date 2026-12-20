package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBDTest {

    @Test
    public void testSetRemoteHost() {
        // Create a partial mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value is null before setting.
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a new remote host.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // The getter should now return the value we set.
        assertEquals("Remote host should be updated by setRemoteHost",
                expectedHost, appender.getRemoteHost());
    }
}
