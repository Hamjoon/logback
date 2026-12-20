// Use this package and copy the imports your test needs.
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

// ch.qos.logback.core.net.AbstractSocketAppender
// public int getPort()
public class AbstractSocketAppender_getPort_10_STest {

    @Test
    public void testGetPort() {
        // Create a mock of the abstract class that delegates to real methods.
        AbstractSocketAppender<Object> appender = Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        int actualPort = appender.getPort();
        assertEquals("getPort() should return the value set via setPort()", expectedPort, actualPort);
    }
}
