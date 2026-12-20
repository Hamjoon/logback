package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ParamActionTest {

    /**
     * Helper method to create a minimal SaxEventInterpretationContext.
     * The constructor accepts {@code null} for both the {@code Context} and the
     * {@code SaxEventInterpreter} because the tests do not depend on any
     * contextual behaviour.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper method to create an {@link Attributes} instance that contains the
     * required {@code name} and {@code value} attributes.
     *
     * @param name  the value for the {@code name} attribute (may be {@code null})
     * @param value the value for the {@code value} attribute (may be {@code null})
     * @return an {@link Attributes} object populated with the supplied data
     */
    private Attributes createAttributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        if (name != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (value != null) {
            attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", value);
        }
        return attrs;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for buildCurrentModel                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModelSetsNameAndValue() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = createAttributes("myParamName", "myParamValue");

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        // NamedModel (the superclass of ParamModel) defines getName()/setName.
        // The API is not shown but it exists in the real library.
        assertEquals("myParamName", paramModel.getName());
        assertEquals("myParamValue", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModelWithMissingName() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Only value attribute is supplied
        Attributes attrs = createAttributes(null, "onlyValue");

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertTrue(model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertNull("Name should be null when attribute is missing", paramModel.getName());
        assertEquals("onlyValue", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModelWithMissingValue() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Only name attribute is supplied
        Attributes attrs = createAttributes("onlyName", null);

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertTrue(model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertEquals("onlyName", paramModel.getName());
        assertNull("Value should be null when attribute is missing", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModelWithEmptyAttributes() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No attributes at all
        Attributes attrs = createAttributes(null, null);

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertTrue(model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertNull(paramModel.getName());
        assertNull(paramModel.getValue());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for validPreconditions                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testValidPreconditionsAllAttributesPresent() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = createAttributes("someName", "someValue");

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertTrue("validPreconditions should return true when both attributes are present", result);
    }

    @Test
    public void testValidPreconditionsMissingName() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // value present, name missing
        Attributes attrs = createAttributes(null, "valueOnly");

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsMissingValue() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // name present, value missing
        Attributes attrs = createAttributes("nameOnly", null);

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when value attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsBothAttributesMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // no attributes at all
        Attributes attrs = createAttributes(null, null);

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when both attributes are missing", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributesThrowsException() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing a null Attributes reference should provoke an NPE inside the method
        action.validPreconditions(ctx, "param", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModelWithNullAttributesThrowsException() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            action.buildCurrentModel(ctx, "param", null);
            fail("Expected NullPointerException when attributes are null");
        } catch (NullPointerException e) {
            // Expected path
        }
    }

    @Test
    public void testValidPreconditionsWithEmptyStringAttributes() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty strings are still values; the validator should consider them present
        Attributes attrs = createAttributes("", "");

        boolean result = action.validPreconditions(ctx, "param", attrs);
        // The exact behaviour of PreconditionValidator with empty strings is not documented,
        // but the most permissive expectation is that they are accepted.
        assertTrue("validPreconditions should treat empty strings as present attributes", result);
    }
}
