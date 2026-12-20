package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of public methods (informative, no code needed).</li>
 *   <li>Basic functionality of {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Edge‑case handling such as missing/empty attributes.</li>
 * </ul>
 *
 * <p>A small concrete subclass {@code TestableParamAction} is used to expose the
 * protected methods of {@link ParamAction} without altering the production code.
 */
public class ParamActionTest {

    /** Simple subclass that makes the protected methods public for testing. */
    private static class TestableParamAction extends ParamAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /** Helper to create an AttributesImpl instance with the given name/value pairs. */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl a = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String attrName = nameValuePairs[i];
            String attrValue = nameValuePairs[i + 1];
            a.addAttribute("", "", attrName, "CDATA", attrValue);
        }
        return a;
    }

    /** A very small {@link SaxEventInterpretationContext} that does not need a real Context
     *  or SaxEventInterpreter for the methods under test. */
    private SaxEventInterpretationContext ctx() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Tests for validPreconditions                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void validPreconditions_withNameAndValue_returnsTrue() {
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "myParam",
                                     Action.VALUE_ATTRIBUTE, "myValue");
        boolean result = action.callValidPreconditions(ctx(), "param", attrs);
        assertTrue("Both name and value are present – preconditions must be valid", result);
    }

    @Test
    public void validPreconditions_missingName_returnsFalse() {
        TestableParamAction action = new TestableParamAction();
        // only value attribute supplied
        AttributesImpl attrs = attrs(Action.VALUE_ATTRIBUTE, "myValue");
        boolean result = action.callValidPreconditions(ctx(), "param", attrs);
        assertFalse("Missing name attribute – preconditions must be invalid", result);
    }

    @Test
    public void validPreconditions_missingValue_returnsFalse() {
        TestableParamAction action = new TestableParamAction();
        // only name attribute supplied
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "myParam");
        boolean result = action.callValidPreconditions(ctx(), "param", attrs);
        assertFalse("Missing value attribute – preconditions must be invalid", result);
    }

    @Test
    public void validPreconditions_emptyNameAndValue_returnsTrue() {
        // Empty strings are still values; the validator only checks existence.
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "",
                                     Action.VALUE_ATTRIBUTE, "");
        boolean result = action.callValidPreconditions(ctx(), "param", attrs);
        assertTrue("Empty strings are valid attribute values – preconditions must be valid", result);
    }

    @Test
    public void validPreconditions_nullAttributes_returnsFalse() {
        // Passing a null AttributesImpl should be handled gracefully (treated as missing)
        TestableParamAction action = new TestableParamAction();
        boolean result = action.callValidPreconditions(ctx(), "param", null);
        assertFalse("Null attributes object – preconditions must be invalid", result);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Tests for buildCurrentModel                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_populatesNameAndValue() {
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "myParam",
                                     Action.VALUE_ATTRIBUTE, "myValue");

        Model model = action.callBuildCurrentModel(ctx(), "param", attrs);
        assertTrue("Returned model must be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("myParam", paramModel.getName());
        assertEquals("myValue", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_missingName_setsNullName() {
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.VALUE_ATTRIBUTE, "onlyValue");

        Model model = action.callBuildCurrentModel(ctx(), "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertNull("Name attribute missing – getName() should return null", paramModel.getName());
        assertEquals("onlyValue", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_missingValue_setsNullValue() {
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "onlyName");

        Model model = action.callBuildCurrentModel(ctx(), "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("onlyName", paramModel.getName());
        assertNull("Value attribute missing – getValue() should return null", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_emptyAttributes_setsEmptyStrings() {
        TestableParamAction action = new TestableParamAction();
        AttributesImpl attrs = attrs(Action.NAME_ATTRIBUTE, "",
                                     Action.VALUE_ATTRIBUTE, "");

        Model model = action.callBuildCurrentModel(ctx(), "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertEquals("", paramModel.getName());
        assertEquals("", paramModel.getValue());
    }

    @Test
    public void buildCurrentModel_nullAttributes_createsModelWithNulls() {
        TestableParamAction action = new TestableParamAction();
        // The implementation of ParamAction assumes attributes is non‑null; passing null
        // should not throw NPE but result in null name/value.
        Model model = action.callBuildCurrentModel(ctx(), "param", null);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertNull("When attributes are null, name must be null", paramModel.getName());
        assertNull("When attributes are null, value must be null", paramModel.getValue());
    }
}
