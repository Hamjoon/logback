package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /*** Helper concrete class to test the abstract BaseModelAction ***/
    private static class TestAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          Attributes attributes) {
            return new Model();
        }

        /*** Override to simulate a failing pre‑condition ***/
        private boolean forceInvalid = false;

        void setForceInvalid(boolean flag) {
            this.forceInvalid = flag;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              Attributes attributes) {
            return !forceInvalid;
        }
    }

    /*** Minimal Context implementation – we can reuse the concrete class from logback ***/
    private static class SimpleContext extends Context {
        // ContextBase (the usual concrete implementation) is not part of the allowed API.
        // For the purpose of these tests we only need a non‑null Context instance.
    }

    /*** Minimal SaxEventInterpreter – not used by the tested logic ***/
    private static class DummyInterpreter extends SaxEventInterpreter {
        // No behaviour required for the current tests.
    }

    /*** Utility to access package‑private fields via reflection ***/
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = BaseModelAction.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = BaseModelAction.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /*** 1. begin() – normal flow (no parent model on the stack) ***/
    @Test
    public void testBegin_NoParent() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // pre‑condition: stack is empty
        assertTrue(ctx.isModelStackEmpty());

        action.begin(ctx, "testTag", null);

        // currentModel should be on top of the stack
        Model top = ctx.peekModel();
        assertNotNull(top);
        assertEquals("testTag", top.getTag());

        // parentModel should remain null
        assertNull(getField(action, "parentModel"));
        // inError should be false
        assertFalse((Boolean) getField(action, "inError"));
    }

    /*** 2. begin() – with an existing parent model ***/
    @Test
    public void testBegin_WithParent() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // push a dummy parent model
        Model parent = new Model();
        parent.setTag("parentTag");
        ctx.pushModel(parent);

        // now begin the child action
        action.begin(ctx, "childTag", null);

        // child should be on top of stack
        Model child = ctx.peekModel();
        assertNotNull(child);
        assertEquals("childTag", child.getTag());

        // parentModel field should reference the previously pushed model
        assertSame(parent, getField(action, "parentModel"));
    }

    /*** 3. begin() – pre‑condition fails, action goes into error state ***/
    @Test
    public void testBegin_InvalidPreconditions() throws Exception {
        TestAction action = new TestAction();
        action.setForceInvalid(true); // force validPreconditions to return false

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        action.begin(ctx, "anyTag", null);

        // Stack must stay empty because the action aborted
        assertTrue(ctx.isModelStackEmpty());

        // inError flag must be true
        assertTrue((Boolean) getField(action, "inError"));
    }

    /*** 4. body() – normal case adds text to current model ***/
    @Test
    public void testBodyAddsText() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        action.begin(ctx, "myTag", null);
        action.body(ctx, "sample text");

        Model model = ctx.peekModel();
        assertEquals("sample text", model.getBodyText());
    }

    /*** 5. body() – when currentModel is null, should throw ActionException ***/
    @Test(expected = ActionException.class)
    public void testBodyThrowsWhenCurrentModelNull() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // Directly invoke body without calling begin()
        action.body(ctx, "any");
    }

    /*** 6. end() – when inError flag is true, method should return early ***/
    @Test
    public void testEndWhenInError() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // Simulate error state
        setField(action, "inError", true);

        // push a model to make sure stack is not empty before end()
        Model dummy = new Model();
        ctx.pushModel(dummy);
        int sizeBefore = ctx.getCopyOfModelStack().size();

        action.end(ctx, "anyTag");

        // Stack size must be unchanged
        assertEquals(sizeBefore, ctx.getCopyOfModelStack().size());
    }

    /*** 7. end() – no parent model (only child on stack) – child should stay on stack ***/
    @Test
    public void testEnd_NoParentModel() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        action.begin(ctx, "soloTag", null);
        Model child = ctx.peekModel();

        // Ensure parentModel is null
        assertNull(getField(action, "parentModel"));

        action.end(ctx, "soloTag");

        // Child model must still be on the stack because it was not popped
        assertSame(child, ctx.peekModel());
    }

    /*** 8. end() – with parent model – child should be added to parent and popped ***/
    @Test
    public void testEnd_WithParentModel() throws Exception {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // Prepare parent
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // Begin child
        action.begin(ctx, "child", null);
        Model child = ctx.peekModel();

        // Verify parentModel reference
        assertSame(parent, getField(action, "parentModel"));

        // End child
        action.end(ctx, "child");

        // Child must have been popped – stack now contains only parent
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame(parent, ctx.peekModel());

        // Parent should contain the child as a sub‑model
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    /*** 9. validPreconditions() – default implementation returns true ***/
    @Test
    public void testValidPreconditionsDefault() {
        BaseModelAction action = new TestAction(); // TestAction does not override validPreconditions unless forced
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(),
                new DummyInterpreter());

        // Direct call to protected method via reflection
        try {
            boolean result = (Boolean) BaseModelAction.class
                    .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class, String.class,
                            Attributes.class)
                    .invoke(action, ctx, "any", null);
            assertTrue(result);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
