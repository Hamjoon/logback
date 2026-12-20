package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic behaviour.</li>
 *   <li>Normal execution paths (successful attachment).</li>
 *   <li>Edge cases and error handling:
 *       <ul>
 *         <li>Top of the MIC stack is not {@link AppenderAttachable}.</li>
 *         <li>Referenced appender name does not exist in the APPENDER_BAG.</li>
 *         <li>Null or empty {@code ref} attribute.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No external mocking frameworks are used – only tiny concrete test doubles that
 * implement the required library interfaces.
 */
public class AppenderRefModelHandlerTest {

    /* --------------------------------------------------------------
     *  Minimal test doubles for the Logback interfaces
     * ------------------------------------------------------------ */

    /** Simple {@link Context} that stores objects in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The remaining methods are not needed for the tests and are left as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b1) {}
        @Override public void add(Status status, int i, boolean b, boolean b1, String s) {}
        @Override public void add(Status status, int i, boolean b, boolean b1, String s, String s1) {}
    }

    /** Simple {@link Appender} implementation that records its name. */
    private static class SimpleAppender implements Appender<Object>, LifeCycle, ContextAware, FilterAttachable<Object> {
        private String name;
        private Context context;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) {}
        // LifeCycle – no‑op implementations
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        // ContextAware – delegated to the attached context (if any)
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        // FilterAttachable – no‑op
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.Iterator<ch.qos.logback.core.filter.Filter<Object>> iteratorForAppenders() { return Collections.emptyIterator(); }
    }

    /** Simple {@link AppenderAttachable} that stores attached appenders in a list. */
    private static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { attached.add(newAppender); }
        @Override public java.util.Iterator<Appender<Object>> iteratorForAppenders() { return attached.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : attached) {
                if (name.equals(a.getName())) return a;
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return attached.contains(appender); }
        @Override public void detachAndStopAllAppenders() { attached.clear(); }
        @Override public boolean detachAppender(Appender<Object> appender) { return attached.remove(appender); }
        @Override public boolean detachAppender(String name) {
            return attached.removeIf(a -> name.equals(a.getName()));
        }

        /** Helper for assertions in tests. */
        boolean containsAppenderNamed(String name) {
            return getAppender(name) != null;
        }
    }

    /**
     * Testable subclass that captures messages sent via {@code addInfo} and {@code addError}
     * (both defined in {@link ch.qos.logback.core.spi.ContextAwareBase}).
     */
    private static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        final List<String> infoMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        TestableAppenderRefModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    /* --------------------------------------------------------------
     *  Helper methods to build the MIC and models
     * ------------------------------------------------------------ */

    private ModelInterpretationContext buildMicWithContext() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    private AppenderRefModel buildAppenderRefModel(String ref) {
        AppenderRefModel m = new AppenderRefModel();
        m.setRef(ref);
        return m;
    }

    /* --------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------ */

    @Test
    public void testConstructorAndSupportedModelClass() {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(new SimpleContext());
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        Context ctx = new SimpleContext();
        ModelHandlerBase instance = AppenderRefModelHandler.makeInstance(ctx, null);
        assertTrue(instance instanceof AppenderRefModelHandler);
        assertSame(ctx, instance.getContext());
    }

    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable() throws Exception {
        ModelInterpretationContext mic = buildMicWithContext();
        mic.pushObject(new Object()); // not an AppenderAttachable

        AppenderRefModel model = buildAppenderRefModel("any");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertEquals(1, handler.errorMessages.size());
        assertThat(handler.errorMessages.get(0), Matchers.containsString("Could not find an AppenderAttachable"));
    }

    @Test
    public void testHandleWhenAppenderIsMissing() throws Exception {
        ModelInterpretationContext mic = buildMicWithContext();

        // Set up an empty APPENDER_BAG
        Map<String, Appender> appenderBag = new HashMap<>();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Push a valid attachable onto the stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Model refers to a non‑existent appender
        AppenderRefModel model = buildAppenderRefModel("missing-appender");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // No exception – but an error should be recorded
        assertFalse("handler should not be in global error flag (only missing appender)", handler.inError);
        assertEquals(1, handler.errorMessages.size());
        assertThat(handler.errorMessages.get(0), Matchers.containsString("Failed to find appender named [missing-appender]"));
        // No appender attached
        assertFalse(attachable.containsAppenderNamed("missing-appender"));
    }

    @Test
    public void testHandleSuccessAttachesAppender() throws Exception {
        ModelInterpretationContext mic = buildMicWithContext();

        // Create a real appender and put it into the APPENDER_BAG
        SimpleAppender appender = new SimpleAppender("myAppender");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Push a proper attachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Model refers to the existing appender
        AppenderRefModel model = buildAppenderRefModel("myAppender");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // Verify that the appender was attached
        assertTrue(attachable.containsAppenderNamed("myAppender"));

        // Verify that an informational message was logged
        assertEquals(1, handler.infoMessages.size());
        assertThat(handler.infoMessages.get(0), Matchers.containsString("Attaching appender named [myAppender]"));
    }

    @Test
    public void testHandleWhenRefIsNullOrEmpty() throws Exception {
        ModelInterpretationContext mic = buildMicWithContext();

        // APPENDER_BAG with a single entry under a non‑null key
        SimpleAppender appender = new SimpleAppender("someAppender");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("someAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Push a valid attachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Case 1: null ref (subst will return null)
        AppenderRefModel modelNull = buildAppenderRefModel(null);
        TestableAppenderRefModelHandler handlerNull = new TestableAppenderRefModelHandler(mic.getContext());
        handlerNull.handle(mic, modelNull);
        assertEquals(1, handlerNull.errorMessages.size());
        assertThat(handlerNull.errorMessages.get(0), Matchers.containsString("Failed to find appender named [null]"));
        assertFalse(attachable.containsAppenderNamed("null"));

        // Reset state for the next case
        mic.getObjectStack().clear();
        mic.pushObject(attachable);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Case 2: empty string ref
        AppenderRefModel modelEmpty = buildAppenderRefModel("");
        TestableAppenderRefModelHandler handlerEmpty = new TestableAppenderRefModelHandler(mic.getContext());
        handlerEmpty.handle(mic, modelEmpty);
        assertEquals(1, handlerEmpty.errorMessages.size());
        assertThat(handlerEmpty.errorMessages.get(0), Matchers.containsString("Failed to find appender named []"));
        assertFalse(attachable.containsAppenderNamed(""));
    }

    @Test
    public void testAttachRefencedAppendersDirectlyViaReflection() throws Exception {
        // This test demonstrates that the package‑private method works as expected.
        // It uses reflection because the method is not public.

        ModelInterpretationContext mic = buildMicWithContext();

        SimpleAppender appender = new SimpleAppender("directApp");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("directApp", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        AppenderRefModel model = buildAppenderRefModel("directApp");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        // Use reflection to invoke the package‑private method
        java.lang.reflect.Method method = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders",
                        ModelInterpretationContext.class,
                        AppenderRefModel.class,
                        AppenderAttachable.class);
        method.setAccessible(true);
        method.invoke(handler, mic, model, attachable);

        // Verify the attachment and the informational message
        assertTrue(attachable.containsAppenderNamed("directApp"));
        assertEquals(1, handler.infoMessages.size());
        assertThat(handler.infoMessages.get(0), Matchers.containsString("Attaching appender named [directApp]"));
    }
}
