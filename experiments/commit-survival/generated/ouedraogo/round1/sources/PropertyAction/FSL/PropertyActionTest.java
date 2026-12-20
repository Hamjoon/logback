package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PropertyActionTest {

    /**
     * Verify that {@link PropertyAction#validPreconditions(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}
     * always returns {@code true}, regardless of the element name.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() {
        PropertyAction action = new PropertyAction();

        // normal element name
        assertTrue("validPreconditions should return true for ordinary element names",
                action.validPreconditions(null, "property", new AttributesImpl()));

        // deprecated element name – the method still returns true
        assertTrue("validPreconditions should return true even for the deprecated 'substitutionProperty' element",
                action.validPreconditions(null, "substitutionProperty", new AttributesImpl()));
    }

    /**
     * Verify that {@link PropertyAction#buildCurrentModel(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}
     * creates a {@link PropertyModel} and correctly copies attribute values into the model.
     */
    @Test
    public void testBuildCurrentModelCopiesAllAttributes() {
        PropertyAction action = new PropertyAction();

        // Build an Attributes instance containing every attribute that PropertyAction cares about.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myPropertyName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "/tmp/config.properties");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "classpath:myResource.properties");

        PropertyModel model = (PropertyModel) action.buildCurrentModel(null, "property", attrs);

        // Verify that each attribute was transferred to the model.
        assertEquals("myPropertyName", model.getName());
        assertEquals("myValue", model.getValue());
        assertEquals("context", model.getScopeStr());
        assertEquals("/tmp/config.properties", model.getFile());
        assertEquals("classpath:myResource.properties", model.getResource());
    }

    /**
     * Verify that missing attributes result in {@code null} values in the created {@link PropertyModel}.
     */
    @Test
    public void testBuildCurrentModelWithMissingAttributes() {
        PropertyAction action = new PropertyAction();

        // Only provide a subset of attributes.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");
        // VALUE, SCOPE, FILE and RESOURCE are omitted on purpose.

        PropertyModel model = (PropertyModel) action.buildCurrentModel(null, "property", attrs);

        assertEquals("onlyName", model.getName());
        assertNull("Value should be null when the attribute is missing", model.getValue());
        assertNull("Scope should be null when the attribute is missing", model.getScopeStr());
        assertNull("File should be null when the attribute is missing", model.getFile());
        assertNull("Resource should be null when the attribute is missing", model.getResource());
    }

    /**
     * Verify that empty string attribute values are preserved (i.e. not converted to {@code null}).
     */
    @Test
    public void testBuildCurrentModelWithEmptyStrings() {
        PropertyAction action = new PropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "");

        PropertyModel model = (PropertyModel) action.buildCurrentModel(null, "property", attrs);

        assertEquals("", model.getName());
        assertEquals("", model.getValue());
        assertEquals("", model.getScopeStr());
        assertEquals("", model.getFile());
        assertEquals("", model.getResource());
    }

    /**
     * Verify that {@link PropertyAction#validPreconditions} does not throw when the
     * {@link SaxEventInterpretationContext} argument is {@code null}.
     */
    @Test
    public void testValidPreconditionsHandlesNullContext() {
        PropertyAction action = new PropertyAction();

        // The method should simply return true and not raise a NullPointerException.
        assertTrue(action.validPreconditions(null, "anyElement", new AttributesImpl()));
    }
}
