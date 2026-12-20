package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create the model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Use reflection to set the private field 'scopeStr' to a non‑null value
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        String expected = "myScope";
        scopeField.set(model, expected);

        // Verify that the getter returns the value we set
        assertEquals("Getter should return the value assigned to scopeStr", expected, model.getScopeStr());

        // Now set the field to null and verify the getter returns null
        scopeField.set(model, null);
        assertNull("Getter should return null when scopeStr is null", model.getScopeStr());
    }
}
