package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefinePropertyAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the Attributes to return expected values
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("name")).thenReturn("myProp");
        Mockito.when(attributes.getValue("value")).thenReturn("myVal");
        Mockito.when(attributes.getValue("scope")).thenReturn("context"); // case‑insensitive handling in the code

        // Mock the interpretation context (its behaviour is not used in the method under test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act – invoke the protected method (accessible because the test is in the same package)
        DefinePropertyAction action = new DefinePropertyAction();
        Model model = action.buildCurrentModel(ctx, "define", attributes);

        // Assert – the returned model must be a DefineModel with the correct fields
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // name has a public getter in all known versions
        assertEquals("Property name should be set", "myProp", defineModel.getName());

        // value and scope may be exposed as fields (no getters in this version)
        // Use reflection to read them safely
        Field valueField = DefineModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String value = (String) valueField.get(defineModel);
        assertEquals("Property value should be set", "myVal", value);

        Field scopeField = DefineModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scopeObj = scopeField.get(defineModel);

        // The scope can be either a String or an enum depending on the library version.
        // Handle both possibilities.
        if (scopeObj instanceof String) {
            assertEquals("Scope should be parsed correctly (String)",
                    "context", ((String) scopeObj).toLowerCase());
        } else {
            // Assume it is the enum DefineModel.Scope
            // Compare against the enum constant named CONTEXT (case‑insensitive)
            Class<?> enumClass = scopeObj.getClass();
            Object expectedEnum = Enum.valueOf((Class<Enum>) enumClass, "CONTEXT");
            assertEquals("Scope should be parsed correctly (Enum)", expectedEnum, scopeObj);
        }
    }
}
