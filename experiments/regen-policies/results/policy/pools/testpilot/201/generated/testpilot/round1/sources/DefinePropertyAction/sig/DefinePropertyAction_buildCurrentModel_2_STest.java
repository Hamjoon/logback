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
        assertEquals("Property name should be set", "myProp", defineModel.getName());
        assertEquals("Property value should be set", "myVal", defineModel.getValue());
        // The scope enum is defined inside DefineModel; verify it matches the supplied attribute
        assertEquals("Scope should be parsed correctly",
                DefineModel.Scope.CONTEXT, defineModel.getScope());
    }
}
