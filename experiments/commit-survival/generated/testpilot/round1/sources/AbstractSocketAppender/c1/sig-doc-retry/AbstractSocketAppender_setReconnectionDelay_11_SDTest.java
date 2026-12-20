package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SDTest {

    /**
     * Verifies that {@link AbstractSocketAppender#setReconnectionDelay(Duration)} correctly
     * updates the internal {@code reconnectionDelay} field and the derived
     * {@code reconnectionEnabled} flag.
     *
     * <p>The test checks three scenarios:
     * <ul>
     *   <li>the default values (30 seconds and enabled)</li>
     *   <li>setting the delay to zero (should disable reconnection)</li>
     *   <li>setting a positive delay (should enable reconnection and store the new value)</li>
     * </ul>
     */
    @Test
    public void testSetReconnectionDelay() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of the abstract class.
        // -----------------------------------------------------------------
        TestSocketAppender appender = new TestSocketAppender();

        // -----------------------------------------------------------------
        // 2. Verify the default state (30 seconds, reconnection enabled).
        // -----------------------------------------------------------------
        Duration defaultDelay = (Duration) getField(appender, "reconnectionDelay");
        assertEquals("Default reconnection delay must be 30 seconds",
                new Duration(30, TimeUnit.SECONDS), defaultDelay);

        boolean defaultEnabled = (Boolean) getField(appender, "reconnectionEnabled");
        assertTrue("Reconnection should be enabled by default", defaultEnabled);

        // -----------------------------------------------------------------
        // 3. Set the delay to zero – reconnection must be disabled.
        // -----------------------------------------------------------------
        appender.setReconnectionDelay(new Duration(0L));
        Duration zeroDelay = (Duration) getField(appender, "reconnectionDelay");
        assertEquals("Reconnection delay must be set to zero", new Duration(0L), zeroDelay);

        boolean zeroEnabled = (Boolean) getField(appender, "reconnectionEnabled");
        assertFalse("Reconnection must be disabled when delay is zero", zeroEnabled);

        // -----------------------------------------------------------------
        // 4. Set a positive delay – reconnection must be enabled and value stored.
        // -----------------------------------------------------------------
        Duration fiveSec = new Duration(5, TimeUnit.SECONDS);
        appender.setReconnectionDelay(fiveSec);
        Duration storedDelay = (Duration) getField(appender, "reconnectionDelay");
        assertEquals("Reconnection delay must be updated to 5 seconds", fiveSec, storedDelay);

        boolean fiveSecEnabled = (Boolean) getField(appender, "reconnectionEnabled");
        assertTrue("Reconnection must be enabled for a positive delay", fiveSecEnabled);
    }

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * that supplies a dummy {@link OutputStream}. No real networking is performed.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected OutputStream getOutputStream() {
            // A harmless in‑memory stream – the appender never writes to it in this test.
            return new ByteArrayOutputStream();
        }

        // The current version of {@code AbstractSocketAppender} also declares an abstract
        // {@code getPST()} method. For the purpose of this test we can safely return {@code null}.
        @Override
        protected PST getPST() {
            return null;
        }

        // The abstract base class does not require any additional abstract methods
        // for the purpose of this test, but we provide empty lifecycle hooks for completeness.
        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }
    }

    /**
     * Utility to read a (possibly protected) field via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
