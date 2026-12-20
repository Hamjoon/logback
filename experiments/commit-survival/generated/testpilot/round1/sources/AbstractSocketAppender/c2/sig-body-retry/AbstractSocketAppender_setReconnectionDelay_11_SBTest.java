package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBTest {

    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 0;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public void append(Object eventObject) {
                // no‑op
            }

            // The abstract method in AbstractSocketAppender is named getPST()
            // (pre‑serialization transformer). Implement it to satisfy the compiler.
            @Override
            public PreSerializationTransformer<Object> getPST() {
                return null;
            }
        };

        // 1️⃣ Verify that a non‑null Duration is stored correctly.
        Duration delay = new Duration(2_000L); // 2 seconds
        appender.setReconnectionDelay(delay);

        // Prefer the public getter if it exists; otherwise fall back to reflection.
        Duration stored;
        try {
            stored = (Duration) appender.getClass()
                                         .getMethod("getReconnectionDelay")
                                         .invoke(appender);
        } catch (NoSuchMethodException e) {
            Field f = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
            f.setAccessible(true);
            stored = (Duration) f.get(appender);
        }
        assertSame("The reconnectionDelay field should contain the exact Duration instance set",
                   delay, stored);

        // 2️⃣ Verify that setting the delay to null clears the field.
        appender.setReconnectionDelay(null);
        try {
            stored = (Duration) appender.getClass()
                                         .getMethod("getReconnectionDelay")
                                         .invoke(appender);
        } catch (NoSuchMethodException e) {
            Field f = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
            f.setAccessible(true);
            stored = (Duration) f.get(appender);
        }
        assertNull("The reconnectionDelay field should be null after setting null", stored);
    }
}
