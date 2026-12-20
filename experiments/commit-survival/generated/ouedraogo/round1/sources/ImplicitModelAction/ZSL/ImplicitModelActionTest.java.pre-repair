package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelActionTest {

    /**
     * A tiny stub implementation of {@link SaxEventInterpreter}. The real interpreter
     * is not needed for the behaviour we are testing, so an empty implementation is enough.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No methods are required for the current tests.
    }

    /**
     * A stub {@link Context} implementation that records nothing.
     * The {@link ContextAwareBase} methods that we rely on (addWarn / addError)
     * are overridden in {@link TestableImplicitModelAction}, therefore the
     * context can stay completely inert.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public List<ch.qos.logback.core.spi.LifeCycleListener> getLifeCycleListeners() { return null; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return null; }
        @Override public void removeObject(String key) {}
        @Override public void reset() {}
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void registerMBean(Object object, String name) {}
        @Override public void deregisterMBean(Object object) {}
        @Override public void registerShutdownHook(Runnable runnable) {}
    }

    /**
     * Subclass of {@link ImplicitModelAction} that captures warnings and errors
     * emitted via {@link ContextAwareBase#addWarn(String)} and
     * {@link ContextAwareBase#addError(String)}.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        private final List<String> warnings = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), new DummySaxEventInterpreter());
    }

    private Attributes createAttributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        // Action.CLASS_ATTRIBUTE is the name of the "class" attribute used by the action
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    @Test
    public void testBeginCreatesImplicitModelAndPushesToContext() throws ActionException {
        SaxEventInterpretationContext ic = createInterpretationContext();
        TestableImplicitModelAction action = new TestableImplicitModelAction();

        Attributes attrs = createAttributesWithClass("com.example.MyClass");
        action.begin(ic, "myTag", attrs);

        // Verify that the implicit model is now on top of the interpretation context stack
        Model top = ic.peekModel();
        assertTrue("Top model should be an ImplicitModel", top instanceof ImplicitModel);
        ImplicitModel implicit = (ImplicitModel) top;
        assertEquals("myTag", implicit.getTag());
        assertEquals("com.example.MyClass", implicit.getClassName());

        // Verify internal stack size
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) getPrivateField(action, "currentImplicitModelStack");
        assertEquals(1, stack.size());
    }

    @Test
    public void testBodyAddsTextToImplicitModel() throws ActionException {
        SaxEventInterpretationContext ic = createInterpretationContext();
        TestableImplicitModelAction action = new TestableImplicitModelAction();

        Attributes attrs = createAttributesWithClass(null);
        action.begin(ic, "testTag", attrs);
        action.body(ic, "Hello world");

        ImplicitModel implicit = (ImplicitModel) ic.peekModel();
        assertEquals("Hello world", implicit.getBodyText());
    }

    @Test
    public void testEndWithParentAddsSubModel() throws ActionException {
        SaxEventInterpretationContext ic = createInterpretationContext();
        // Push a parent Model first
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        TestableImplicitModelAction action = new TestableImplicitModelAction();

        Attributes attrs = createAttributesWithClass("com.example.Child");
        action.begin(ic, "childTag", attrs);
        action.body(ic, "child body");
        action.end(ic, "childTag");

        // After end, parent should contain the implicit model as a sub‑model
        List<Model> children = parent.getSubModels();
        assertEquals(1, children.size());
        Model child = children.get(0);
        assertTrue(child instanceof ImplicitModel);
        ImplicitModel implicit = (ImplicitModel) child;
        assertEquals("childTag", implicit.getTag());
        assertEquals("child body", implicit.getBodyText());

        // The internal stack must be empty now
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) getPrivateField(action, "currentImplicitModelStack");
        assertTrue(stack.isEmpty());
    }

    @Test
    public void testEndMismatchModelLogsErrorAndKeepsStack() throws ActionException {
        SaxEventInterpretationContext ic = createInterpretationContext();
        TestableImplicitModelAction action = new TestableImplicitModelAction();

        // Normal begin
        Attributes attrs = createAttributesWithClass(null);
        action.begin(ic, "mismatchTag", attrs);

        // Push a different model on top to cause mismatch
        Model other = new Model();
        other.setTag("other");
        ic.pushModel(other);

        // End should detect mismatch
        action.end(ic, "mismatchTag");

        // Verify that an error was recorded
        List<String> errors = action.getErrors();
        assertFalse(errors.isEmpty());
        assertThat(errors.get(0), containsString("does not match"));

        // The implicit model stack must still contain the original model
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) getPrivateField(action, "currentImplicitModelStack");
        assertEquals(1, stack.size());

        // The interpretation context should now have the original implicit model on top
        Model top = ic.peekModel();
        assertTrue(top instanceof ImplicitModel);
        assertEquals("mismatchTag", top.getTag());
    }

    @Test
    public void testEndWithoutParentLogsWarnings() throws ActionException {
        SaxEventInterpretationContext ic = createInterpretationContext();
        TestableImplicitModelAction action = new TestableImplicitModelAction();

        // No parent model is pushed
        Attributes attrs = createAttributesWithClass(null);
        action.begin(ic, "orphanTag", attrs);
        action.end(ic, "orphanTag");

        // Verify that two specific warnings were emitted
        List<String> warnings = action.getWarnings();
        assertEquals(2, warnings.size());
        assertThat(warnings, hasItem(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        assertThat(warnings, hasItem(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));

        // The internal stack must be empty after successful end processing
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) getPrivateField(action, "currentImplicitModelStack");
        assertTrue(stack.isEmpty());
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
