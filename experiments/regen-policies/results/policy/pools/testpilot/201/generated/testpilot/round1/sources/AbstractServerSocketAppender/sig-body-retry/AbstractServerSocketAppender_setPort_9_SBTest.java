package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required to instantiate the abstract class.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not used in this test.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Simple no‑op transformer; not used in this test.
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return new byte[0];
                }
            };
        }
    }

    @Test
    public void testSetPort() {
        DummyAppender appender = new DummyAppender();
        int expectedPort = 12345;

        // Invoke the method under test.
        appender.setPort(expectedPort);

        // Verify that the internal 'port' field now holds the expected value.
        try {
            Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
            portField.setAccessible(true);
            int actualPort = (int) portField.get(appender);
            assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing 'port' field: " + e);
        }
    }
}
