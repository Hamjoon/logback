package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_setScopeStr_6_SBTest {

    @Test
    public void testSetScopeStr() {
        // Arrange: create a fresh PropertyModel instance
        PropertyModel propertyModel = new PropertyModel();

        // Pre‑condition: the scope string should be null initially
        assertNull("Initial scopeStr should be null", propertyModel.getScopeStr());

        // Act & Assert: set a non‑null value and verify it is stored
        String firstScope = "context";
        propertyModel.setScopeStr(firstScope);
        assertEquals("ScopeStr should be set to the provided value", firstScope, propertyModel.getScopeStr());

        // Act & Assert: set another non‑null value and verify the update
        String secondScope = "system";
        propertyModel.setScopeStr(secondScope);
        assertEquals("ScopeStr should be updated to the new value", secondScope, propertyModel.getScopeStr());

        // Act & Assert: set null and verify the field is cleared
        propertyModel.setScopeStr(null);
        assertNull("ScopeStr should be null after setting null", propertyModel.getScopeStr());
    }
}
