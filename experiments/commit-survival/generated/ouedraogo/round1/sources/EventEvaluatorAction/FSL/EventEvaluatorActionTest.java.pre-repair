package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EventEvaluatorAction}.
 *
 * The tests focus on the two protected methods that contain the
 * logic specific to this action:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the {@code name}
 *       attribute is present.</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link EventEvaluatorModel}
 *       and copies the {@code class} and {@code name} attributes.</li>
 * </ul>
 *
 * Because the methods are protected we expose them via a small concrete
 * subclass that adds public delegating wrappers.  No mocking frameworks are
 * used – real instances of the required Logback classes are constructed.
 */
public class EventEvaluatorActionTest {

    /**
     * A tiny concrete subclass that makes the protected methods of
     * {@link EventEvaluatorAction} accessible to the test code.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String elementName,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, elementName, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String elementName,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with
     * minimal (null) dependencies.  The constructor of
     * {@code SaxEventInterpretationContext} accepts {@code null} for both
     * arguments in the current Logback version, which is sufficient for
     * exercising the action logic.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /**
     * When the mandatory {@code name} attribute is supplied, {@code validPreconditions}
     * must return {@code true}.
     */
    @Test
    public void validPreconditions_acceptsWhenNameIsPresent() {
        // arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Action.NAME_ATTRIBUTE is a constant defined in the superclass.
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // act
        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);

        // assert
        assertTrue("validPreconditions should succeed when the name attribute is present", result);
    }

    /**
     * When the {@code name} attribute is missing, {@code validPreconditions}
     * must return {@code false}.
     */
    @Test
    public void validPreconditions_rejectsWhenNameIsMissing() {
        // arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // act
        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);

        // assert
        assertFalse("validPreconditions should fail when the name attribute is absent", result);
    }

    /**
     * {@code buildCurrentModel} must create an {@link EventEvaluatorModel}
     * and copy the {@code class} and {@code name} attributes into the model.
     */
    @Test
    public void buildCurrentModel_populatesClassAndName() {
        // arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // act
        Model model = action.callBuildCurrentModel(ctx, "eventEvaluator", attrs);

        // assert – the returned model must be an EventEvaluatorModel
        assertTrue("Returned model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        // The NamedComponentModel (superclass) defines getName() and getClassName()
        // We use reflection to avoid compile‑time coupling to those methods,
        // because they are not part of the public API shown in the prompt.
        try {
            java.lang.reflect.Method getNameMethod = evaluatorModel.getClass()
                    .getMethod("getName");
            java.lang.reflect.Method getClassNameMethod = evaluatorModel.getClass()
                    .getMethod("getClassName");

            String name = (String) getNameMethod.invoke(evaluatorModel);
            String className = (String) getClassNameMethod.invoke(evaluatorModel);

            assertEquals("myEvaluator", name);
            assertEquals("com.example.MyEvaluator", className);
        } catch (Exception e) {
            fail("Reflection on EventEvaluatorModel failed: " + e);
        }
    }

    /**
     * The model built by {@code buildCurrentModel} must have a non‑null tag
     * that matches the element name supplied to the method.  This behaviour
     * is defined in {@link BaseModelAction} (the superclass) which sets the
     * tag when the model is pushed onto the stack.  To verify that the tag
     * is correctly initialised we invoke {@code begin} – which internally
     * calls {@code validPreconditions} and {@code buildCurrentModel} – and
     * then inspect the model that ends up on the context stack.
     */
    @Test
    public void begin_pushesModelWithCorrectTag_whenPreconditionsPass() throws Exception {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEval");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Eval");

        // act
        action.begin(ctx, "eventEvaluator", attrs);

        // assert – the model stack must contain exactly one model
        assertFalse("Model stack should not be empty after begin", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertEquals("eventEvaluator", top.getTag());

        // Verify that the model is an EventEvaluatorModel and contains the expected data
        assertTrue(top instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) top;

        // Use reflection again for getters
        java.lang.reflect.Method getName = eem.getClass().getMethod("getName");
        java.lang.reflect.Method getClassName = eem.getClass().getMethod("getClassName");

        assertEquals("myEval", getName.invoke(eem));
        assertEquals("com.example.Eval", getClassName.invoke(eem));
    }

    /**
     * When the {@code name} attribute is missing, {@code begin} must not
     * push any model onto the context stack.
     */
    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no name attribute

        // act
        action.begin(ctx, "eventEvaluator", attrs);

        // assert
        assertTrue("Model stack must remain empty when preconditions fail", ctx.isModelStackEmpty());
    }
}
