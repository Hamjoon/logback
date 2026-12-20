package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ParamActionTest {

    /**
     * Helper that creates an {@link AttributesImpl} instance containing the given
     * name/value pair.  The {@link Action} class expects the attribute keys
     * {@code Action.NAME_ATTRIBUTE} and {@code Action.VALUE_ATTRIBUTE}.
     */
    private AttributesImpl attributes(String name, String value) {
        AttributesImpl atts = new AttributesImpl();
        if (name != null) {
            atts.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (value != null) {
            atts.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", value);
        }
        return atts;
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * requires a {@link ch.qos.logback.core.Context} and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter},
     * but for the purpose of unit‑testing {@link ParamAction} they are not used,
     * therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenBothAttributesPresent() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl atts = attributes("myName", "myValue");

        boolean result = action.validPreconditions(ic, "param", atts);
        assertTrue("Preconditions should be valid when both name and value are present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // only value attribute
        AttributesImpl atts = attributes(null, "myValue");

        boolean result = action.validPreconditions(ic, "param", atts);
        assertFalse("Preconditions should be invalid when the name attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenValueMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // only name attribute
        AttributesImpl atts = attributes("myName", null);

        boolean result = action.validPreconditions(ic, "param", atts);
        assertFalse("Preconditions should be invalid when the value attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenBothAttributesMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl atts = attributes(null, null);

        boolean result = action.validPreconditions(ic, "param", atts);
        assertFalse("Preconditions should be invalid when both name and value are missing", result);
    }

    @Test
    public void buildCurrentModel_createsParamModelWithCorrectData() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl atts = attributes("myParamName", "myParamValue");

        Model model = action.buildCurrentModel(ic, "param", atts);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        // NamedModel (the superclass) provides getName()/setName – it is part of the public API
        // of the library even though it is not listed in the excerpt.
        assertEquals("Name should be copied from the attribute", "myParamName", paramModel.getName());
        assertEquals("Value should be copied from the attribute", "myParamValue", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_handlesNullAttributesGracefully() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // Both attributes are absent – the action should still return a ParamModel
        // with null name/value (the underlying code simply calls getValue on the
        // Attributes object, which returns null when the attribute is missing).
        AttributesImpl atts = attributes(null, null);

        Model model = action.buildCurrentModel(ic, "param", atts);
        assertNotNull("Model should still be created even when attributes are missing", model);
        assertTrue("Model should be a ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertNull("Name should be null when the attribute is missing", paramModel.getName());
        assertNull("Value should be null when the attribute is missing", paramModel.getValue());
    }

    @Test
    public void validPreconditions_addsDeprecationWarnings() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl atts = attributes("someName", "someValue");

        // Before calling, the status manager should have no entries.
        int warningsBefore = action.getStatusManager().getCount();

        action.validPreconditions(ic, "param", atts);

        int warningsAfter = action.getStatusManager().getCount();
        // The implementation adds two warnings unconditionally.
        assertEquals("Two deprecation warnings should be added", warningsBefore + 2, warningsAfter);
    }
}
