package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code setReconnectionDelay} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 12345;
        }

        /**
         * The {@code AbstractSocketAppender} in the version of Logback used for the
         * kata declares an additional abstract method {@code getPST()}.  The exact
         * semantics of this method are irrelevant for the reconnection‑delay test,
         * therefore we provide a trivial implementation that returns {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }
    }

    @Test
    public void testSetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default reconnection delay is 30 seconds as documented.
        Duration defaultDelay = Duration.valueOf("30 seconds");
        assertEquals("Default reconnection delay should be 30 seconds",
                defaultDelay, appender.getReconnectionDelay());

        // Change the delay to a non‑zero value and verify the setter updates the field.
        Duration fiveSeconds = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertEquals("Reconnection delay should be updated to 5 seconds",
                fiveSeconds, appender.getReconnectionDelay());

        // Setting the delay to zero should be accepted (it disables reconnection).
        Duration zeroDelay = Duration.valueOf("0 seconds");
        appender.setReconnectionDelay(zeroDelay);
        assertEquals("Reconnection delay should be updated to zero",
                zeroDelay, appender.getReconnectionDelay());
    }
}
