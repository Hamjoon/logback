package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getScopeStr_9_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        TimestampModel model = new TimestampModel();

        // By default the scope string should be null
        assertNull("Default scope should be null", model.getScopeStr());

        // Use reflection to set the private 'scope' field to a known value
        Field scopeField = TimestampModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);

        // Set to "relative" and verify
        scopeField.set(model, "relative");
        assertEquals("relative", model.getScopeStr());

        // Change to "absolute" and verify again
        scopeField.set(model, "absolute");
        assertEquals("absolute", model.getScopeStr());
    }
}
