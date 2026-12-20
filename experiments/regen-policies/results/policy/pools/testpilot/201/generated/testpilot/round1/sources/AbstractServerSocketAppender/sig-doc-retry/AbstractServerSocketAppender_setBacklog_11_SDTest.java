package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SDTest {

    @Test
    public void testSetBacklog() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            public PreSerializationTransformer<Object> getPST() {
                // Simple transformer that returns the object's string representation as bytes.
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public byte[] transform(Object event) {
                        return event == null ? new byte[0] : event.toString().getBytes();
                    }
                };
            }
        };

        // Set a specific backlog value.
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // Verify that the private field 'backlog' now holds the expected value.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}
