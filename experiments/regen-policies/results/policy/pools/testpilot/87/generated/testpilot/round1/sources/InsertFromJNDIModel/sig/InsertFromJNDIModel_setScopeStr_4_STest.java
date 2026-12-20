package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setScopeStr(String)}.
 *
 * The test verifies that the private {@code scopeStr} field is updated
 * correctly for a normal value, a different case value and a {@code null}
 * value. All checks are performed via reflection because the model does
 * not expose a public getter for the field.
 */
public class InsertFromJNDIModel_setScopeStr_4_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Helper to read the private field
        Field scopeStrField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);

        // 1. Normal value
        model.setScopeStr("global");
        assertEquals("global", scopeStrField.get(model));

        // 2. Different case – the setter should store the exact string supplied
        model.setScopeStr("LOCAL");
        assertEquals("LOCAL", scopeStrField.get(model));

        // 3. Null value – the field should become null without throwing
        model.setScopeStr(null);
        assertNull(scopeStrField.get(model));
    }
}
