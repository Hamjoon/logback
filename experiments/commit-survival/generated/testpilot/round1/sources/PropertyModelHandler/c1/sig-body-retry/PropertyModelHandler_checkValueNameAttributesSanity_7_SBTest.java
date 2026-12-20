package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_checkValueNameAttributesSanity_7_SBTest {

    @Test
    public void testCheckValueNameAttributesSanity() {
        // PropertyModelHandler requires a Context; use ContextBase (a simple concrete implementation)
        PropertyModelHandler handler = new PropertyModelHandler(new ContextBase());

        // ---- Positive case: name & value present, file & resource empty ----
        PropertyModel pmPositive = new PropertyModel();
        pmPositive.setName("myName");
        pmPositive.setValue("myValue");
        pmPositive.setFile(null);
        pmPositive.setResource(null);
        assertTrue("Expected true when name/value are set and file/resource are empty",
                handler.checkValueNameAttributesSanity(pmPositive));

        // ---- Negative case 1: name is null ----
        PropertyModel pmNoName = new PropertyModel();
        pmNoName.setName(null);
        pmNoName.setValue("myValue");
        pmNoName.setFile(null);
        pmNoName.setResource(null);
        assertFalse("Expected false when name is null",
                handler.checkValueNameAttributesSanity(pmNoName));

        // ---- Negative case 2: name is empty ----
        PropertyModel pmEmptyName = new PropertyModel();
        pmEmptyName.setName("");
        pmEmptyName.setValue("myValue");
        pmEmptyName.setFile(null);
        pmEmptyName.setResource(null);
        assertFalse("Expected false when name is empty",
                handler.checkValueNameAttributesSanity(pmEmptyName));

        // ---- Negative case 3: value is null ----
        PropertyModel pmNoValue = new PropertyModel();
        pmNoValue.setName("myName");
        pmNoValue.setValue(null);
        pmNoValue.setFile(null);
        pmNoValue.setResource(null);
        assertFalse("Expected false when value is null",
                handler.checkValueNameAttributesSanity(pmNoValue));

        // ---- Negative case 4: value is empty ----
        PropertyModel pmEmptyValue = new PropertyModel();
        pmEmptyValue.setName("myName");
        pmEmptyValue.setValue("");
        pmEmptyValue.setFile(null);
        pmEmptyValue.setResource(null);
        assertFalse("Expected false when value is empty",
                handler.checkValueNameAttributesSanity(pmEmptyValue));

        // ---- Negative case 5: file is non‑empty ----
        PropertyModel pmFileSet = new PropertyModel();
        pmFileSet.setName("myName");
        pmFileSet.setValue("myValue");
        pmFileSet.setFile("someFile.properties");
        pmFileSet.setResource(null);
        assertFalse("Expected false when file attribute is set",
                handler.checkValueNameAttributesSanity(pmFileSet));

        // ---- Negative case 6: resource is non‑empty ----
        PropertyModel pmResourceSet = new PropertyModel();
        pmResourceSet.setName("myName");
        pmResourceSet.setValue("myValue");
        pmResourceSet.setFile(null);
        pmResourceSet.setResource("someResource.xml");
        assertFalse("Expected false when resource attribute is set",
                handler.checkValueNameAttributesSanity(pmResourceSet));

        // ---- Negative case 7: both file and resource are non‑empty ----
        PropertyModel pmBothSet = new PropertyModel();
        pmBothSet.setName("myName");
        pmBothSet.setValue("myValue");
        pmBothSet.setFile("file.properties");
        pmBothSet.setResource("resource.xml");
        assertFalse("Expected false when both file and resource are set",
                handler.checkValueNameAttributesSanity(pmBothSet));
    }
}
