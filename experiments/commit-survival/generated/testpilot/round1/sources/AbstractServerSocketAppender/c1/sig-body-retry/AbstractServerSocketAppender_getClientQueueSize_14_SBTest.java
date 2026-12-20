package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link AbstractServerSocketAppender#getClientQueueSize()} returns the
 * current value of the {@code clientQueueSize} field.
 *
 * The abstract class requires a few methods to be implemented.  The concrete
 * implementation used in the test provides no‑op bodies because they are not
 * relevant for the behaviour under test.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBTest {

    @Test
    public void testGetClientQueueSize() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op
            }

            @Override
            protected void stopServer() {
                // no‑op
            }

            @Override
            public int getServerPort() {
                return 0; // dummy value
            }

            // The abstract method getPST() – the exact return type varies between
            // Logback versions.  Using the most common type (PatternLayoutEncoder)
            // and returning null satisfies the compiler.
            @Override
            protected ch.qos.logback.classic.encoder.PatternLayoutEncoder getPST() {
                return null;
            }
        };

        // By default the client queue size should be 0 (the field's initial value).
        assertEquals("Default clientQueueSize should be 0", 0, appender.getClientQueueSize());

        // Use the public setter to change the value.
        appender.setClientQueueSize(7);
        assertEquals("clientQueueSize should reflect the value set via setter", 7, appender.getClientQueueSize());

        // Directly modify the private field via reflection to ensure the getter reads the field.
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        field.setInt(appender, 15);
        assertEquals("clientQueueSize should reflect direct field modification", 15, appender.getClientQueueSize());
    }
}
