package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /**
     * Minimal {@link Context} implementation – the real Logback library provides
     * {@code ContextBase} but it is not part of the public API listed in the
     * prompt, therefore we supply a tiny stub that satisfies the interface.
     */
    private static class SimpleContext implements Context {
        @Override public void setName(String name) {}
        @Override public String getName() { return "simple"; }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(ch.qos.logback.core.spi.ContextAware component) {}
        @Override public void deregister(ch.qos.logback.core.spi.ContextAware component) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContextName(String contextName) {}
        @Override public String getContextName() { return "simple"; }
        @Override public void reset() {}
    }

    /**
     * Minimal {@link SaxEventInterpreter} stub – the interpreter is never used
     * inside the tested methods, therefore an empty implementation is sufficient.
     */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        // SaxEventInterpreter has a protected constructor; we expose a public one.
        public DummySaxEventInterpreter() { super(null); }
    }

    /**
     * Concrete implementation of {@link BaseModelAction} used for testing.
     * It records calls to {@code addWarn} so that we can assert warning messages
     * emitted by the {@code end()} method.
     */
    private static class TestAction extends BaseModelAction {

        private final List<String> warnings = new ArrayList<>();

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            // The Model class has a public no‑arg constructor.
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            // By default delegate to super – tests can subclass this class to change behaviour.
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    private SaxEventInterpretationContext ctx;
    private SimpleContext simpleContext;

    @Before
    public void setUp() {
        simpleContext = new SimpleContext();
        ctx = new SaxEventInterpretationContext(simpleContext, new DummySaxEventInterpreter());
    }

    @Test
    public void testBeginWithValidPreconditionsCreatesModelAndPushesIt() throws Exception {
        TestAction action = new TestAction();

        // No model on the stack yet – parentModel should stay null.
        assertTrue(ctx.isModelStackEmpty());

        action.begin(ctx, "testTag", null);

        // After begin, a model must be on the stack.
        assertFalse(ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertEquals("testTag", top.getTag());

        // line number is set by Action.getLineNumber – we only assert that it is non‑negative.
        assertTrue(top.getLineNumber() >= 0);

        // parentModel must be null because the stack was empty before begin().
        // (We cannot access the protected field directly, but we can verify that no
        //  sub‑model was added to a parent after end()).
        action.end(ctx, "testTag"); // should not pop because parentModel is null
        assertFalse(ctx.isModelStackEmpty()); // still present
    }

    @Test
    public void testBeginWhenPreconditionsFailSetsInErrorAndLeavesStackUntouched() throws Exception {
        // Subclass that forces preconditions to fail.
        TestAction action = new TestAction() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                  String name,
                                                  org.xml.sax.Attributes attributes) {
                return false;
            }
        };

        // Push a dummy model to be sure the stack is not empty before begin().
        Model dummy = new Model();
        dummy.setTag("dummy");
        ctx.pushModel(dummy);
        int stackSizeBefore = ctx.getCopyOfModelStack().size();

        action.begin(ctx, "anyTag", null);

        // inError flag becomes true – we infer this because currentModel stays null.
        // No new model should have been pushed.
        assertEquals(stackSizeBefore, ctx.getCopyOfModelStack().size());

        // end() should be a no‑op when inError is true.
        action.end(ctx, "anyTag");
        assertEquals(stackSizeBefore, ctx.getCopyOfModelStack().size());
    }

    @Test
    public void testBodyAddsTextToCurrentModel() throws Exception {
        TestAction action = new TestAction();
        action.begin(ctx, "msg", null);
        String body = "Hello World";

        action.body(ctx, body);

        Model model = ctx.peekModel();
        assertEquals(body, model.getBodyText());
    }

    @Test(expected = ActionException.class)
    public void testBodyThrowsWhenCurrentModelIsNull() throws Exception {
        TestAction action = new TestAction();

        // Directly call body without a preceding successful begin().
        action.body(ctx, "should fail");
    }

    @Test
    public void testEndAddsSubModelToParentWhenParentExists() throws Exception {
        // Prepare a parent model and push it first.
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);
        assertEquals(parent, ctx.peekModel());

        // Action will create its own currentModel.
        TestAction action = new TestAction();
        action.begin(ctx, "child", null);
        Model child = ctx.peekModel();

        // End should attach child to parent and pop child from the stack.
        action.end(ctx, "child");

        // After end, the top of the stack must be the original parent.
        assertEquals(parent, ctx.peekModel());

        // Parent must contain the child as a sub‑model.
        assertTrue(parent.getSubModels().contains(child));
    }

    @Test
    public void testEndLogsWarningWhenStackTopDiffersFromCurrentModel() throws Exception {
        TestAction action = new TestAction();

        // Begin creates a model and pushes it.
        action.begin(ctx, "orig", null);
        Model original = ctx.peekModel();

        // Manipulate the stack: push another model so that peek() no longer returns the original.
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other);

        // End should notice the mismatch and invoke addWarn twice (as per implementation).
        action.end(ctx, "orig");

        List<String> warnings = action.getWarnings();
        assertEquals(2, warnings.size());
        assertThat(warnings.get(0), org.hamcrest.Matchers.containsString("The object " + other + "]"));
        assertThat(warnings.get(1), org.hamcrest.Matchers.containsString("This is wholly unexpected."));
    }

    @Test
    public void testEndDoesNothingWhenInErrorFlagIsSet() throws Exception {
        // Force inError via failing preconditions.
        TestAction action = new TestAction() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                  String name,
                                                  org.xml.sax.Attributes attributes) {
                return false;
            }
        };

        // Push a model to have something on the stack.
        Model existing = new Model();
        existing.setTag("existing");
        ctx.pushModel(existing);
        int sizeBefore = ctx.getCopyOfModelStack().size();

        // begin will set inError and not push a new model.
        action.begin(ctx, "any", null);
        action.end(ctx, "any");

        // Stack must be unchanged.
        assertEquals(sizeBefore, ctx.getCopyOfModelStack().size());
        assertEquals(existing, ctx.peekModel());
    }
}
