package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setScopeStr_6_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        PropertyModel pm = new PropertyModel();

        // first set a non‑null value and verify the private field
        String firstScope = "context";
        pm.setScopeStr(firstScope);

        Field scopeField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object fieldValue = scopeField.get(pm);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr",
                     firstScope, fieldValue);

        // now set null and verify the field is cleared
        pm.setScopeStr(null);
        Object nullFieldValue = scopeField.get(pm);
        assertNull("The scopeStr field should be null after setting null", nullFieldValue);
    }
}
