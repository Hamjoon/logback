package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyModelHandler_checkValueNameAttributesSanity_7_STest {

    @Test
    public void testCheckValueNameAttributesSanity() {
        // -----------------------------------------------------------------
        // Prepare a handler with a mocked Context (the method does not use it,
        // but the handler expects a non‑null context to be set).
        // -----------------------------------------------------------------
        PropertyModelHandler handler = new PropertyModelHandler();
        Context mockContext = Mockito.mock(Context.class);
        handler.setContext(mockContext);

        // -----------------------------------------------------------------
        // 1. Valid case – both name and value are present.
        // -----------------------------------------------------------------
        PropertyModel valid = new PropertyModel();
        valid.setName("validName");
        valid.setValue("validValue");
        assertTrue("Handler should accept a property with both name and value",
                handler.checkValueNameAttributesSanity(valid));

        // -----------------------------------------------------------------
        // 2. Invalid case – name is present but value is missing.
        // -----------------------------------------------------------------
        PropertyModel missingValue = new PropertyModel();
        missingValue.setName("onlyName");
        // value left null
        assertFalse("Handler should reject a property that has a name but no value",
                handler.checkValueNameAttributesSanity(missingValue));

        // -----------------------------------------------------------------
        // 3. Invalid case – value is present but name is missing.
        // -----------------------------------------------------------------
        PropertyModel missingName = new PropertyModel();
        // name left null
        missingName.setValue("onlyValue");
        assertFalse("Handler should reject a property that has a value but no name",
                handler.checkValueNameAttributesSanity(missingName));

        // -----------------------------------------------------------------
        // 4. Invalid case – both name and value are missing.
        // -----------------------------------------------------------------
        PropertyModel empty = new PropertyModel();
        // both name and value are null
        assertFalse("Handler should reject a property with neither name nor value",
                handler.checkValueNameAttributesSanity(empty));
    }
}
