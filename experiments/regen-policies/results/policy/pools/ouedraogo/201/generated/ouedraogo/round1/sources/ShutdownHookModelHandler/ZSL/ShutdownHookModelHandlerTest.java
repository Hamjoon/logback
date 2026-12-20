package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ShutdownHookModelHandlerTest {

    /**
     * Simple concrete {@link ShutdownHookBase} implementation used for the
     * “custom class name” test case.
     */
    public static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // no‑op
        }
    }

    /** Helper to create a fresh handler together with a fresh MIC and Context. */
    private static class TestSetup {
        final ContextBase context = new ContextBase();
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
        final ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        /** Returns the private {@code hook} field via reflection. */
        ShutdownHookBase getHook() throws Exception {
            Field f = ShutdownHookModelHandler.class.getDeclaredField("hook");
            f.setAccessible(true);
            return (ShutdownHookBase) f.get(handler);
        }

        /** Returns the private {@code inError} flag via reflection. */
        boolean isInError() throws Exception {
            Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
            f.setAccessible(true);
            return (boolean) f.get(handler);
        }

        /** Returns all recorded {@link Status} objects from the context's {@link StatusManager}. */
        List<Status> getStatuses() {
            StatusManager sm = context.getStatusManager();
            // StatusManager in Logback provides a getCopyOfStatusList() method.
            return sm.getCopyOfStatusList();
        }
    }

    /** Utility to set the (private) className attribute of a {@link ShutdownHookModel}. */
    private void setModelClassName(ShutdownHookModel model, String className) throws Exception {
        // ShutdownHookModel (via ComponentModel) stores the class name in a field called "className".
        // Use reflection to set it, because the public API for this test is not exposed.
        Field f = model.getClass().getSuperclass().getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, className);
    }

    @Test
    public void testHandleWithDefaultClassName() throws Exception {
        TestSetup ts = new TestSetup();

        // model without a className -> default should be used
        ShutdownHookModel model = new ShutdownHookModel();

        ts.handler.handle(ts.mic, model);

        // the hook must be an instance of DefaultShutdownHook
        ShutdownHookBase hook = ts.getHook();
        assertNotNull("hook must be created", hook);
        assertTrue("hook should be DefaultShutdownHook", hook instanceof DefaultShutdownHook);

        // the hook must be on top of the MIC object stack
        assertSame("hook must be pushed onto the stack", hook, ts.mic.peekObject());

        // there must be an INFO status mentioning the assumed class name
        boolean foundInfo = ts.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.INFO &&
                        s.getMessage().contains("Assuming className [" + DefaultShutdownHook.class.getName() + "]"));
        assertTrue("expected INFO about default className", foundInfo);
    }

    @Test
    public void testHandleWithOldClassNameRenamed() throws Exception {
        TestSetup ts = new TestSetup();

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        ts.handler.handle(ts.mic, model);

        // hook should still be a DefaultShutdownHook (old name is mapped)
        ShutdownHookBase hook = ts.getHook();
        assertNotNull(hook);
        assertTrue(hook instanceof DefaultShutdownHook);

        // verify that a WARN status containing the rename warning was recorded
        boolean foundWarn = ts.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains(ShutdownHookModelHandler.RENAME_WARNING));
        assertTrue("expected WARN about rename", foundWarn);
    }

    @Test
    public void testHandleWithCustomClassName() throws Exception {
        TestSetup ts = new TestSetup();

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, TestShutdownHook.class.getName());

        ts.handler.handle(ts.mic, model);

        ShutdownHookBase hook = ts.getHook();
        assertNotNull("hook must be created", hook);
        assertTrue("hook should be instance of TestShutdownHook", hook instanceof TestShutdownHook);

        // the custom hook must be on the stack
        assertSame("custom hook on stack", hook, ts.mic.peekObject());
    }

    @Test
    public void testHandleWithInvalidClassName() throws Exception {
        TestSetup ts = new TestSetup();

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, "non.existent.ClassName");

        ts.handler.handle(ts.mic, model);

        // inError flag must be true
        assertTrue("handler should be in error state", ts.isInError());

        // no object should have been pushed onto the stack
        assertTrue("object stack must be empty after error", ts.mic.isObjectStackEmpty());

        // an ERROR status must be present
        boolean foundError = ts.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                        s.getMessage().contains("Could not create a shutdown hook"));
        assertTrue("expected ERROR status", foundError);
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        TestSetup ts = new TestSetup();

        // Force error condition directly
        Field errField = ShutdownHookModelHandler.class.getDeclaredField("inError");
        errField.setAccessible(true);
        errField.setBoolean(ts.handler, true);

        // Call postHandle – should return early and not modify the stack
        ts.handler.postHandle(ts.mic, new ShutdownHookModel());

        assertTrue("object stack must stay empty", ts.mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWithMismatchedObjectLogsWarning() throws Exception {
        TestSetup ts = new TestSetup();

        // Normal handling to push a valid hook
        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, TestShutdownHook.class.getName());
        ts.handler.handle(ts.mic, model);
        assertFalse(ts.mic.isObjectStackEmpty());

        // Push a different object on top of the stack to simulate mismatch
        Object other = new Object();
        ts.mic.pushObject(other);

        // Now invoke postHandle – it should detect the mismatch and log a WARN
        ts.handler.postHandle(ts.mic, model);

        boolean foundWarn = ts.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("The object on the top the of the stack is not the hook object"));
        assertTrue("expected WARN about mismatched object", foundWarn);

        // The original hook should still be present beneath the mismatched object
        assertSame("hook should still be second element", ts.getHook(), ts.mic.getObjectStack().get(1));
    }

    @Test
    public void testSuccessfulPostHandleAddsHookAndPopsStack() throws Exception {
        TestSetup ts = new TestSetup();

        // Normal handling – push a hook
        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, TestShutdownHook.class.getName());
        ts.handler.handle(ts.mic, model);
        ShutdownHookBase hook = ts.getHook();
        assertSame("hook must be on top before postHandle", hook, ts.mic.peekObject());

        // Invoke postHandle – should add the hook to the context and pop it
        ts.handler.postHandle(ts.mic, model);

        // Stack must be empty now
        assertTrue("object stack must be empty after successful postHandle", ts.mic.isObjectStackEmpty());

        // Verify that the hook was registered in the Context via ContextUtil.
        // ContextUtil stores the hook under the key CoreConstants.SHUTDOWN_HOOK_THREAD.
        Object stored = ts.context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertSame("hook should be registered in the context", hook, stored);
    }
}
