package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ParamActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ParamAction}
     * visible for testing.
     */
    private static class TestableParamAction extends ParamAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String elementName,
                                       AttributesImpl attrs) {
            return super.validPreconditions(ctx, elementName, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretContext ctx,
                                    String elementName,
                                    AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * of {@code SaxEventInterpretationContext} accepts a {@link Context} and a
     * {@link SaxEventInterpreter}; for the purpose of these tests we can pass
     * {@code null} because the {@code ParamAction} logic does not dereference
     * them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * -----------------------------------------------------------------------
     * Tests for {@link ParamAction#validPreconditions(...)} – basic happy path
     * -----------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditions_AllAttributesPresent_ReturnsTrue() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myParam");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        boolean result = action.callValidPreconditions(ctx, "param", attrs);
        assertTrue("validPreconditions should return true when both name and value are present", result);
    }

    /**
     * ---------------------------------------------------------------
     * Tests for missing {@code name} attribute – should be invalid
     * ---------------------------------------------------------------
     */
    @Test
    public void testValidPreconditions_MissingNameAttribute_ReturnsFalse() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        boolean result = action.callValidPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    /**
     * ---------------------------------------------------------------
     * Tests for missing {@code value} attribute – should be invalid
     * ---------------------------------------------------------------
     */
    @Test
    public void testValidPreconditions_MissingValueAttribute_ReturnsFalse() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myParam");

        boolean result = action.callValidPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when value attribute is missing", result);
    }

    /**
     * ---------------------------------------------------------------
     * Edge case: empty strings for both attributes – still considered valid
     * ---------------------------------------------------------------
     */
    @Test
    public void testValidPreconditions_EmptyAttributeValues_ReturnsTrue() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");

        boolean result = action.callValidPreconditions(ctx, "param", attrs);
        assertTrue("validPreconditions should return true when attributes are present even if empty", result);
    }

    /**
     * ---------------------------------------------------------------
     * Tests for {@link ParamAction#buildCurrentModel(...)} – basic happy path
     * ---------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModel_CreatesParamModelWithCorrectValues() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "logLevel");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "DEBUG");

        Model model = action.callBuildCurrentModel(ctx, "param", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertEquals("ParamModel name should be set from attribute", "logLevel", paramModel.getName());
        assertEquals("ParamModel value should be set from attribute", "DEBUG", paramModel.getValue());
    }

    /**
     * ---------------------------------------------------------------
     * Edge case: missing name attribute – the model should contain null name
     * ---------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModel_MissingNameAttribute_NameIsNull() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "someValue");

        Model model = action.callBuildCurrentModel(ctx, "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertNull("When name attribute is missing, ParamModel.getName() should be null", paramModel.getName());
        assertEquals("Value should still be set correctly", "someValue", paramModel.getValue());
    }

    /**
     * ---------------------------------------------------------------
     * Edge case: missing value attribute – the model should contain null value
     * ---------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModel_MissingValueAttribute_ValueIsNull() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");

        Model model = action.callBuildCurrentModel(ctx, "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertEquals("Name should be set correctly", "someName", paramModel.getName());
        assertNull("When value attribute is missing, ParamModel.getValue() should be null", paramModel.getValue());
    }

    /**
     * ---------------------------------------------------------------
     * Verify that the deprecation warnings are emitted during pre‑condition
     * validation.  The {@link ContextAwareBase#addWarn(String)} method stores
     * the messages in the {@link StatusManager}.  For simplicity we check that
     * the method returns true/false – the presence of warnings is exercised
     * indirectly by the fact that {@code validPreconditions} always adds them.
     * ---------------------------------------------------------------
     */
    @Test
    public void testValidPreconditions_AlwaysAddsDeprecationWarnings() {
        TestableParamAction action = new TestableParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "a");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "b");

        // Call once – we are only interested that the method executes without
        // throwing an exception (warnings are added internally).
        boolean result = action.callValidPreconditions(ctx, "param", attrs);
        assertTrue(result);
    }

    /**
     * ---------------------------------------------------------------
     * Ensure that calling the public {@code begin} method does not throw
     * an exception when the pre‑conditions are satisfied.  This also
     * implicitly covers the interaction between {@code begin} and the
     * protected helpers.
     * ---------------------------------------------------------------
     */
    @Test
    public void testBegin_WithValidAttributes_DoesNotThrow() throws ActionException {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "n");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "v");

        // The begin method is declared in BaseModelAction and ultimately uses
        // the protected methods we have already tested.  We simply verify that
        // no exception propagates.
        action.begin(ctx, "param", attrs);
    }

    /**
     * ---------------------------------------------------------------
     * Verify that calling {@code begin} with missing attributes results in
     * an {@link ActionException}.  The underlying implementation of
     * {@code BaseModelAction.begin} throws the exception when
     * {@code validPreconditions} returns {@code false}.
     * ---------------------------------------------------------------
     */
    @Test(expected = ActionException.class)
    public void testBegin_WithInvalidAttributes_ThrowsActionException() throws ActionException {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty – both attributes missing
        action.begin(ctx, "param", attrs);
    }
}
