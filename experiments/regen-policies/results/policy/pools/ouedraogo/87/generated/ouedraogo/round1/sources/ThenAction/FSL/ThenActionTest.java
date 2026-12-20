package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ThenAction}. The tests exercise the protected
 * {@code validPreconditions} and {@code buildCurrentModel} methods as well as
 * the public {@code begin}/{@code end} workflow defined in {@link BaseModelAction}.
 *
 * The test class creates a small concrete subclass that exposes the protected
 * methods, allowing us to call them directly without resorting to reflection.
 *
 * No external Logback classes are required – a {@code SaxEventInterpretationContext}
 * is instantiated with {@code null} {@code Context} and {@code SaxEventInterpreter}
 * because the code under test does not dereference them for the scenarios covered.
 */
public class ThenActionTest {

    /**
     * A tiny concrete subclass that makes the protected methods of {@link ThenAction}
     * publicly accessible for testing.
     */
    private static class TestableThenAction extends ThenAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Helper that builds a {@link SaxEventInterpretationContext} with the minimal
     * constructor arguments (both {@code null}). This is sufficient for the
     * {@code PreconditionValidator} used by {@code ThenAction}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_WithNoAttributes_ReturnsTrue() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = action.validPreconditions(ic, "then", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_WithUnexpectedAttribute_ReturnsFalse() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "someValue"); // an unexpected attribute

        boolean result = action.validPreconditions(ic, "then", attrs);
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    @Test
    public void buildCurrentModel_ReturnsThenModelInstance() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ic, "then", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ThenModel", model instanceof ThenModel);
    }

    @Test
    public void beginPushesThenModelOntoContextStack_WhenPreconditionsValid() throws Exception {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // No exception should be thrown
        action.begin(ic, "then", emptyAttrs);

        // After begin, the top of the model stack must be a ThenModel
        Model top = ic.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("The model on the stack must be a ThenModel", top instanceof ThenModel);
    }

    @Test
    public void beginDoesNotPushModel_WhenPreconditionsInvalid() throws Exception {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Create attributes that violate the zero‑attribute rule
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        // begin should still complete without throwing, but it must not push a model
        action.begin(ic, "then", attrs);

        assertTrue("Model stack must be empty when preconditions are invalid", ic.isModelStackEmpty());
    }

    @Test
    public void endPopsModelFromContextStack() throws Exception {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Push a model by calling begin with valid preconditions
        action.begin(ic, "then", emptyAttrs);
        assertFalse("Stack should contain a model after begin()", ic.isModelStackEmpty());

        // Now call end – BaseModelAction should pop the model
        action.end(ic, "then");
        assertTrue("Stack should be empty after end()", ic.isModelStackEmpty());
    }
}
