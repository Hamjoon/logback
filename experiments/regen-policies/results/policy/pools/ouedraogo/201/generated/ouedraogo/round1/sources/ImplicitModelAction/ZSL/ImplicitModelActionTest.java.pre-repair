package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /**
     * A thin wrapper around {@link ImplicitModelAction} that captures calls to
     * {@code addError} and {@code addWarn}.  The original {@code Action}
     * implementation writes messages to a {@link StatusManager} attached to the
     * {@link Context}.  For the purpose of unit testing we only need to know
     * *that* a message was issued and its content, therefore overriding the
     * protected methods is sufficient and does not violate the “no‑mocking”
     * rule.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        String lastError;
        String lastWarn;

        @Override
        protected void addError(String msg) {
            this.lastError = msg;
        }

        @Override
        protected void addWarn(String msg) {
            this.lastWarn = msg;
        }

        void reset() {
            lastError = null;
            lastWarn = null;
        }
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} that does not
     * depend on any real Logback {@link Context} or {@link
     * ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  Passing {@code null}
     * for both arguments is safe because the methods exercised in the tests
     * never touch those fields.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper to obtain the private {@code className} field of
     * {@link ImplicitModel}.  The field is package‑private in the real library,
     * but we access it via reflection to keep the test independent of the
     * library’s accessor methods.
     */
    private String getImplicitModelClassName(ImplicitModel model) throws Exception {
        Field f = ImplicitModel.class.getDeclaredField("className");
        f.setAccessible(true);
        Object value = f.get(model);
        return value == null ? null : value.toString();
    }

    @Test
    public void begin_ShouldCreateAndPushImplicitModel_WithCorrectAttributes() throws Exception {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Prepare attributes: only CLASS_ATTRIBUTE is required for the test.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        String elementName = "myElement";

        // Execute the action.
        action.begin(ic, elementName, attrs);

        // The top of the interpretation‑context stack must be an ImplicitModel.
        Model top = ic.peekModel();
        assertNotNull("Model stack must contain a model after begin()", top);
        assertTrue("Top model must be an ImplicitModel", top instanceof ImplicitModel);

        ImplicitModel implicit = (ImplicitModel) top;
        assertEquals("Tag must be set from element name", elementName, implicit.getTag());

        // Verify that the class name attribute was stored.
        assertEquals("Class name must be stored", "com.example.MyClass",
                getImplicitModelClassName(implicit));
    }

    @Test
    public void body_ShouldAppendTextToCurrentImplicitModel() throws Exception {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Begin creates the model.
        action.begin(ic, "test", new AttributesImpl());

        // First body call.
        action.body(ic, "Hello");
        // Second body call – the implementation should concatenate.
        action.body(ic, " World");

        Model model = ic.peekModel();
        assertTrue("Model should be an ImplicitModel", model instanceof ImplicitModel);
        assertEquals("Body text must be concatenated", "Hello World", model.getBodyText());
    }

    @Test
    public void end_ShouldMatchModelAndAddToParent_WhenParentExists() throws Exception {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Create a parent model and push it onto the stack *before* the action begins.
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        // Begin the implicit model.
        action.begin(ic, "child", new AttributesImpl());
        // Add some body text.
        action.body(ic, "payload");

        // End the implicit model – it should be removed from the internal stack,
        // and added as a sub‑model of the parent.
        action.end(ic, "child");

        // After end(), the implicit‑model stack inside the action must be empty.
        // (We cannot access it directly, but we can verify that the context stack
        // now only contains the parent.)
        assertEquals("Only the parent model should remain on the context stack",
                1, ic.getCopyOfModelStack().size());

        List<Model> subs = parent.getSubModels();
        assertEquals("Parent must have exactly one sub‑model", 1, subs.size());
        Model child = subs.get(0);
        assertEquals("Child tag must be preserved", "child", child.getTag());
        assertEquals("Child body must be preserved", "payload", child.getBodyText());
    }

    @Test
    public void end_ShouldLogError_WhenPoppedModelDoesNotMatch() throws Exception {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Begin pushes an ImplicitModel onto both the action’s internal stack and
        // the interpretation‑context stack.
        action.begin(ic, "mismatch", new AttributesImpl());

        // Push a *different* model onto the context stack to cause a mismatch.
        Model other = new Model();
        other.setTag("other");
        ic.pushModel(other); // now the top of the stack is 'other'

        // End should detect the mismatch and call addError().
        action.end(ic, "mismatch");

        assertNotNull("An error message must have been recorded", action.lastError);
        assertTrue("Error message should contain the word 'does not match'",
                action.lastError.contains("does not match"));
    }

    @Test
    public void end_ShouldWarn_WhenNoParentModelIsFound() throws Exception {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Begin creates the implicit model; we do **not** push any parent model.
        action.begin(ic, "lonely", new AttributesImpl());

        // End should attempt to pop the model, find no parent, and issue two warnings.
        action.end(ic, "lonely");

        assertNotNull("First warning must be recorded", action.lastWarn);
        // The last warning stored is the second call (SKIPPING_IMPLICIT_MODEL_ADDITION).
        // We verify that both expected codes appear in the warning sequence.
        // Because we only keep the *last* warning, we check that it contains the second code.
        assertTrue("Warning must contain SKIPPING_IMPLICIT_MODEL_ADDITION code",
                action.lastWarn.contains(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));
    }
}
