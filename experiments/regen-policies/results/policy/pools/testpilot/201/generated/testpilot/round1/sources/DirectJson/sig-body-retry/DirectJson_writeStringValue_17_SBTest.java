package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code writeStringValue(String, String)} method of {@link DirectJson}.
 * The method should write a JSON key/value pair in the form:
 *   "key":"value"
 * and it must invoke the lower‑level helper methods in the correct order:
 *   writeString(key) → writeEntrySep() → writeString(value)
 *
 * The original test failed because {@link DirectJson} does not expose its
 * internal buffer via {@code toString()}.  We therefore retrieve the private
 * {@code StringBuilder} field via reflection and verify its content.
 */
public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() throws Exception {
        // Create a real DirectJson instance and spy on it so we can verify internal calls.
        DirectJson json = Mockito.spy(new DirectJson());

        // Invoke the method under test.
        json.writeStringValue("myKey", "myValue");

        // 1. Verify the resulting JSON fragment.
        // DirectJson stores the output in a private StringBuilder called "sb".
        Field sbField = DirectJson.class.getDeclaredField("sb");
        sbField.setAccessible(true);
        StringBuilder sb = (StringBuilder) sbField.get(json);
        assertEquals("\"myKey\":\"myValue\"", sb.toString());

        // 2. Verify that the helper methods were called in the correct order.
        InOrder inOrder = Mockito.inOrder(json);
        inOrder.verify(json).writeString("myKey");
        inOrder.verify(json).writeEntrySep();
        inOrder.verify(json).writeString("myValue");
    }
}
