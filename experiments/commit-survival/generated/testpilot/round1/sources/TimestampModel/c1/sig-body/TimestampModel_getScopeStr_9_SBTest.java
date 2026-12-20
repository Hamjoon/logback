package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getScopeStr_9_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the default value should be null
        TimestampModel model = new TimestampModel();
        assertNull("Initially scopeStr should be null", model.getScopeStr());

        // Use reflection to inject a value into the private field 'scopeStr'
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        String expected = "myTestScope";
        scopeField.set(model, expected);

        // Verify that the getter returns the injected value
        assertEquals("Getter should return the value set via reflection", expected, model.getScopeStr());

        // Change the value again to ensure the getter reflects updates
        String another = "";
        scopeField.set(model, another);
        assertEquals("Getter should return the updated (empty) value", another, model.getScopeStr());
    }
}
