package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getToAsListOfString()}.
 */
public class SMTPAppenderBase_getToAsListOfString_30_STest {

    @Test
    public void testGetToAsListOfString() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including getToAsListOfString) are executed while abstract ones are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Normal comma‑separated list with surrounding whitespace.
        appender.setTo("alice@example.com,  bob@example.com ,carol@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals("Expected three parsed addresses", 3, result.size());
        assertEquals("alice@example.com", result.get(0));
        assertEquals("bob@example.com", result.get(1));
        assertEquals("carol@example.com", result.get(2));

        // 2. Empty string should yield an empty list.
        appender.setTo("");
        result = appender.getToAsListOfString();
        assertTrue("Empty 'to' should produce an empty list", result.isEmpty());

        // 3. Null value should also yield an empty list.
        appender.setTo(null);
        result = appender.getToAsListOfString();
        assertTrue("Null 'to' should produce an empty list", result.isEmpty());

        // 4. List containing empty entries (e.g., consecutive commas) should ignore them.
        appender.setTo("dave@example.com,,  ,eve@example.com");
        result = appender.getToAsListOfString();
        assertEquals("Expected two valid addresses", 2, result.size());
        assertEquals("dave@example.com", result.get(0));
        assertEquals("eve@example.com", result.get(1));
    }
}
