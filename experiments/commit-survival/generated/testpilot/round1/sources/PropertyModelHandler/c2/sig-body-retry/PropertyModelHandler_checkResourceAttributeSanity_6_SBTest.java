package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyModelHandler_checkResourceAttributeSanity_6_SBTest {

    @Test
    public void testCheckResourceAttributeSanity() {
        // Provide a minimal Context implementation required by the handler constructor
        Context context = new ContextBase();
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // 1. Valid case: only resource is set, others are null/empty -> should return true
        PropertyModel pm = new PropertyModel();
        pm.setResource("someResource");
        pm.setName(null);
        pm.setValue(null);
        pm.setFile(null);
        assertTrue("Expected true when only resource is non‑empty", handler.checkResourceAttributeSanity(pm));

        // 2. Resource is empty string -> should return false
        pm = new PropertyModel();
        pm.setResource("");
        assertFalse("Expected false when resource is empty", handler.checkResourceAttributeSanity(pm));

        // 3. Resource is null -> should return false
        pm = new PropertyModel();
        pm.setResource(null);
        assertFalse("Expected false when resource is null", handler.checkResourceAttributeSanity(pm));

        // 4. Resource non‑empty but name is also non‑empty -> should return false
        pm = new PropertyModel();
        pm.setResource("res");
        pm.setName("myName");
        assertFalse("Expected false when name is non‑empty alongside resource", handler.checkResourceAttributeSanity(pm));

        // 5. Resource non‑empty but value is also non‑empty -> should return false
        pm = new PropertyModel();
        pm.setResource("res");
        pm.setValue("myValue");
        assertFalse("Expected false when value is non‑empty alongside resource", handler.checkResourceAttributeSanity(pm));

        // 6. Resource non‑empty but file is also non‑empty -> should return false
        pm = new PropertyModel();
        pm.setResource("res");
        pm.setFile("myFile");
        assertFalse("Expected false when file is non‑empty alongside resource", handler.checkResourceAttributeSanity(pm));
    }
}
