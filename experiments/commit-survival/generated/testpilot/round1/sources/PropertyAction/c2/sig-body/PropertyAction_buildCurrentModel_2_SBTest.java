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
        // Arrange – create mocks for the context and the SAX attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Stub attribute values that PropertyAction expects
        Mockito.when(attrs.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("myName");
        Mockito.when(attrs.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("myValue");
        Mockito.when(attrs.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn("context");
        Mockito.when(attrs.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn("myFile.properties");
        Mockito.when(attrs.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn("myResource.xml");

        // Act – invoke the protected method (accessible because the test is in the same package)
        PropertyAction action = new PropertyAction();
        Model model = action.buildCurrentModel(ctx, "ignoredElementName", attrs);

        // Assert – the returned model must be a PropertyModel with the expected state
        assertTrue("Returned model should be a PropertyModel", model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("context", pm.getScopeStr());
        assertEquals("myFile.properties", pm.getFile());
        assertEquals("myResource.xml", pm.getResource());

        // Additional sanity check: when an attribute is missing the corresponding field is null
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        // No stubbing – all getValue calls will return null
        Model modelMissing = action.buildCurrentModel(ctx, "ignored", attrsMissing);
        assertTrue(modelMissing instanceof PropertyModel);
        PropertyModel pmMissing = (PropertyModel) modelMissing;
        assertNull(pmMissing.getName());
        assertNull(pmMissing.getValue());
        assertNull(pmMissing.getScopeStr());
        assertNull(pmMissing.getFile());
        assertNull(pmMissing.getResource());
    }
}
