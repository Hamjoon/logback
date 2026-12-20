package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_STest {

    /**
     * Verifies that {@code getToList()} correctly parses the {@code to}
     * property into a trimmed list of e‑mail addresses and that it returns an
     * empty list when the property has not been set.
     */
    @Test
    public void testGetToList() {
        // -----------------------------------------------------------------
        // 1.  Create a minimal concrete subclass of the abstract
        //     SMTPAppenderBase.  Only the abstract methods are stubbed out;
        //     they are not needed for the getToList() logic.
        // -----------------------------------------------------------------
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected PatternLayoutBase<Object> makeSubjectLayout() {
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeBodyLayout() {
                return null;
            }

            @Override
            protected EventEvaluator<Object> makeEvaluator() {
                return null;
            }

            @Override
            protected CyclicBufferTracker<Object> makeCyclicBufferTracker() {
                return null;
            }

            @Override
            protected CyclicBuffer<Object> makeCyclicBuffer() {
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }
        };

        // -----------------------------------------------------------------
        // 2.  When no "to" address is supplied, getToList() must return an
        //     empty (non‑null) list.
        // -----------------------------------------------------------------
        List<String> emptyList = appender.getToList();
        assertNotNull("The list must never be null", emptyList);
        assertTrue("The list should be empty when no 'to' is set", emptyList.isEmpty());

        // -----------------------------------------------------------------
        // 3.  Set a comma‑separated list of e‑mail addresses (including
        //     surrounding whitespace) and verify that the returned list
        //     contains the trimmed values in the original order.
        // -----------------------------------------------------------------
        String toProperty = "alice@example.com,  bob@example.com ,carol@example.com ";
        appender.setTo(toProperty);

        List<String> toList = appender.getToList();
        assertNotNull(toList);
        assertEquals("Expected three parsed addresses", 3, toList.size());
        assertEquals("alice@example.com", toList.get(0));
        assertEquals("bob@example.com",   toList.get(1));
        assertEquals("carol@example.com", toList.get(2));
    }
}
