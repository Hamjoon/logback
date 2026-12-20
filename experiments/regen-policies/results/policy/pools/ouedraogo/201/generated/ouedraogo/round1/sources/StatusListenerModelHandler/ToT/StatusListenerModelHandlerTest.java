package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation using a dynamic proxy. */
    private Context createTestContext(final StatusManager statusManager) {
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        String name = method.getName();
                        switch (name) {
                            case "getStatusManager":
                                return statusManager;
                            case "getObject":
                            case "putObject":
                            case "getProperty":
                            case "putProperty":
                                return null;
                            case "getCopyOfPropertyMap":
                                return Collections.emptyMap();
                            case "getName":
                                return "test-context";
                            case "setName":
                            case "register":
                            case "addScheduledFuture":
                            case "setSequenceNumberGenerator":
                            case "addConfigurationEventListener":
                            case "removeConfigurationEventListener":
                            case "fireConfigurationEvent":
                                return null;
                            case "getBirthTime":
                                return 0L;
                            case "getConfigurationLock":
                                return new ReentrantLock();
                            case "getScheduledExecutorService":
                                return Executors.newSingleThreadScheduledExecutor();
                            case "getExecutorService":
                                return Executors.newSingleThreadExecutor();
                            case "getSequenceNumberGenerator":
                                return null;
                            default:
                                // For any method we do not explicitly handle, return null / default.
                                return null;
                        }
                    }
                });
    }

    /** Minimal {@link StatusManager} implementation using a dynamic proxy.
     *  Only the {@code add(StatusListener)} method is required for the tests.
     */
    private StatusManager createTestStatusManager() {
        return (StatusManager) Proxy.newProxyInstance(
                StatusManager.class.getClassLoader(),
                new Class[]{StatusManager.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("add".equals(method.getName())
                                && args != null
                                && args.length == 1
                                && args[0] instanceof StatusListener) {
                            // Simulate a successful addition – return Boolean.TRUE
                            return Boolean.TRUE;
                        }
                        // All other methods are defaulted to no‑op / null.
                        return null;
                    }
                });
    }

    /** A tiny {@link StatusListener} that also implements {@link LifeCycle}
     *  and {@link ch.qos.logback.core.spi.ContextAware}. */
    public static class DummyStatusListener implements StatusListener, LifeCycle, ch.qos.logback.core.spi.ContextAware {

        private boolean started = false;
        private Context context;

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // no‑op for the test
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        public boolean isStartedFlag() {
            return started;
        }
    }

    /** Subclass of {@link StatusListenerModelHandler} that records
     *  calls to {@code addInfo}, {@code addWarn} and {@code addError}
     *  so that the test can assert on the generated messages. */
    private static class RecordingHandler extends StatusListenerModelHandler {
        String lastInfo;
        String lastWarn;
        String lastError;

        public RecordingHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            lastInfo = msg;
        }

        @Override
        public void addWarn(String msg) {
            lastWarn = msg;
        }

        @Override
        public void addError(String msg) {
            lastError = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            lastError = msg + " : " + ex.getMessage();
        }
    }

    /** Helper to set a private field via reflection. */
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to read a private field via reflection. */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleWithEmptyClassName_setsInErrorAndReturns() throws Exception {
        // Arrange
        StatusManager sm = createTestStatusManager();
        Context ctx = createTestContext(sm);
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModel model = new StatusListenerModel();
        // Empty class name -> the model returns null/empty string.
        // The class implements getClassName via ComponentModel; we can set it via reflection.
        setPrivateField(model, "className", "   "); // simulate empty/blank

        // Act
        handler.handle(mic, model);

        // Assert
        // The handler should have recorded an error message.
        assertNotNull("Error message should have been recorded", handler.lastError);
        // Verify that the private flag 'inError' is true.
        assertTrue((Boolean) getPrivateField(handler, "inError"));
        // postHandle should return early and not modify the object stack.
        int stackSizeBefore = mic.getObjectStack().size();
        handler.postHandle(mic, model);
        int stackSizeAfter = mic.getObjectStack().size();
        assertEquals(stackSizeBefore, stackSizeAfter);
    }

    @Test
    public void testHandleWithValidListener_addsListenerAndStartsIt() throws Exception {
        // Arrange
        StatusManager sm = createTestStatusManager();
        Context ctx = createTestContext(sm);
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModel model = new StatusListenerModel();

        // Set a fully‑qualified class name that points to our DummyStatusListener.
        setPrivateField(model, "className", DummyStatusListener.class.getName());

        // Act
        handler.handle(mic, model);

        // Verify internal state after handle()
        assertFalse((Boolean) getPrivateField(handler, "inError"));
        assertNotNull(getPrivateField(handler, "statusListener"));
        assertEquals(Boolean.TRUE, getPrivateField(handler, "effectivelyAdded"));
        assertNotNull(handler.lastInfo);
        assertTrue(handler.lastInfo.contains("Added status listener"));

        // The listener should now be on top of the MIC object stack.
        assertEquals(getPrivateField(handler, "statusListener"), mic.peekObject());

        // Act – postHandle()
        handler.postHandle(mic, model);

        // The dummy listener implements LifeCycle; its start() should have been called.
        DummyStatusListener listener = (DummyStatusListener) getPrivateField(handler, "statusListener");
        assertTrue("LifeCycle.start() should have been invoked", listener.isStartedFlag());

        // The listener must have been popped from the stack.
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWithMismatchedStackObject_logsWarning() throws Exception {
        // Arrange
        StatusManager sm = createTestStatusManager();
        Context ctx = createTestContext(sm);
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModel model = new StatusListenerModel();

        // Provide a valid listener class name.
        setPrivateField(model, "className", DummyStatusListener.class.getName());

        // Normal handle – listener gets pushed.
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // Push a different object to corrupt the stack top.
        mic.pushObject(new Object());

        // Act
        handler.postHandle(mic, model);

        // Assert – a warning should have been recorded.
        assertNotNull("A warning about stack mismatch should be recorded", handler.lastWarn);
        assertTrue(handler.lastWarn.contains("The object at the of the stack is not the statusListener"));
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleWithNonExistentClass_throwsModelHandlerException() throws Exception {
        // Arrange
        StatusManager sm = createTestStatusManager();
        Context ctx = createTestContext(sm);
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModel model = new StatusListenerModel();

        // Use a class name that cannot be loaded.
        setPrivateField(model, "className", "non.existent.FooBar");

        // Act – expect ModelHandlerException
        handler.handle(mic, model);
    }
}
