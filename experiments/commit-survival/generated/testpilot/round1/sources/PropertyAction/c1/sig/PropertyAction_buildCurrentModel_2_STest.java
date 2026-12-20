package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class PropertyAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        PropertyAction action = new PropertyAction();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        Model model = action.buildCurrentModel(ctx, "property", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a PropertyModel", model instanceof PropertyModel);

        PropertyModel propertyModel = (PropertyModel) model;
        assertEquals("Property name should be taken from the 'name' attribute", "myProp", propertyModel.getName());
        assertEquals("Property value should be taken from the 'value' attribute", "myValue", propertyModel.getValue());
    }
}
