package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_checkValueNameAttributesSanity_7_SBTest {

    private PropertyModel createPropertyModel(String name, String value, String file, String resource) {
        PropertyModel pm = new PropertyModel();
        pm.setName(name);
        pm.setValue(value);
        pm.setFile(file);
        pm.setResource(resource);
        return pm;
    }

    @Test
    public void testCheckValueNameAttributesSanity() {
        // PropertyModelHandler requires a Context in its constructor.
        PropertyModelHandler handler = new PropertyModelHandler(new ContextBase());

        // Valid case: name and value present, file and resource empty
        PropertyModel valid = createPropertyModel("myName", "myValue", null, null);
        assertTrue("Expected true when name/value are set and file/resource are empty",
                handler.checkValueNameAttributesSanity(valid));

        // Invalid: name missing
        PropertyModel missingName = createPropertyModel(null, "myValue", null, null);
        assertFalse("Expected false when name is null",
                handler.checkValueNameAttributesSanity(missingName));

        // Invalid: value missing
        PropertyModel missingValue = createPropertyModel("myName", "", null, null);
        assertFalse("Expected false when value is empty",
                handler.checkValueNameAttributesSanity(missingValue));

        // Invalid: file present
        PropertyModel withFile = createPropertyModel("myName", "myValue", "someFile.xml", null);
        assertFalse("Expected false when file attribute is set",
                handler.checkValueNameAttributesSanity(withFile));

        // Invalid: resource present
        PropertyModel withResource = createPropertyModel("myName", "myValue", null, "someResource.xml");
        assertFalse("Expected false when resource attribute is set",
                handler.checkValueNameAttributesSanity(withResource));

        // Invalid: both file and resource present
        PropertyModel bothSet = createPropertyModel("myName", "myValue", "file.xml", "resource.xml");
        assertFalse("Expected false when both file and resource are set",
                handler.checkValueNameAttributesSanity(bothSet));

        // Edge case: name and value are whitespace (treated as non‑empty by OptionHelper)
        PropertyModel whitespace = createPropertyModel("   ", "   ", null, null);
        assertTrue("Whitespace strings are considered non‑empty by OptionHelper, so should be true",
                handler.checkValueNameAttributesSanity(whitespace));

        // Edge case: name/value are empty strings (OptionHelper treats empty as null/empty)
        PropertyModel emptyStrings = createPropertyModel("", "", null, null);
        assertFalse("Empty strings should be treated as missing, thus false",
                handler.checkValueNameAttributesSanity(emptyStrings));
    }
}
