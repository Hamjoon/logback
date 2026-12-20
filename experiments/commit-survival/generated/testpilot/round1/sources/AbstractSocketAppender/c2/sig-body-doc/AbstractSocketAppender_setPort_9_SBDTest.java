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

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_SBDTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like setPort)
        // are executed while abstract methods remain unimplemented (they are not needed for this test).
        AbstractSocketAppender<?> appender = Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        int expectedPort = 8080;
        appender.setPort(expectedPort);

        // Use reflection to read the protected 'port' field.
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("The port field should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
