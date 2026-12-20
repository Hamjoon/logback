package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal {@code begin} processing – model creation, attribute handling and stack push</li>
 *   <li>normal {@code body} processing – text accumulation</li>
 *   <li>normal {@code end} processing – matching models, parent handling and stack clean‑up</li>
 *   <li>error path in {@code end} when the model on the interpretation context does not match the internal stack</li>
 *   <li>warning path in {@code end} when no parent model is present</li>
 * </ul>
 *
 * A tiny concrete subclass {@code TestableImplicitModelAction} is used to capture
 * {@code addError} and {@code addWarn} calls without needing a real {@code StatusManager}.
 */
public class ImplicitModelActionTest {

    /** Simple subclass that records error / warn messages for verification. */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        final List<String> errorMessages = new ArrayList<>();
        final List<String> warnMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }
    }

    private TestableImplicitModelAction action;
    private SaxEventInterpretationContext ictx;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are not used by the logic we test,
        // therefore we can safely pass {@code null}.
        ictx = new SaxEventInterpretationContext(null, null);
        action = new TestableImplicitModelAction();
    }

    /**
     * Verifies that {@code begin} creates an {@link ImplicitModel},
     * sets the tag and class name, pushes the model onto its internal
     * stack and onto the {@link SaxEventInterpretationContext}.
     */
    @Test
    public void testBeginCreatesAndPushesModel() throws ActionException {
        String elementName = "myElement";
        String className = "com.example.MyClass";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);

        action.begin(ictx, elementName, attrs);

        // The internal stack must contain exactly one element.
        assertEquals(1, action.currentImplicitModelStack.size());

        ImplicitModel modelFromStack = action.currentImplicitModelStack.peek();
        assertNotNull(modelFromStack);
        assertEquals(elementName, modelFromStack.getTag());
        assertEquals(className, modelFromStack.getClassName());

        // The context must hold the same model on top of its own stack.
        Model modelFromContext = ictx.peekModel();
        assertSame(modelFromStack, modelFromContext);
    }

    /**
     * Verifies that {@code body} appends text to the current {@link ImplicitModel}.
     */
    @Test
    public void testBodyAppendsText() throws ActionException {
        // Prepare a model via begin().
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "dummy");
        action.begin(ictx, "elem", attrs);

        String body1 = "first part ";
        String body2 = "second part";

        action.body(ictx, body1);
        action.body(ictx, body2);

        ImplicitModel current = action.currentImplicitModelStack.peek();
        assertEquals(body1 + body2, current.getBodyText());
    }

    /**
     * Normal {@code end} flow:
     * <ol>
     *   <li>the model popped from the context matches the one on the internal stack</li>
     *   <li>a parent model exists, therefore the implicit model is added as a sub‑model</li>
     *   <li>the internal stack is cleaned up</li>
     * </ol>
     */
    @Test
    public void testEndNormalFlowAddsSubModelToParent() throws ActionException {
        // Create and push a parent model.
        Model parent = new Model();
        parent.setTag("parent");
        ictx.pushModel(parent);

        // Begin creates the implicit model and pushes it on top.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");
        action.begin(ictx, "child", attrs);

        // Ensure the stacks are as expected before ending.
        assertEquals(1, action.currentImplicitModelStack.size());
        assertEquals(parent, ictx.peekModel().peekModel()); // parent is now second from top.

        // End the element.
        action.end(ictx, "child");

        // After end, the internal stack must be empty.
        assertTrue(action.currentImplicitModelStack.isEmpty());

        // The parent should now contain the implicit model as a sub‑model.
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        Model added = subModels.get(0);
        assertEquals("child", added.getTag());
        assertEquals("my.Class", ((ImplicitModel) added).getClassName());
    }

    /**
     * When the model obtained from the context does **not** match the one
     * stored in {@code currentImplicitModelStack}, the action must report an error
     * and leave the stacks untouched.
     */
    @Test
    public void testEndModelMismatchReportsError() throws ActionException {
        // Begin creates a proper implicit model.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "A");
        action.begin(ictx, "elem", attrs);

        // Corrupt the interpretation context by pushing a *different* model.
        Model other = new Model();
        other.setTag("different");
        ictx.pushModel(other);   // now top of context stack is 'other'

        // End should detect the mismatch.
        action.end(ictx, "elem");

        // Verify an error was recorded.
        assertFalse(action.errorMessages.isEmpty());
        String errMsg = action.errorMessages.get(0);
        assertThat(errMsg, Matchers.containsString("does not match"));

        // Internal stack must still contain the original implicit model
        // (the action does not pop it on mismatch).
        assertEquals(1, action.currentImplicitModelStack.size());

        // The context stack still contains the mismatching model on top.
        assertSame(other, ictx.peekModel());
    }

    /**
     * When there is no parent model after popping the implicit model,
     * the action must emit two specific warnings defined in {@link ErrorCodes}.
     */
    @Test
    public void testEndNoParentModelEmitsWarnings() throws ActionException {
        // No parent model is pushed onto the context.

        // Begin creates the implicit model.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "B");
        action.begin(ictx, "lonely", attrs);

        // End should pop the model and then find no parent.
        action.end(ictx, "lonely");

        // Verify that exactly two warnings have been recorded and they contain
        // the expected error‑code constants.
        assertEquals(2, action.warnMessages.size());
        assertTrue(action.warnMessages.get(0).contains(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        assertTrue(action.warnMessages.get(1).contains(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));

        // After end, the internal stack must be empty.
        assertTrue(action.currentImplicitModelStack.isEmpty());
    }
}
