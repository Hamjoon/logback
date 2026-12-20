package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests the {@code writeStringValue(String, String)} method of {@link DirectJson}.
 * The method should write a JSON key/value pair in the form:
 *   "key":"value"
 * and it must invoke the lower‑level helper methods in the correct order:
 *   writeString(key) → writeEntrySep() → writeString(value)
 */
public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() {
        // Create a real DirectJson instance and spy on it so we can verify internal calls.
        DirectJson json = Mockito.spy(new DirectJson());

        // Invoke the method under test.
        json.writeStringValue("myKey", "myValue");

        // 1. Verify the resulting JSON fragment.
        // DirectJson builds its output in an internal StringBuilder and its toString()
        // returns the current JSON text.
        assertEquals("\"myKey\":\"myValue\"", json.toString());

        // 2. Verify that the helper methods were called in the correct order.
        InOrder inOrder = Mockito.inOrder(json);
        inOrder.verify(json).writeString("myKey");
        inOrder.verify(json).writeEntrySep();
        inOrder.verify(json).writeString("myValue");
    }
}
