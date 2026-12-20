package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class DefinePropertyAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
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
        assertEquals("Property value should be set from attribute", "myValue", defineModel.getValue());
        assertEquals("Property scope should be set from attribute", "context", defineModel.getScope());

        // Verify that the attribute look‑ups were performed exactly once for each key
        Mockito.verify(attributes, Mockito.times(1)).getValue("name");
        Mockito.verify(attributes, Mockito.times(1)).getValue("value");
        Mockito.verify(attributes, Mockito.times(1)).getValue("scope");
    }
}
