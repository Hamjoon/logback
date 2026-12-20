package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the {@code setLocalhost} / {@code getLocalhost}
 * functionality of {@link SMTPAppenderBase}.  The test uses a very small
 * concrete subclass that implements all abstract members of the base class.
 */
public class SMTPAppenderBase_setLocalhost_22_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * satisfies the compiler without pulling in the full Logback runtime.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        // --------------------------------------------------------------------
        // Life‑cycle methods – must be public to satisfy the {@link LifeCycle}
        // contract in the base class.
        // --------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        // --------------------------------------------------------------------
        // Abstract methods required by {@link SMTPAppenderBase}
        // --------------------------------------------------------------------
        @Override
        protected void append(ILoggingEvent eventObject) {
            // no‑op – we never actually log anything in this test
        }

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // no‑op – sending is irrelevant for the localhost test
        }

        @Override
        protected String getSubject() {
            return null;
        }

        @Override
        protected String getFrom() {
            return null;
        }

        @Override
        protected String getTo() {
            return null;
        }

        @Override
        protected String getCc() {
            return null;
        }

        @Override
        protected String getBcc() {
            return null;
        }

        @Override
        protected String getSMTPHost() {
            return null;
        }

        @Override
        protected int getSMTPPort() {
            return 0;
        }

        @Override
        protected boolean getSTARTTLS() {
            return false;
        }

        @Override
        protected boolean getSSL() {
            return false;
        }

        @Override
        protected String getUsername() {
            return null;
        }

        @Override
        protected String getPassword() {
            return null;
        }

        @Override
        protected String getCharset() {
            return null;
        }

        @Override
        protected String getLayout() {
            return null;
        }

        /**
         * The original abstract class defines this method; returning {@code null}
         * is sufficient for the purpose of this unit test.
         */
        @Override
        protected Object makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetLocalhost() {
        // Create the concrete appender
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // Initially the localhost property should be null
        assertNull("localhost should be null before being set", appender.getLocalhost());

        // Set a new localhost value and verify it is stored correctly
        String expectedHost = "my.localhost.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("localhost should be updated to the value passed to setLocalhost",
                     expectedHost, appender.getLocalhost());
    }
}

/* -------------------------------------------------------------------------
 * Minimal stub definitions for the Logback classes that are not present in
 * the compilation class‑path of the kata.  They are deliberately tiny – only
 * the members required by the test are provided.
 * -------------------------------------------------------------------------
 */

package ch.qos.logback.classic.spi;

/**
 * Stub for {@code ch.qos.logback.classic.spi.ILoggingEvent}.
 * The real interface carries a lot of logging information, but the test
 * never uses it, so an empty marker interface is sufficient.
 */
public interface ILoggingEvent {
    // no methods needed for the test
}

package ch.qos.logback.core;

/**
 * Very small generic cyclic buffer implementation used only as a type
 * placeholder for the {@code sendBuffer} method.
 */
public class CyclicBuffer<E> {
    // No actual buffering logic is required for the unit test.
    public CyclicBuffer(int size) {
        // no‑op constructor
    }
}
