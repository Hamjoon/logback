package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ParamActionTest {

    /**
     * Helper method to create a {@link SaxEventInterpretationContext} that can be used
     * by {@link ParamAction}.  The {@code ContextBase} implementation from logback
     * provides a functional {@link ch.qos.logback.core.spi.StatusManager} so that
     * any warnings added by the action are safely recorded without needing a custom
     * context implementation.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // The SaxEventInterpreter argument is not used by ParamAction, so we can pass null.
        return new SaxEventInterpretationContext(new ContextBase(), null);
    }

    /**
     * Creates an {@link AttributesImpl} instance populated with the supplied name/value
     * pairs.  The constants {@link Action#NAME_ATTRIBUTE} and {@link Action#VALUE_ATTRIBUTE}
     * are defined in the superclass {@link Action}.
     */
    private AttributesImpl attributes(String nameValue, String valueValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (valueValue != null) {
            attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", valueValue);
        }
        return attrs;
    }

    @Test
    public void testBuildCurrentModel_WithBothAttributesSet() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = attributes("myParam", "myValue");
        Model model = action.buildCurrentModel(ic, "param", attrs);

        assertTrue("Returned model should be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("Name attribute should be transferred to the model", "myParam", paramModel.getName());
        assertEquals("Value attribute should be transferred to the model", "myValue", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_NameMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = attributes(null, "onlyValue");
        Model model = action.buildCurrentModel(ic, "param", attrs);

        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertNull("Missing name attribute should result in null name", paramModel.getName());
        assertEquals("Value attribute should still be set", "onlyValue", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_ValueMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = attributes("onlyName", null);
        Model model = action.buildCurrentModel(ic, "param", attrs);

        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("Name attribute should be set", "onlyName", paramModel.getName());
        assertNull("Missing value attribute should result in null value", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_BothAttributesMissing() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = attributes(null, null);
        Model model = action.buildCurrentModel(ic, "param", attrs);

        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertNull("Name should be null when attribute is missing", paramModel.getName());
        assertNull("Value should be null when attribute is missing", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_AttributeValuesWithSpecialCharacters() {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Use characters that could be problematic in XML or later processing
        String specialName = "param-äöü-ß-😀";
        String specialValue = "value-<>&\"'\\-🚀";

        AttributesImpl attrs = attributes(specialName, specialValue);
        Model model = action.buildCurrentModel(ic, "param", attrs);

        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("Special characters in name must be preserved", specialName, paramModel.getName());
        assertEquals("Special characters in value must be preserved", specialValue, paramModel.getValue());
    }
}
