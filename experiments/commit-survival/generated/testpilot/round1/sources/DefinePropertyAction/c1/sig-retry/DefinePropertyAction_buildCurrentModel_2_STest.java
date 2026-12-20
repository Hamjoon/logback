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
        // Arrange – mock the SAX Attributes with expected values
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("name")).thenReturn("myProp");
        Mockito.when(attributes.getValue("value")).thenReturn("myValue");
        Mockito.when(attributes.getValue("scope")).thenReturn("context");

        // Mock the interpretation context (not used by the method under test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act – invoke the protected method (accessible because the test is in the same package)
        DefinePropertyAction action = new DefinePropertyAction();
        Model model = action.buildCurrentModel(ctx, "define", attributes);

        // Assert – the returned model must be a DefineModel with the correct fields
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Property name should be set from attribute", "myProp", defineModel.getName());

        // Use reflection to read the private fields 'value' and 'scope' – this works
        // regardless of the exact getter names present in the version of Logback under test.
        Field valueField = DefineModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object value = valueField.get(defineModel);
        assertEquals("Property value should be set from attribute", "myValue", value);

        Field scopeField = DefineModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        Object scope = scopeField.get(defineModel);
        assertEquals("Property scope should be set from attribute", "context", scope);

        // Verify that the attribute look‑ups were performed exactly once for each key
        Mockito.verify(attributes, Mockito.times(1)).getValue("name");
        Mockito.verify(attributes, Mockito.times(1)).getValue("value");
        Mockito.verify(attributes, Mockito.times(1)).getValue("scope");
    }
}
