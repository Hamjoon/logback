package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_setScopeStr_4_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // first, set a normal non‑null value and verify the private field is updated
        String expected = "myScope";
        model.setScopeStr(expected);

        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        Object actual = scopeField.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr()", expected, actual);

        // second, set null and verify the field becomes null
        model.setScopeStr(null);
        Object actualNull = scopeField.get(model);
        assertNull("The scopeStr field should be null after passing null to setScopeStr()", actualNull);
    }
}
