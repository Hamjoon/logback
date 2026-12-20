package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ElseActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}.
     * The {@code Context} and {@code SaxEventInterpreter} arguments are not used by the
     * code paths exercised in this test suite, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenNoAttributes() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // An empty Attributes implementation – no attributes at all.
        Attributes emptyAttrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenAttributesPresent() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // Create an Attributes instance containing a single dummy attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions should be false when at least one attribute is present", result);
    }

    @Test
    public void buildCurrentModelCreatesElseModelInstance() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        Model model = action.buildCurrentModel(ctx, "else", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of ElseModel", model instanceof ElseModel);
        // Ensure a fresh instance is created each time.
        Model anotherModel = action.buildCurrentModel(ctx, "else", new AttributesImpl());
        assertNotSame("Each invocation should return a distinct ElseModel instance", model, anotherModel);
    }

    @Test
    public void beginPushesElseModelOntoContextStackWhenPreconditionsValid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // Empty attributes → valid preconditions.
        Attributes emptyAttrs = new AttributesImpl();

        // The begin method is declared in the superclass (BaseModelAction) and may throw ActionException.
        action.begin(ctx, "else", emptyAttrs);

        // After a successful begin, the context should contain a model on its stack.
        assertFalse("Model stack should not be empty after begin", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertTrue("Top model should be an ElseModel", top instanceof ElseModel);
    }

    @Test(expected = IllegalArgumentException.class)
    public void beginThrowsWhenPreconditionsInvalid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // Attributes with a dummy entry – preconditions will be false.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "any", "any", "CDATA", "value");

        // According to BaseModelAction contract, begin should abort (throw) when preconditions fail.
        // The exact exception type depends on the implementation; here we expect an IllegalArgumentException.
        // If the real implementation throws a different RuntimeException, adjust the expected type accordingly.
        action.begin(ctx, "else", attrs);
    }

    @Test
    public void bodyDoesNothingAndDoesNotAlterModelStack() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // Push a dummy model to ensure the stack is not affected by body().
        Model dummy = new Model() {};
        ctx.pushModel(dummy);

        // Call body with arbitrary text – the method is inherited and should be a no‑op for ElseAction.
        action.body(ctx, "some text");

        // The stack should still contain exactly the dummy model we pushed.
        assertFalse("Model stack should still contain the dummy model", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertSame("Top model should be the original dummy model", dummy, top);
    }

    @Test
    public void endDoesNotRemoveModelWhenStackIsEmpty() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createContext();

        // Ensure the model stack is empty.
        assertTrue("Pre‑condition: model stack must be empty", ctx.isModelStackEmpty());

        // Call end – it should not throw and should leave the stack empty.
        action.end(ctx, "else");
        assertTrue("Model stack should remain empty after end", ctx.isModelStackEmpty());
    }
}
