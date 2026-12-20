package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setScopeStr(String)}.
 */
public class TimestampModel_setScopeStr_10_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        TimestampModel model = new TimestampModel();

        // Test with a regular non‑null value
        String scopeValue = "relative";
        model.setScopeStr(scopeValue);

        // Use reflection to verify the private field was set correctly
        Field scopeStrField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        Object fieldValue = scopeStrField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr",
                     scopeValue, fieldValue);

        // Test with null – the field should be set to null without throwing
        model.setScopeStr(null);
        Object nullFieldValue = scopeStrField.get(model);
        assertNull("The scopeStr field should be null after setting null", nullFieldValue);
    }
}
