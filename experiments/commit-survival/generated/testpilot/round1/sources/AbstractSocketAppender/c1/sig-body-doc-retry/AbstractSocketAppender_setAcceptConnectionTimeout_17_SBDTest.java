package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Use the concrete SocketAppender implementation instead of an anonymous subclass.
        // This avoids having to implement the abstract methods of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // The concrete class does not start any background threads in the default ctor,
        // so we can safely invoke the setter without side‑effects.
        int expectedTimeout = 7_500; // arbitrary positive value
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the (protected) field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                     expectedTimeout, actualTimeout);
    }
}
