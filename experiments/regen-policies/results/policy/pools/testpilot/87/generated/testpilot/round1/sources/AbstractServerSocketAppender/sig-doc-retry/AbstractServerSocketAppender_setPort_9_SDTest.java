package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SDTest {

    /**
     * Simple concrete implementation of {@link AbstractServerSocketAppender}
     * that provides the required abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected String getRemoteHost(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Minimal transformer – not used in this test
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return new byte[0];
                }
            };
        }
    }

    @Test
    public void testSetPort() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        int expectedPort = 54321;

        // Act
        appender.setPort(expectedPort);

        // Assert – use reflection to read the protected 'port' field
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("The port field should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
