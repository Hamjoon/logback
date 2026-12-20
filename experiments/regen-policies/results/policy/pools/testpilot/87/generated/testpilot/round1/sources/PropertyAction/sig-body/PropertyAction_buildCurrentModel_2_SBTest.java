package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        PropertyAction action = new PropertyAction();

        // mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // mock the SAX Attributes and define the values we expect to be read
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("myProp");
        Mockito.when(attrs.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("myValue");
        Mockito.when(attrs.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn("myFile.properties");
        Mockito.when(attrs.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn("myResource.xml");
        Mockito.when(attrs.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn("context");

        // Act
        Model model = action.buildCurrentModel(ctx, "ignoredElementName", attrs);

        // Assert
        assertThat("Returned model should be a PropertyModel", model, instanceOf(PropertyModel.class));
        PropertyModel propModel = (PropertyModel) model;

        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("myFile.properties", propModel.getFile());
        assertEquals("myResource.xml", propModel.getResource());
        assertEquals("context", propModel.getScopeStr());
    }
}
