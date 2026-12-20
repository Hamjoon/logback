package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for {@link AbstractSocketAppender#setPort(int)}.
 *
 * <p>The original test tried to access the {@code port} field directly,
 * but in the current Logback version the field is {@code private} and a
 * public {@code getPort()} accessor is provided.  Moreover,
 * {@link AbstractSocketAppender} declares an additional abstract method
 * {@code getPST()} that must be implemented by any concrete subclass.
 * This test supplies a minimal concrete implementation that satisfies
 * the abstract contract and uses the public getter to verify the setter
 * behaviour.</p>
 */
public class AbstractSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for the test.  All abstract methods are implemented with
     * no‑op bodies because they are irrelevant for the {@code setPort}
     * behaviour under test.
     */
    private static class ConcreteSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        /**
         * The {@code getPST()} method is abstract in {@link AbstractSocketAppender}.
         * The concrete implementation can simply return {@code null} because the
         * test does not depend on its semantics.
         */
        @Override
        protected Object getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() {
        ConcreteSocketAppender appender = new ConcreteSocketAppender();

        // Verify default port (should be 0 as per AbstractSocketAppender's field initialization)
        assertEquals(0, appender.getPort());

        // Set a typical positive port number and verify
        int positivePort = 12345;
        appender.setPort(positivePort);
        assertEquals(positivePort, appender.getPort());

        // Set zero (allowed by the setter) and verify
        appender.setPort(0);
        assertEquals(0, appender.getPort());

        // Set a negative value (the setter does not validate) and verify
        int negativePort = -1;
        appender.setPort(negativePort);
        assertEquals(negativePort, appender.getPort());
    }
}
