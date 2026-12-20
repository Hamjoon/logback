package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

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
        // Use the concrete SMTPAppender (which extends SMTPAppenderBase) to avoid
        // having to implement the abstract methods of SMTPAppenderBase.
        SMTPAppender appender = new SMTPAppender();

        // 1. When no "to" address is supplied, getToList() must return an
        //    empty (non‑null) list.
        List<String> emptyList = appender.getToList();
        assertNotNull("The list must never be null", emptyList);
        assertTrue("The list should be empty when no 'to' is set", emptyList.isEmpty());

        // 2. Set a comma‑separated list of e‑mail addresses (including
        //    surrounding whitespace) and verify that the returned list
        //    contains the trimmed values in the original order.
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
