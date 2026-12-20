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
 * Test for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testGetRemoteHost() {
        // Create a partial mock of the abstract class that invokes real methods.
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class,
                                                             Mockito.CALLS_REAL_METHODS);

        String expectedHost = "my.test.host";

        // Use the public setter to assign the remote host.
        appender.setRemoteHost(expectedHost);

        // Verify that the getter returns the same value that was set.
        assertEquals(expectedHost, appender.getRemoteHost());
    }
}
