package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefinePropertyAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the Attributes to return a name/value pair
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");

        // The interpretation context is not used by the method under test,
        // but we provide a mock to satisfy the signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Expose the protected method via an anonymous subclass
        DefinePropertyAction action = new DefinePropertyAction() {
            Model exposeBuild(SaxEventInterpretationContext ic, String elementName, Attributes a) {
                return super.buildCurrentModel(ic, elementName, a);
            }
        };

        // Act – invoke the protected method
        Model model = ((DefinePropertyAction) action).exposeBuild(ctx, "define", attrs);

        // Assert – the returned model must be a DefineModel with the expected properties
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals("Property name should match the attribute value", "myProp", defineModel.getName());
        assertEquals("Property value should match the attribute value", "myValue", defineModel.getValue());
    }
}
