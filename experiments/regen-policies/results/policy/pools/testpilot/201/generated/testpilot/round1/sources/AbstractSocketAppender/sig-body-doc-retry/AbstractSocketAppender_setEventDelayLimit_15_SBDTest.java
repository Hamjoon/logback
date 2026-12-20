package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.apache.commons.net.ProtocolSocketFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * exercise the {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * {@link AbstractSocketAppender} requires a concrete implementation of this
         * method. For the purpose of this test we can simply return {@code null}
         * because the socket factory is never used.
         */
        @Override
        protected ProtocolSocketFactory getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the appender to be instantiable.
        }
    }

    @Test
    public void testSetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Set a non‑zero delay and verify the internal field is updated.
        Duration delay = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(delay);
        assertSame(
                "The eventDelayLimit should reference the exact Duration instance supplied",
                delay,
                appender.getEventDelayLimit()
        );

        // Setting the limit to zero should also be accepted.
        Duration zero = Duration.buildByMilliseconds(0);
        appender.setEventDelayLimit(zero);
        assertEquals(
                "The eventDelayLimit should be updated to zero milliseconds",
                zero,
                appender.getEventDelayLimit()
        );
    }
}
