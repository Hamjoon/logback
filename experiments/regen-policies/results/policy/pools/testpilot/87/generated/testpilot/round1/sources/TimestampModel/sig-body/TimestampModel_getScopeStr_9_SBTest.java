package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getScopeStr_9_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance
        TimestampModel model = new TimestampModel();

        // By default the internal field should be null (or whatever the class defines)
        // We assert that the getter reflects that state.
        assertNull("Initial scopeStr should be null", model.getScopeStr());

        // Use reflection to inject a non‑null value into the private field.
        Field scopeField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(model, "myScope");

        // Verify that the getter now returns the injected value.
        assertEquals("Getter should return the value set via reflection",
                "myScope", model.getScopeStr());

        // Change the field to an empty string and verify the getter reflects it.
        scopeField.set(model, "");
        assertEquals("Getter should return empty string when field is empty",
                "", model.getScopeStr());
    }
}
