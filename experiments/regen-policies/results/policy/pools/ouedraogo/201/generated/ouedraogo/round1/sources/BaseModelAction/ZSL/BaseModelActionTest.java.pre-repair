package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Stack;

/**
 * Unit tests for {@link BaseModelAction}.
 *
 * The tests use a concrete implementation of {@link BaseModelAction}
 * that supplies a simple {@link Model} instance and optionally overrides
 * {@link #validPreconditions(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}
 * to exercise the error‑path.
 *
 * No external mocking frameworks are used – all required objects are created
 * with real constructors that are part of the public API listed in the
 * task description.
 */
public class BaseModelActionTest {

    /**
     * Minimal stub for {@link SaxEventInterpreter}. The real class is abstract
     * but does not require any functionality for the tests that manipulate the
     * model stack.
     */
    private static class StubSaxEventInterpreter extends SaxEventInterpreter {
        // No additional behaviour required.
    }

    /**
     * Concrete subclass of {@link BaseModelAction} used in the tests.
     * It creates a fresh {@link Model} for every call to {@code buildCurrentModel}
     * and records any warnings emitted via {@code addWarn}.
     */
    private static class TestAction extends BaseModelAction {
        private final StringBuilder warnings = new StringBuilder();

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            // By default allow the action – tests can override this behaviour
            // by creating an anonymous subclass.
            return true;
        }

        @Override
        protected void addWarn(String msg) {
            // Capture warnings so that tests can assert on them.
            warnings.append(msg).append('\n');
        }

        String getWarnings() {
            return warnings.toString();
        }
    }

    /**
     * Helper to create a fresh {@link SaxEventInterpretationContext} with an empty
     * model stack. The {@code Context} argument is not needed for the stack
     * operations exercised by the tests, therefore {@code null} is supplied.
     */
    private SaxEventInterpretationContext freshContext() {
        return new SaxEventInterpretationContext(null, new StubSaxEventInterpreter());
    }

    @Test
    public void testBeginWithValidPreconditionsAndNoParent() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();
        TestAction action = new TestAction();

        // Execute begin – the stack is empty, therefore no parent model.
        action.begin(ctx, "testTag", null);

        // Verify that a model has been pushed.
        assertFalse("Model stack should not be empty after begin()", ctx.isModelStackEmpty());

        Model pushed = ctx.peekModel();
        assertNotNull("Pushed model must not be null", pushed);
        assertEquals("Tag must be set to the element name", "testTag", pushed.getTag());

        // Line number is set by BaseModelAction; it must be non‑negative.
        assertTrue("Line number should be >= 0", pushed.getLineNumber() >= 0);

        // No parent model should have been recorded.
        assertNull("parentModel should be null when stack was empty", getPrivateField(action, "parentModel"));
    }

    @Test
    public void testBeginWithParentModel() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();

        // Push a parent model onto the context before invoking begin().
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        TestAction action = new TestAction();
        action.begin(ctx, "childTag", null);

        // After begin, the stack top must be the newly created child model.
        Model child = ctx.peekModel();
        assertNotNull(child);
        assertEquals("childTag", child.getTag());

        // The private field parentModel should reference the model we pushed earlier.
        Model recordedParent = (Model) getPrivateField(action, "parentModel");
        assertSame("parentModel should reference the model that was on the stack", parent, recordedParent);
    }

    @Test
    public void testBeginWhenPreconditionsFail() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();

        // Create an anonymous subclass that forces precondition failure.
        TestAction action = new TestAction() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                  String name,
                                                  org.xml.sax.Attributes attributes) {
                return false;
            }
        };

        action.begin(ctx, "anyTag", null);

        // inError flag must be true and no model pushed.
        assertTrue("inError should be true after failed preconditions", (Boolean) getPrivateField(action, "inError"));
        assertTrue("Model stack must stay empty when preconditions fail", ctx.isModelStackEmpty());

        // currentModel must remain null.
        assertNull("currentModel should be null after failed preconditions", getPrivateField(action, "currentModel"));
    }

    @Test
    public void testBodyAddsTextToCurrentModel() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();
        TestAction action = new TestAction();

        action.begin(ctx, "elem", null);
        action.body(ctx, "some text");

        Model model = ctx.peekModel();
        assertEquals("Model body text must match the text added via body()", "some text", model.getBodyText());
    }

    @Test(expected = ActionException.class)
    public void testBodyWhenCurrentModelIsNullThrows() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();
        TestAction action = new TestAction();

        // Directly invoke body without a preceding successful begin().
        action.body(ctx, "text");
    }

    @Test
    public void testEndWhenInErrorDoesNothing() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();

        // Force an error state by using a subclass that fails preconditions.
        TestAction action = new TestAction() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                  String name,
                                                  org.xml.sax.Attributes attributes) {
                return false;
            }
        };
        action.begin(ctx, "tag", null); // this sets inError = true

        // Record stack size before end().
        int sizeBefore = ctx.getCopyOfModelStack().size();

        action.end(ctx, "tag");

        // Stack must be unchanged.
        int sizeAfter = ctx.getCopyOfModelStack().size();
        assertEquals("Stack size must remain unchanged when inError is true", sizeBefore, sizeAfter);
    }

    @Test
    public void testEndAddsSubModelAndPopsWhenParentExists() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();

        // Prepare parent model.
        Model parent = new Model();
        ctx.pushModel(parent);

        TestAction action = new TestAction();
        action.begin(ctx, "child", null); // pushes child on top of parent

        // At this point stack size is 2.
        assertEquals(2, ctx.getCopyOfModelStack().size());

        // Invoke end – should add child to parent and pop it.
        action.end(ctx, "child");

        // Stack should now contain only the parent.
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame(parent, ctx.peekModel());

        // Parent must contain the child as a sub‑model.
        assertEquals(1, parent.getSubModels().size());
        Model recordedChild = parent.getSubModels().get(0);
        assertEquals("child", recordedChild.getTag());
    }

    @Test
    public void testEndWhenModelMismatchEmitsWarnings() throws Exception {
        SaxEventInterpretationContext ctx = freshContext();

        // Push a parent and then a mismatching model.
        Model parent = new Model();
        ctx.pushModel(parent);

        // Create the action and begin – this pushes a proper currentModel.
        TestAction action = new TestAction();
        action.begin(ctx, "good", null);
        Model goodModel = ctx.peekModel();

        // Now push a *different* model on top, simulating a mismatch.
        Model bad = new Model();
        bad.setTag("bad");
        ctx.pushModel(bad);

        // End should notice the mismatch and call addWarn twice.
        action.end(ctx, "good");

        String warnings = action.getWarnings();
        assertThat("Warnings must contain the mismatched model description",
                warnings, Matchers.containsString("The object " + bad + "]"));
        assertThat("Warnings must contain the expected model idString",
                warnings, Matchers.containsString(goodModel.idString()));
        assertThat("Two warning messages are expected", warnings.split("\n").length, Matchers.equalTo(2));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
