package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /** --------------------------------------------------------------------
     *  Helper methods
     *  -------------------------------------------------------------------- */

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The real
     * implementation only needs a {@link Context} and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter};
     * both can be {@code null} for the purpose of these unit tests because the
     * {@code ImplicitModelAction} never dereferences them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Returns the size of the private {@code currentImplicitModelStack} field
     * inside an {@link ImplicitModelAction} instance using reflection.
     */
    private int getImplicitStackSize(ImplicitModelAction action) throws Exception {
        Field f = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) f.get(action);
        return stack.size();
    }

    /**
     * Returns the top element of the private {@code currentImplicitModelStack}
     * field (or {@code null} if the stack is empty) using reflection.
     */
    private ImplicitModel peekImplicitStack(ImplicitModelAction action) throws Exception {
        Field f = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) f.get(action);
        return stack.isEmpty() ? null : stack.peek();
    }

    /** --------------------------------------------------------------------
     *  Public method signatures (extracted from the class under test)
     *  -------------------------------------------------------------------- *
     *
     *  public void begin(SaxEventInterpretationContext interpretationContext,
     *                    String name,
     *                    Attributes attributes) throws ActionException
     *
     *  public void body(SaxEventInterpretationContext ec,
     *                   String body)
     *
     *  public void end(SaxEventInterpretationContext interpretationContext,
     *                  String name) throws ActionException
     *
     */

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  -------------------------------------------------------------------- */

    @Test
    public void testBeginCreatesImplicitModelWithTagAndClass() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // prepare attributes with a CLASS_ATTRIBUTE entry
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        action.begin(ctx, "myTag", attrs);

        // after begin, the top model in the context should be an ImplicitModel
        Model top = ctx.peekModel();
        assertTrue("Top model should be an ImplicitModel", top instanceof ImplicitModel);
        ImplicitModel implicit = (ImplicitModel) top;

        assertEquals("Tag should be stored", "myTag", implicit.getTag());
        // the class name is stored via the setter in ImplicitModel (inherited from ComponentModel)
        // we cannot access it directly, but we can verify that the attribute was set
        // by checking that the internal field is not null through reflection
        Field classNameField = ImplicitModel.class.getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        assertEquals("Class name should be stored", "com.example.MyClass",
                classNameField.get(implicit));
    }

    @Test
    public void testBodyAppendsTextToImplicitModel() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // begin first so the stack is populated
        action.begin(ctx, "testTag", new AttributesImpl());

        String bodyText = "some body content";
        action.body(ctx, bodyText);

        ImplicitModel implicit = (ImplicitModel) ctx.peekModel();
        assertEquals("Body text should be stored in the model", bodyText, implicit.getBodyText());
    }

    @Test
    public void testEndAddsImplicitModelToParentWhenParentExists() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create a parent model and push it onto the context stack
        Model parent = new Model();
        parent.setTag("parentTag");
        ctx.pushModel(parent);

        // begin creates the implicit model and pushes it
        action.begin(ctx, "childTag", new AttributesImpl());

        // add some body text
        action.body(ctx, "child body");

        // now finish the element
        action.end(ctx, "childTag");

        // after end, the implicit model should be a sub‑model of the parent
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subModels.size());
        Model child = subModels.get(0);
        assertTrue("Sub‑model should be an ImplicitModel", child instanceof ImplicitModel);
        assertEquals("Child tag should be preserved", "childTag", child.getTag());
        assertEquals("Child body should be preserved", "child body", child.getBodyText());

        // the internal stack must be empty now
        assertEquals("Implicit stack must be empty after successful end",
                0, getImplicitStackSize(action));
    }

    /** --------------------------------------------------------------------
     *  Edge‑case & error‑handling tests
     *  -------------------------------------------------------------------- */

    @Test
    public void testBeginWithMissingClassAttributeSetsClassNameToNull() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes without CLASS_ATTRIBUTE entry
        AttributesImpl attrs = new AttributesImpl(); // empty

        action.begin(ctx, "noClassTag", attrs);

        ImplicitModel implicit = (ImplicitModel) ctx.peekModel();

        // verify that the private 'className' field is null
        Field classNameField = ImplicitModel.class.getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        assertNull("Class name should be null when attribute is missing",
                classNameField.get(implicit));
    }

    @Test(expected = java.util.EmptyStackException.class)
    public void testBodyThrowsWhenNoImplicitModelOnStack() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No begin() call – the internal stack is empty
        action.body(ctx, "orphan body");
    }

    @Test(expected = java.util.EmptyStackException.class)
    public void testEndThrowsWhenNoImplicitModelOnStack() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No begin() call – the internal stack is empty
        action.end(ctx, "anyTag");
    }

    @Test
    public void testEndWhenImplicitModelDoesNotMatchPoppedModelAddsErrorAndKeepsStack() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // push a dummy parent so that popModel() will return it later
        Model dummyParent = new Model();
        ctx.pushModel(dummyParent);

        // begin creates and pushes the implicit model
        action.begin(ctx, "mismatchTag", new AttributesImpl());

        // push a *different* model onto the context stack to cause a mismatch
        Model otherModel = new Model();
        otherModel.setTag("other");
        ctx.pushModel(otherModel);

        // invoke end – it should detect the mismatch and NOT pop the implicit stack
        action.end(ctx, "mismatchTag");

        // verify that the implicit stack still contains the original model
        assertEquals("Stack size should remain 1 after mismatch", 1, getImplicitStackSize(action));
        ImplicitModel stillOnStack = peekImplicitStack(action);
        assertNotNull("Implicit model must still be present on stack", stillOnStack);
        assertEquals("Tag of the still‑present model must be unchanged",
                "mismatchTag", stillOnStack.getTag());

        // the parent model (dummyParent) should still be on the context stack
        Model top = ctx.peekModel();
        assertEquals("Top model on the context stack should be the mismatched one",
                otherModel, top);
    }

    @Test
    public void testEndWhenNoParentModelLogsWarningsButDoesNotFail() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No parent model is pushed – the model stack is empty
        action.begin(ctx, "lonelyTag", new AttributesImpl());

        // End should not throw and should issue warnings (we cannot inspect warnings
        // without a concrete StatusManager implementation, but we can assert that
        // the implicit stack is cleared)
        action.end(ctx, "lonelyTag");

        assertEquals("Implicit stack must be empty after end even when no parent",
                0, getImplicitStackSize(action));
    }

    @Test
    public void testBodyWithNullStringDoesNotThrow() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        action.begin(ctx, "nullBodyTag", new AttributesImpl());

        // Passing null should be safe – addText handles null gracefully
        action.body(ctx, null);

        ImplicitModel implicit = (ImplicitModel) ctx.peekModel();
        assertNull("Body text should be null when null is supplied", implicit.getBodyText());
    }
}
