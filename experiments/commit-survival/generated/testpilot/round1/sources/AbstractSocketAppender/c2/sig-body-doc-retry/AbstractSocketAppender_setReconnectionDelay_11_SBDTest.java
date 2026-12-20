package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.net.protocol.Protocol;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code setReconnectionDelay(Duration)}.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /**
         * {@link AbstractSocketAppender} declares this abstract method. For the purpose of
         * this test we can safely return {@code null} because the protocol is never used.
         */
        @Override
        protected Protocol getPST() {
            return null;
        }
    }

    /**
     * Verifies that {@link AbstractSocketAppender#setReconnectionDelay(Duration)} correctly
     * stores the supplied {@link Duration} in the internal {@code reconnectionDelay} field.
     *
     * The test checks three situations:
     * <ul>
     *   <li>The default value (30 seconds) is present before any mutation.</li>
     *   <li>Setting a positive duration updates the field to the exact instance supplied.</li>
     *   <li>Setting a zero duration stores a {@code Duration} representing zero milliseconds.</li>
     * </ul>
     */
    @Test
    public void testSetReconnectionDelay() throws Exception {
        DummySocketAppender appender = new DummySocketAppender();

        // 1. Verify the default reconnection delay (30 seconds = 30000 ms)
        Duration defaultDelay = (Duration) getPrivateField(appender, "reconnectionDelay");
        assertNotNull("Default reconnectionDelay should not be null", defaultDelay);
        assertEquals("Default reconnectionDelay should be 30 seconds",
                30_000L, defaultDelay.getMilliseconds());

        // 2. Set a positive delay (5 seconds) and verify the field is updated
        Duration fiveSeconds = new Duration(5_000L);
        appender.setReconnectionDelay(fiveSeconds);
        Duration afterPositiveSet = (Duration) getPrivateField(appender, "reconnectionDelay");
        assertSame("reconnectionDelay should reference the exact Duration instance set",
                fiveSeconds, afterPositiveSet);

        // 3. Set a zero delay (disables reconnection) and verify the stored value
        Duration zeroDelay = new Duration(0L);
        appender.setReconnectionDelay(zeroDelay);
        Duration afterZeroSet = (Duration) getPrivateField(appender, "reconnectionDelay");
        assertEquals("reconnectionDelay should be zero milliseconds after setting zero",
                0L, afterZeroSet.getMilliseconds());
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getSuperclass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
