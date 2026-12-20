package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for the {@code getJndiLocation()} / {@code setJndiLocation(String)} methods
 * defined in {@link SMTPAppenderBase}.  The original test used {@code SMTPAppender}
 * from the classic module, which is not available on the class‑path for this
 * kata.  To keep the test self‑contained we create a minimal concrete subclass
 * of {@code SMTPAppenderBase} directly in the test.
 */
public class SMTPAppenderBase_getJndiLocation_41_SBTest {

    /**
     * A tiny concrete implementation of {@link SMTPAppenderBase} that satisfies
     * the abstract {@code append(Object)} method.  No real logging behaviour is
     * required for the purpose of this test.
     */
    private static class DummyAppender extends SMTPAppenderBase {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this dummy appender does not process events.
        }
    }

    @Test
    public void testGetJndiLocation() {
        // Create a concrete SMTPAppenderBase (our dummy subclass)
        SMTPAppenderBase appender = new DummyAppender();

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before it is set",
                appender.getJndiLocation());

        // Set a JNDI location and verify the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("JNDI location getter should return the value set via setter",
                expectedLocation, appender.getJndiLocation());
    }
}
