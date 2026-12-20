package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /**
     * Minimal concrete implementation of BaseModelAction used for the tests.
     * It simply creates a fresh {@link Model} instance for every element.
     */
    private static class SimpleAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return new Model();
        }
    }

    /**
     * Helper method to create a fresh {@link SaxEventInterpretationContext}
     * with a null {@link ch.qos.logback.core.Context} and a null
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  The
     * constructor of {@code SaxEventInterpretationContext} accepts nulls
     * because the class only stores the references for later use – none of
     * the methods exercised in these tests dereference them.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * 1. Verify that a normal call to {@code begin} creates a model,
     * pushes it on the stack and sets its tag and line number.
     */
    @Test
    public void testBeginNormal() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        Attributes attrs = new AttributesImpl(); // empty attributes
        action.begin(ic, "testElement", attrs);

        // The model should be on the stack.
        Model top = ic.peekModel();
        assertNotNull("Model should have been pushed on the stack", top);
        // Tag must be the element name.
        assertEquals("testElement", top.getTag());
        // Line number is set (cannot be -1, the static method returns >=0).
        assertTrue("Line number should be non‑negative", top.getLineNumber() >= 0);
    }

    /**
     * 2. Verify that when a parent model already exists on the stack,
     * {@code begin} records it as {@code parentModel}.
     */
    @Test
    public void testBeginWithParent() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent); // simulate a surrounding element

        SimpleAction action = new SimpleAction();
        action.begin(ic, "child", new AttributesImpl());

        // current model is on top of the stack
        Model child = ic.peekModel();
        assertNotNull(child);
        assertEquals("child", child.getTag());

        // The private field {@code parentModel} is not directly accessible,
        // but we can verify the relationship after {@code end} is called.
        action.end(ic, "child"); // should attach child to parent and pop

        // After end the stack top must be the original parent again.
        Model topAfterEnd = ic.peekModel();
        assertSame("Stack should be restored to parent after end()", parent, topAfterEnd);
        // Parent must now contain the child as a sub‑model.
        assertTrue("Parent should contain the child as a sub‑model",
                parent.getSubModels().contains(child));
    }

    /**
     * 3. Verify that when {@code validPreconditions} returns {@code false},
     * {@code begin} sets the {@code inError} flag and does **not** push a model.
     */
    @Test
    public void testBeginInvalidPreconditions() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();

        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
                return new Model();
            }

            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                return false; // force failure
            }
        };

        action.begin(ic, "any", new AttributesImpl());

        // No model should have been pushed.
        assertTrue("Model stack must stay empty when preconditions fail", ic.isModelStackEmpty());

        // End should simply return because {@code inError} is true.
        // No exception should be thrown.
        action.end(ic, "any");
    }

    /**
     * 4. Verify that {@code body} adds the supplied text to the current model.
     */
    @Test
    public void testBodyAddsText() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        action.begin(ic, "elem", new AttributesImpl());
        action.body(ic, "some body text");

        Model model = ic.peekModel();
        assertNotNull(model);
        assertEquals("some body text", model.getBodyText());
    }

    /**
     * 5. Verify that calling {@code body} when no model has been created
     * results in an {@link ActionException}.
     */
    @Test(expected = ActionException.class)
    public void testBodyWhenCurrentModelNull() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        // Directly call body without a preceding begin()
        action.body(ic, "should fail");
    }

    /**
     * 6. Verify that {@code end} does nothing when the action is in error
     * (i.e. {@code inError == true}).
     */
    @Test
    public void testEndWhenInError() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();

        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
                return new Model();
            }

            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                return false; // force error state
            }
        };

        // begin will set inError = true and will not push a model
        action.begin(ic, "elem", new AttributesImpl());

        // end must simply return without throwing.
        action.end(ic, "elem");

        // Stack must still be empty.
        assertTrue(ic.isModelStackEmpty());
    }

    /**
     * 7. Verify that when there is **no** parent model, {@code end}
     * leaves the current model on the stack.
     */
    @Test
    public void testEndWithoutParent() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        action.begin(ic, "solo", new AttributesImpl());
        Model solo = ic.peekModel();
        assertNotNull(solo);

        // No parent was pushed, so after end the stack should still contain the solo model.
        action.end(ic, "solo");
        assertFalse("Stack must not be empty after end when there is no parent", ic.isModelStackEmpty());
        assertSame("The model left on the stack must be the original one", solo, ic.peekModel());
    }

    /**
     * 8. Verify that when a parent model exists, {@code end} adds the current
     * model as a sub‑model of the parent and pops it from the stack.
     */
    @Test
    public void testEndWithParent() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();

        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        SimpleAction action = new SimpleAction();
        action.begin(ic, "child", new AttributesImpl());
        Model child = ic.peekModel();

        // End should link child to parent and pop child.
        action.end(ic, "child");

        // Stack top must be parent again.
        assertSame("After end, parent should be on top of the stack", parent, ic.peekModel());

        // Parent must contain child.
        assertTrue("Parent must contain child as a sub‑model", parent.getSubModels().contains(child));
    }

    /**
     * 9. Edge case: pass {@code null} for the {@link Attributes} argument.
     * The default implementation should tolerate it because it never dereferences
     * the object.
     */
    @Test
    public void testBeginWithNullAttributes() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        // No exception should be thrown.
        action.begin(ic, "nullAttrs", null);
        assertNotNull("Model should still be created when attributes are null", ic.peekModel());
    }

    /**
     * 10. Edge case: empty body string – the model should store an empty string,
     * not {@code null}.
     */
    @Test
    public void testBodyWithEmptyString() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        SimpleAction action = new SimpleAction();

        action.begin(ic, "elem", new AttributesImpl());
        action.body(ic, "");

        Model model = ic.peekModel();
        assertNotNull(model);
        assertEquals("", model.getBodyText());
    }
}
