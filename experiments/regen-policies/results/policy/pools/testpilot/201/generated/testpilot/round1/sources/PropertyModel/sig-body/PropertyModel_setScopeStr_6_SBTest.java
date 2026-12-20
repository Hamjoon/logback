package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#setScopeStr(String)}.
 *
 * The test verifies that the private {@code scopeStr} field is correctly
 * updated when the public setter is invoked.  Both a normal string value
 * and {@code null} are exercised in a single test method as required.
 */
public class PropertyModel_setScopeStr_6_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange: create a fresh instance
        PropertyModel model = new PropertyModel();

        // Act & Assert: set a non‑null value and verify the field
        String firstValue = "context";
        model.setScopeStr(firstValue);
        Field scopeStrField = PropertyModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        assertEquals("The scopeStr field should contain the value set via setScopeStr",
                     firstValue, scopeStrField.get(model));

        // Act & Assert: set null and verify the field becomes null
        model.setScopeStr(null);
        assertNull("The scopeStr field should be null after setting null via setScopeStr",
                   scopeStrField.get(model));
    }
}
