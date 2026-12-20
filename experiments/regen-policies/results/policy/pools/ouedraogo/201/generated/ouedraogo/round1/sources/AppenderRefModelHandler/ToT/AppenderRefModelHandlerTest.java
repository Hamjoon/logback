package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>error handling when the object on top of the MIC stack is not an {@code AppenderAttachable}</li>
 *   <li>successful attachment of a referenced appender</li>
 *   <li>the situation where the referenced appender cannot be found</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are created with
 * dynamic proxies or simple concrete implementations that belong to the allowed API
 * (only classes/interfaces listed in the specification are referenced).
 */
public class AppenderRefModelHandlerTest {

    /** Simple {@link Context} proxy that returns a {@link StatusManager} proxy. */
    private static Context createContextProxy(final StatusRecorder statusRecorder) {
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class<?>[]{Context.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if ("getStatusManager".equals(method.getName())) {
                            return statusRecorder;
                        }
                        // All other methods return null / default primitive values.
                        Class<?> returnType = method.getReturnType();
                        if (returnType.isPrimitive()) {
                            if (returnType == boolean.class) return false;
                            if (returnType == int.class) return 0;
                            if (returnType == long.class) return 0L;
                            if (returnType == float.class) return 0f;
                            if (returnType == double.class) return 0d;
                            if (returnType == char.class) return '\0';
                            if (returnType == byte.class) return (byte) 0;
                            if (returnType == short.class) return (short) 0;
                        }
                        return null;
                    }
                });
    }

    /** Proxy for {@link StatusManager} that records the last error message. */
    private static class StatusRecorder implements StatusManager {
        private String lastErrorMessage = null;

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        // The real StatusManager interface has many methods; we implement only the ones
        // that are invoked by {@link ContextAwareBase#addError(String)}.
        @Override
        public void add(Status status) {
            // Not used in our tests.
        }

        @Override
        public void addInfo(String msg) {
            // Not needed for the tests.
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
            this.lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
        }

        // All other methods from the actual interface are left with empty bodies.
        // They are not required for the behaviour we verify.
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, int severity) {}
        @Override public void add(Status status, int severity, int origin) {}
        @Override public void add(Status status, int severity, int origin, int level) {}
        @Override public void add(Status status, int severity, int origin, int level, String msg) {}
        @Override public void add(Status status, int severity, int origin, int level, String msg, Throwable ex) {}
        @Override public void add(Status status, int severity, int origin, int level, String msg, Throwable ex, boolean addToList) {}
        @Override public void add(Status status, int severity, int origin, int level, String msg, Throwable ex, boolean addToList, boolean filter) {}
        @Override public void add(Status status, int severity, int origin, int level, String msg, Throwable ex, boolean addToList, boolean filter, boolean reset) {}
        @Override public boolean isErrorFree() { return false; }
        @Override public boolean isWarnOrHigher() { return false; }
        @Override public boolean isInfoOrHigher() { return false; }
        @Override public boolean isDebugEnabled() { return false; }
        @Override public void detach(StatusListener listener) {}
        @Override public void detachAndStopAllListeners() {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void addListener(StatusListener listener, int level) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd, boolean resetRemove) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd, boolean resetRemove, boolean reset) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd, boolean resetRemove, boolean reset, boolean add) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd, boolean resetRemove, boolean reset, boolean add, boolean remove) {}
        @Override public void addListener(StatusListener listener, int level, boolean filter, boolean reset, boolean resetOrigin, int maxSize, boolean order, boolean source, boolean resetSource, boolean resetLevel, boolean resetFilter, boolean resetReset, boolean resetAdd, boolean resetRemove, boolean reset, boolean add, boolean remove, boolean clear) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, int j) {}
        @Override public void add(Status status, int i, int j, int k) {}
        @Override public void add(Status status, int i, int j, int k, String s) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19) {}
        @Override public void add(Status status, int i, int j, int k, String s, Throwable throwable, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20) {}
    }

    /** Proxy for {@link AppenderAttachable} that records the appender passed to {@code addAppender}. */
    @SuppressWarnings("unchecked")
    private static AppenderAttachable<Appender<?>> createAppenderAttachableProxy(final Recorder<Appender<?>> recorder) {
        return (AppenderAttachable<Appender<?>>) Proxy.newProxyInstance(
                AppenderAttachable.class.getClassLoader(),
                new Class<?>[]{AppenderAttachable.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if ("addAppender".equals(method.getName()) && args != null && args.length == 1) {
                            recorder.record((Appender<?>) args[0]);
                            return null;
                        }
                        // For the other methods we return sensible defaults.
                        Class<?> returnType = method.getReturnType();
                        if (returnType == boolean.class) return false;
                        if (returnType == Iterator.class) return java.util.Collections.emptyIterator();
                        if (returnType == Appender.class) return null;
                        return null;
                    }
                });
    }

    /** Simple holder used by the proxy to remember the Appender that was added. */
    private static class Recorder<T> {
        private T value = null;
        void record(T v) { this.value = v; }
        T get() { return value; }
    }

    /** Proxy for {@link Appender} – only {@code getName} is required for debugging. */
    @SuppressWarnings("unchecked")
    private static Appender<Object> createAppenderProxy(final String name) {
        return (Appender<Object>) Proxy.newProxyInstance(
                Appender.class.getClassLoader(),
                new Class<?>[]{Appender.class},
                (proxy, method, args) -> {
                    if ("getName".equals(method.getName())) {
                        return name;
                    }
                    // All other methods return defaults / do nothing.
                    Class<?> rt = method.getReturnType();
                    if (rt.isPrimitive()) {
                        if (rt == boolean.class) return false;
                        if (rt == int.class) return 0;
                        if (rt == long.class) return 0L;
                        if (rt == float.class) return 0f;
                        if (rt == double.class) return 0d;
                        if (rt == char.class) return '\0';
                        if (rt == byte.class) return (byte) 0;
                        if (rt == short.class) return (short) 0;
                    }
                    return null;
                });
    }

    /** Helper to build a fresh {@link ModelInterpretationContext} with a clean object map. */
    private static ModelInterpretationContext freshMic(StatusRecorder statusRecorder) {
        Context ctx = createContextProxy(statusRecorder);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Ensure the internal object map exists.
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());
        return mic;
    }

    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable_setsInErrorFlag() throws Exception {
        // Arrange
        StatusRecorder statusRecorder = new StatusRecorder();
        ModelInterpretationContext mic = freshMic(statusRecorder);
        // Push a plain Object (not an AppenderAttachable) onto the stack.
        mic.pushObject(new Object());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        // Act
        handler.handle(mic, model);

        // Assert
        assertTrue("Handler should have set inError to true when stack top is not AppenderAttachable",
                handler.inError);
        assertNotNull("An error message should have been recorded", statusRecorder.getLastErrorMessage());
        assertTrue("Error message should mention 'Could not find an AppenderAttachable'",
                statusRecorder.getLastErrorMessage().contains("Could not find an AppenderAttachable"));
    }

    @Test
    public void testHandleSuccessfullyAttachesAppender() throws Exception {
        // Arrange
        StatusRecorder statusRecorder = new StatusRecorder();
        ModelInterpretationContext mic = freshMic(statusRecorder);

        // Create a recorder to capture the appender that gets added.
        Recorder<Appender<?>> appenderRecorder = new Recorder<>();

        // Build a proxy AppenderAttachable and push it on the stack.
        AppenderAttachable<Appender<?>> attachableProxy = createAppenderAttachableProxy(appenderRecorder);
        mic.pushObject(attachableProxy);

        // Prepare the appender bag with a concrete appender proxy.
        String appenderName = "myAppender";
        Appender<Object> appenderProxy = createAppenderProxy(appenderName);
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        appenderBag.put(appenderName, appenderProxy);

        // Model referencing the above appender.
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(appenderName);

        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        // Act
        handler.handle(mic, model);

        // Assert
        assertFalse("inError flag must stay false on successful handling", handler.inError);
        assertSame("The attachable should have received the correct appender",
                appenderProxy, appenderRecorder.get());
        // No error should have been recorded.
        assertNull("No error message should be recorded on success", statusRecorder.getLastErrorMessage());
    }

    @Test
    public void testAttachRefencedAppendersWhenAppenderMissingDoesNotAddAppenderAndLogsError()
            throws Exception {
        // Arrange
        StatusRecorder statusRecorder = new StatusRecorder();
        ModelInterpretationContext mic = freshMic(statusRecorder);

        // Recorder for the attachable – should stay null because no appender is found.
        Recorder<Appender<?>> appenderRecorder = new Recorder<>();
        AppenderAttachable<Appender<?>> attachableProxy = createAppenderAttachableProxy(appenderRecorder);
        // No need to push onto stack because we invoke the package‑private method directly.

        // The appender bag is empty (no entry for "missingAppender").
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        // Use reflection to access the package‑private method.
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders",
                        ModelInterpretationContext.class,
                        AppenderRefModel.class,
                        AppenderAttachable.class);
        m.setAccessible(true);

        // Act
        m.invoke(handler, mic, model, attachableProxy);

        // Assert
        assertNull("No appender should have been added because it is missing",
                appenderRecorder.get());
        assertNotNull("An error message must be recorded for missing appender", statusRecorder.getLastErrorMessage());
        assertTrue("Error message should contain the missing appender name",
                statusRecorder.getLastErrorMessage().contains("missingAppender"));
    }
}
