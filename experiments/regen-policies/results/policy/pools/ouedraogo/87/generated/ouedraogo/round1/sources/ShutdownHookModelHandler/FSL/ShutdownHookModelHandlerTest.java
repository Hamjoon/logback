package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookModelHandlerTest {

    /**
     * Helper model that lets us control the value returned by {@code getClassName()}.
     */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private final String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /**
     * A simple {@link ShutdownHookBase} implementation used for the
     * “custom class name” test case.
     */
    public static class MyShutdownHook extends ShutdownHookBase {
        public MyShutdownHook() {
            // no‑op
        }

        @Override
        public void run() {
            // no‑op
        }
    }

    /**
     * Utility to read the private {@code inError} flag from the handler.
     */
    private static boolean getInErrorFlag(ShutdownHookModelHandler handler) throws Exception {
        Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /**
     * Utility to read the private {@code hook} field from the handler.
     */
    private static ShutdownHookBase getHookField(ShutdownHookModelHandler handler) throws Exception {
        Field f = ShutdownHookModelHandler.class.getDeclaredField("hook");
        f.setAccessible(true);
        return (ShutdownHookBase) f.get(handler);
    }

    @Test
    public void testMakeInstanceAndSupportedModelClass() {
        Context ctx = null; // a real Context is not required for this test
        ShutdownHookModelHandler handler = (ShutdownHookModelHandler) ShutdownHookModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertEquals(ShutdownHookModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithEmptyClassNameUsesDefaultHook() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // className == null → default hook should be instantiated
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue("Top of the object stack should be a DefaultShutdownHook", top instanceof DefaultShutdownHook);
        assertTrue(getInErrorFlag(handler) == false);
        assertSame(top, getHookField(handler));
    }

    @Test
    public void testHandleWithOldClassNameTriggersRenameWarning() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue("Old class name should be mapped to DefaultShutdownHook", top instanceof DefaultShutdownHook);
        assertFalse("Handler must not be in error state", getInErrorFlag(handler));
    }

    @Test
    public void testHandleWithCustomHookClass() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Fully‑qualified name of the test hook defined above
        String customClassName = MyShutdownHook.class.getName();
        TestShutdownHookModel model = new TestShutdownHookModel(customClassName);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue("Custom hook class should be instantiated", top instanceof MyShutdownHook);
        assertFalse("Handler must not be in error state", getInErrorFlag(handler));
    }

    @Test
    public void testHandleWithInvalidClassSetsErrorFlag() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // A class that does not exist – OptionHelper will throw DynamicClassLoadingException
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.FooBar");
        handler.handle(mic, model);

        assertTrue("Handler should be in error state after failed instantiation", getInErrorFlag(handler));
        assertTrue("No object should be pushed onto the stack when instantiation fails", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleSuccessPopsHook() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Use the default hook so that handle succeeds
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse("Object stack must contain the hook after handle()", mic.isObjectStackEmpty());

        // postHandle should register the hook and pop it
        handler.postHandle(mic, model);
        assertTrue("Object stack must be empty after successful postHandle()", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenTopIsNotHookEmitsWarningAndLeavesStackUntouched() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Normal handling – a hook is pushed
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        Object hook = mic.peekObject();
        assertTrue(hook instanceof DefaultShutdownHook);

        // Push a different object on top of the stack
        Object dummy = new Object();
        mic.pushObject(dummy);
        assertSame("Top of stack should now be the dummy object", dummy, mic.peekObject());

        // postHandle should notice the mismatch and *not* pop anything
        handler.postHandle(mic, model);
        assertSame("Top of stack must still be the dummy object after warning", dummy, mic.peekObject());
        assertEquals("Stack size should be 2 (hook + dummy)", 2, mic.getObjectStack().size());
    }

    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        Context ctx = null;
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Force an error condition
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.FooBar");
        handler.handle(mic, model);
        assertTrue(getInErrorFlag(handler));

        // Stack is empty at this point; postHandle must simply return
        handler.postHandle(mic, model);
        assertTrue("Stack must remain empty when handler is in error", mic.isObjectStackEmpty());
    }
}
