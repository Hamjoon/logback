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
 * Tests for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_SDTest {

    @Test
    public void testGetRemoteHost() {
        // Create a partial mock that calls real methods for the class under test.
        AbstractSocketAppender appender = Mockito.mock(AbstractSocketAppender.class,
                                                       Mockito.CALLS_REAL_METHODS);

        // By default the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify that the getter returns the same value.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setter",
                     expectedHost, appender.getRemoteHost());
    }
}
