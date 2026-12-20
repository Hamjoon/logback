package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – create a mock Attributes that returns known values for each attribute name
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");
        Mockito.when(attrs.getValue("scope")).thenReturn("context");
        Mockito.when(attrs.getValue("file")).thenReturn("myFile.properties");
        Mockito.when(attrs.getValue("resource")).thenReturn("myResource.xml");

        // Mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act – invoke the protected method (accessible because the test is in the same package)
        PropertyAction action = new PropertyAction();
        Model model = action.buildCurrentModel(ctx, "property", attrs);

        // Assert – the returned model must be a PropertyModel with the expected field values
        assertTrue("Returned model should be a PropertyModel", model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("myProp", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("context", pm.getScopeStr());
        assertEquals("myFile.properties", pm.getFile());
        assertEquals("myResource.xml", pm.getResource());
    }
}
