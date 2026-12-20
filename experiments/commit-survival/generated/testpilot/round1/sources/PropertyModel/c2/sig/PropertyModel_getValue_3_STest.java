package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Create a fresh PropertyModel instance
        PropertyModel pm = new PropertyModel();

        // By default the value should be null
        assertNull("Initial value should be null", pm.getValue());

        // Set a regular non‑empty string and verify it is returned unchanged
        String regular = "someValue";
        pm.setValue(regular);
        assertEquals("Value should match the string that was set", regular, pm.getValue());

        // Set an empty string and verify it is returned as‑is
        pm.setValue("");
        assertEquals("Empty string should be returned unchanged", "", pm.getValue());

        // Set a string containing whitespace and verify it is returned unchanged
        String whitespace = "   leading and trailing   ";
        pm.setValue(whitespace);
        assertEquals("Whitespace‑containing string should be returned unchanged", whitespace, pm.getValue());

        // Finally, reset to null and verify the getter reflects that
        pm.setValue(null);
        assertNull("Value should be null after setting null", pm.getValue());
    }
}
