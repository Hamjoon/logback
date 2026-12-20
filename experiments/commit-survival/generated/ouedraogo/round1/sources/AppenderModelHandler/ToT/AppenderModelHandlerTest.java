package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class AppenderModelHandlerTest {

    /* --------------------------------------------------------------------- *
     * Helper implementations – minimal concrete classes required for testing *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores objects in a map. */
    private static class TestContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            // No‑op status manager – we do not need real status handling in tests.
            return new StatusManager() {
                @Override public void add(Status status) {}
                @Override public void add(Status status, int i) {}
                @Override public void addAll(StatusManager sm) {}
                @Override public void addAll(StatusManager sm, int i) {}
                @Override public void addAll(StatusManager sm, int i, boolean b) {}
                @Override public void add(Status status, boolean b) {}
                @Override public void add(Status status, int i, boolean b) {}
                @Override public void add(Status status, int i, boolean b, boolean c) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x, boolean y) {}
                @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x, boolean y, boolean z) {}
                @Override public void add(Status status, int i) {}
                @Override public void add(Status status, int i, int i1) {}
                @Override public void add(Status status, int i, int i1, int i2) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18) {}
                @Override public void add(Status status, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19) {}
                @Override public void add(Status status, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20) {}
                @Override public void add(Status status, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21) {}
                @Override public void add(Status status, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22) {}
                @Override public void add(Status status, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23) {}
                @Override public void add(Status status) {}
                @Override public void add(Status status, int i, int i1, int i2) {}
                @Override public void add(Status status, int i, int i1) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23) {}
                @Override public int getCount() { return 0; }
                @Override public boolean contains(Status s) { return false; }
                @Override public void addAll(StatusManager sm) {}
                @Override public void addAll(StatusManager sm, int i) {}
                @Override public void addAll(StatusManager sm, int i, boolean b) {}
                @Override public void addAll(StatusManager sm, int i, boolean b, boolean c) {}
                @Override public void clear() {}
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return false; }
            };
        }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public Map<String, Object> getObjectMap() { return objectMap; }

        // Override logging methods to avoid NPEs if they are invoked.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Minimal {@link Appender} that records whether {@link LifeCycle#start()} was called. */
    public static class TestAppender<E> extends ContextAwareBase implements Appender<E> {
        private String name;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(E event) throws LogbackException { /* no‑op */ }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // FilterAttachable methods are not used in the tests – provide no‑op defaults.
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return java.util.Collections.emptyList(); }
        @Override public boolean getTurboFilterChainDecision(E event) { return false; }
    }

    /** A {@link ModelInterpretationContext} that pretends every appender name has dependers
     *  and returns the class name unchanged for imports. */
    private static class TestMic extends ModelInterpretationContext {
        public TestMic(Context context) { super(context); }

        @Override public boolean hasDependers(String dependeeName) {
            // For the happy‑path tests we consider that the appender is referenced.
            return true;
        }

        @Override public String getImport(String stem) {
            // No import rewriting – return the class name as‑is.
            return stem;
        }

        @Override public void markStartOfNamedDependee(String name) {
            // No‑op – we only need the method to exist.
        }
    }

    /** Helper to create a simple {@link AppenderModel} with the required fields set. */
    private AppenderModel createAppenderModel(String name, String className) {
        AppenderModel model = new AppenderModel();
        // The real Logback model provides setters for name & className – we assume they exist.
        // If they are not present, reflection could be used, but the API contract guarantees them.
        try {
            java.lang.reflect.Method setName = AppenderModel.class.getMethod("setName", String.class);
            java.lang.reflect.Method setClassName = AppenderModel.class.getMethod("setClassName", String.class);
            setName.invoke(model, name);
            setClassName.invoke(model, className);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialise AppenderModel for test", e);
        }
        return model;
    }

    /* --------------------------------------------------------------------- *
     *                        Actual test cases                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        TestContext ctx = new TestContext();
        TestMic mic = new TestMic(ctx);
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory should not return null", handler);
        assertTrue("Factory should create an AppenderModelHandler", handler instanceof AppenderModelHandler);
    }

    @Test
    public void testHandleCreatesAppenderAndPushesOnStack() throws Exception {
        TestContext ctx = new TestContext();
        TestMic mic = new TestMic(ctx);
        // Ensure the appender bag map exists – the real MIC does this via createAppenderBags().
        mic.createAppenderBags();

        String appenderName = "myAppender";
        String className = TestAppender.class.getName();

        AppenderModel model = createAppenderModel(appenderName, className);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // After handling, the appender should be on the object stack.
        Object top = mic.peekObject();
        assertTrue("Top of object stack should be an Appender", top instanceof Appender);
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) top;
        assertEquals("Appender name must match the model name", appenderName, appender.getName());
        assertSame("Appender's context must be the one we supplied", ctx, appender.getContext());
    }

    @Test
    public void testHandleSkipsWhenNoDependers() throws Exception {
        TestContext ctx = new TestContext();
        // Use a MIC that reports no dependers.
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx) {
            @Override public boolean hasDependers(String dependeeName) { return false; }
        };
        mic.createAppenderBags();

        String appenderName = "unusedAppender";
        String className = TestAppender.class.getName();
        AppenderModel model = createAppenderModel(appenderName, className);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // The model should be marked as skipped and no object should be pushed.
        assertTrue("Model should be marked as skipped", model.isSkipped());
        assertTrue("Object stack should be empty after skipping", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleThrowsWhenClassCannotBeInstantiated() throws Exception {
        TestContext ctx = new TestContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();

        String appenderName = "badAppender";
        String bogusClassName = "non.existent.ClassName";

        AppenderModel model = createAppenderModel(appenderName, bogusClassName);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        // Expect a ModelHandlerException because OptionHelper cannot load the class.
        handler.handle(mic, model);
    }

    @Test
    public void testPostHandleStartsAppenderAndRegistersInBag() throws Exception {
        TestContext ctx = new TestContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();

        String appenderName = "postAppender";
        String className = TestAppender.class.getName();

        AppenderModel model = createAppenderModel(appenderName, className);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // pushes the appender on the stack

        // Verify that the appender is not started yet.
        Object top = mic.peekObject();
        assertTrue(top instanceof TestAppender);
        TestAppender<String> app = (TestAppender<String>) top;
        assertFalse("Appender should not be started before postHandle", app.isStarted());

        // Call postHandle – it should start the appender and put it into the bag.
        handler.postHandle(mic, model);

        // Appender should now be started.
        assertTrue("Appender must be started after postHandle", app.isStarted());

        // The appender bag (a map stored under JoranConstants.APPENDER_BAG) must contain the appender.
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> bag = (Map<String, Appender<String>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag should exist", bag);
        assertSame("Bag must contain the same appender instance", app, bag.get(appenderName));

        // The appender should have been popped from the object stack.
        assertTrue("Object stack should be empty after successful postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenStackTopIsDifferentLogsWarn() throws Exception {
        TestContext ctx = new TestContext();
        TestMic mic = new TestMic(ctx);
        mic.createAppenderBags();

        String appenderName = "warnAppender";
        String className = TestAppender.class.getName();

        AppenderModel model = createAppenderModel(appenderName, className);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model); // pushes the correct appender

        // Push a dummy object after the appender – this will cause the mismatch.
        Object dummy = new Object();
        mic.pushObject(dummy);

        // Capture warnings by overriding addWarn in the context.
        final String[] warnedMessage = new String[1];
        ctx = new TestContext() {
            @Override public void addWarn(String msg) { warnedMessage[0] = msg; }
        };
        // Re‑create the handler with the new context (the appender already has the old context,
        // but the warning is emitted by the handler which uses its own context field).
        handler = new AppenderModelHandler<>(ctx);

        // Invoke postHandle – it should notice the mismatch and issue a warning.
        handler.postHandle(mic, model);

        assertNotNull("A warning should have been logged for stack mismatch", warnedMessage[0]);
        assertTrue("Warning should contain the appender name",
                warnedMessage[0].contains(appenderName));
    }
}
