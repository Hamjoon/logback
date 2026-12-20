package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setScopeStr(String)}.
 *
 * The test verifies that the supplied string (including {@code null})
 * is stored correctly in the private {@code scopeStr} field.
 */
public class InsertFromJNDIModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // ---- normal non‑null value -------------------------------------------------
        String normalValue = "java:comp/env";
        model.setScopeStr(normalValue);

        // Use reflection to read the private field (in case a getter is not present)
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object storedValue = scopeField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr",
                     normalValue, storedValue);

        // ---- empty string -----------------------------------------------------------
        String emptyValue = "";
        model.setScopeStr(emptyValue);
        storedValue = scopeField.get(model);
        assertEquals("An empty string should be stored unchanged", emptyValue, storedValue);

        // ---- null value -------------------------------------------------------------
        model.setScopeStr(null);
        storedValue = scopeField.get(model);
        assertNull("A null argument should result in a null field value", storedValue);
    }
}
