package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getScopeStr()}.
 *
 * The test verifies the default (null) value and that the method
 * correctly returns the value of the private {@code scope} field
 * after it has been set via reflection (to avoid depending on the
 * exact name of the public setter, which may vary across versions).
 */
public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh instance – the scope should be null by default.
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Scope should be null when not set", model.getScopeStr());

        // Use reflection to set the private 'scope' field to a known value.
        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        String expectedScope = "java:comp/env";
        scopeField.set(model, expectedScope);

        // Verify that getScopeStr() now returns the value we injected.
        assertEquals("Scope string should match the value set via reflection",
                     expectedScope, model.getScopeStr());
    }
}
