package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor requires a {@code Context} and a {@code SaxEventInterpreter};
     * both may be {@code null} for the purpose of these tests because the
     * {@code ImplicitModelAction} does not use them directly.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that creates an {@link AttributesImpl} containing a single
     * attribute {@code class} with the supplied value.
     */
    private AttributesImpl attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", ImplicitModelAction.CLASS_ATTRIBUTE, ImplicitModelAction.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /**
     * Accesses the private {@code currentImplicitModelStack} field of the
     * {@link ImplicitModelAction} instance using reflection.
     */
    @SuppressWarnings("unchecked")
    private java.util.Stack<ImplicitModel> getStack(ImplicitModelAction action) throws Exception {
        Field f = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        f.setAccessible(true);
        return (java.util.Stack<ImplicitModel>) f.get(action);
    }

    @Test
    public void beginShouldCreateImplicitModelWithCorrectTag() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String elementName = "myTag";
        String className = "com.example.MyClass";
        AttributesImpl attrs = attributesWithClass(className);

        action.begin(ctx, elementName, attrs);

        // The model pushed onto the context stack must be an ImplicitModel
        Model top = ctx.peekModel();
        assertTrue("Top model should be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag name must be stored", elementName, top.getTag());

        // The internal stack of the action must contain exactly one element
        java.util.Stack<ImplicitModel> stack = getStack(action);
        assertEquals(1, stack.size());
        assertSame(top, stack.peek());
    }

    @Test
    public void bodyShouldAppendTextToCurrentImplicitModel() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        action.begin(ctx, "test", attributesWithClass(null));
        action.body(ctx, "first");
        action.body(ctx, " second");

        Model model = ctx.peekModel();
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void endShouldAttachChildToParentWhenParentExists() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Create and push a parent model
        ImplicitModel parent = new ImplicitModel();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // Begin a child element
        action.begin(ctx, "child", attributesWithClass(null));
        action.body(ctx, "payload");
        // End the child element
        action.end(ctx, "child");

        // After end, the child must be a sub‑model of the parent
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        Model child = subModels.get(0);
        assertEquals("child", child.getTag());
        assertEquals("payload", child.getBodyText());

        // The action's internal stack must be empty after a successful end
        java.util.Stack<ImplicitModel> stack = getStack(action);
        assertTrue(stack.isEmpty());

        // The interpretation context stack must now contain only the parent model
        assertEquals(parent, ctx.peekModel());
    }

    @Test
    public void endShouldLeaveStackIntactWhenModelMismatchOccurs() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Begin a child element – this pushes an ImplicitModel onto both stacks
        action.begin(ctx, "child", attributesWithClass(null));

        // Push a *different* model onto the interpretation context stack to cause a mismatch
        ImplicitModel other = new ImplicitModel();
        other.setTag("different");
        ctx.pushModel(other);

        // Invoke end – it should detect the mismatch, log an error and return without popping
        action.end(ctx, "child");

        // The action's internal stack must still contain the original child model
        java.util.Stack<ImplicitModel> stack = getStack(action);
        assertEquals(1, stack.size());

        // The interpretation context stack still has the mismatching model on top
        Model top = ctx.peekModel();
        assertSame(other, top);
    }

    @Test
    public void endShouldLogWarningsWhenNoParentModelIsPresent() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No parent model is pushed – the context stack is empty
        action.begin(ctx, "orphan", attributesWithClass(null));
        // End the element; warnings are emitted but no exception is thrown
        action.end(ctx, "orphan");

        // The internal stack must be empty after the end call
        java.util.Stack<ImplicitModel> stack = getStack(action);
        assertTrue(stack.isEmpty());

        // The context stack must also be empty
        assertTrue(ctx.isModelStackEmpty());
    }
}
