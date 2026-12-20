package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class EventEvaluatorActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link EventEvaluatorAction}
     * visible for testing.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Utility method to create an {@link Attributes} instance containing the
     * requested name and class attributes.
     */
    private static Attributes createAttributes(String nameValue, String classValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (classValue != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", classValue);
        }
        return attrs;
    }

    /**
     * Test {@link EventEvaluatorAction#validPreconditions(...)} when the required
     * {@code name} attribute is present.  The method should return {@code true}.
     */
    @Test
    public void testValidPreconditions_WithNameAttribute_ReturnsTrue() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        // The context is not used by the pre‑condition validator, so we can pass null.
        SaxEventInterpretationContext ctx = null;
        Attributes attrs = createAttributes("myEvaluator", null);

        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);
        assertTrue("Pre‑conditions should be valid when a name attribute is supplied", result);
    }

    /**
     * Test {@link EventEvaluatorAction#validPreconditions(...)} when the {@code name}
     * attribute is missing.  The method should return {@code false}.
     */
    @Test
    public void testValidPreconditions_WithoutNameAttribute_ReturnsFalse() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext ctx = null;
        Attributes attrs = createAttributes(null, null); // no attributes at all

        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);
        assertFalse("Pre‑conditions should be invalid when the name attribute is missing", result);
    }

    /**
     * Test {@link EventEvaluatorAction#buildCurrentModel(...)} – the returned model
     * must be an {@link EventEvaluatorModel} with its {@code name} and {@code className}
     * properties correctly populated from the supplied attributes.
     */
    @Test
    public void testBuildCurrentModel_PopulatesProperties() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext ctx = null; // not used in the method
        String expectedName = "myEvaluator";
        String expectedClass = "com.example.MyEvaluator";
        Attributes attrs = createAttributes(expectedName, expectedClass);

        Model model = action.callBuildCurrentModel(ctx, "eventEvaluator", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        // The NamedComponentModel API (which EventEvaluatorModel extends) provides
        // getName() and getClassName() – we use them to verify the values.
        assertEquals("The name attribute should be transferred to the model",
                expectedName, evaluatorModel.getName());
        assertEquals("The class attribute should be transferred to the model",
                expectedClass, evaluatorModel.getClassName());
    }

    /**
     * Test the whole {@code begin(...)} life‑cycle when the pre‑conditions are satisfied.
     * After a successful call the model stack of the {@link SaxEventInterpretationContext}
     * must contain the newly created {@link EventEvaluatorModel}.
     */
    @Test
    public void testBegin_WithValidPreconditions_PushesModel() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Minimal but functional context – the concrete implementations of Context
        // and SaxEventInterpreter are not needed for this test, so we pass null.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Attributes attrs = createAttributes("validName", "com.example.ValidEvaluator");

        // The name passed to begin is the XML element name; it is irrelevant for the
        // logic under test, but we use a realistic value.
        action.begin(ctx, "eventEvaluator", attrs);

        // After begin, the model stack must contain exactly one model and it must be
        // an EventEvaluatorModel with the expected properties.
        assertFalse("Model stack should not be empty after a successful begin", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertTrue("Top model on the stack should be an EventEvaluatorModel",
                top instanceof EventEvaluatorModel);
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) top;
        assertEquals("Name should be propagated to the model", "validName", evaluatorModel.getName());
        assertEquals("Class name should be propagated to the model",
                "com.example.ValidEvaluator", evaluatorModel.getClassName());
    }

    /**
     * Test the {@code begin(...)} life‑cycle when the required {@code name}
     * attribute is missing.  In this situation the pre‑conditions are not met,
     * therefore the action must *not* push any model onto the stack.
     */
    @Test
    public void testBegin_WithInvalidPreconditions_DoesNotPushModel() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        Attributes attrs = createAttributes(null, "com.example.NoName");

        action.begin(ctx, "eventEvaluator", attrs);

        assertTrue("Model stack must remain empty when pre‑conditions fail", ctx.isModelStackEmpty());
    }
}
