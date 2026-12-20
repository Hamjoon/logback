package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Stack;

/**
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests use lightweight concrete implementations of the Logback
 * SPI interfaces (Context, Appender, etc.) that are defined inside this
 * test class.  This complies with the requirement to avoid mocking
 * library classes while still exercising the real logic of
 * {@code AppenderModelHandler}.
 */
public class AppenderModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal no‑op {@link StatusManager} implementation required by the
     *  {@link Context} contract.
     * -------------------------------------------------------------------- */
    static class NoOpStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public void reset() {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(); }
    }

    /** --------------------------------------------------------------------
     *  Very small {@link Context} implementation.  Only the methods used
     *  by the code under test are actually required.
     * -------------------------------------------------------------------- */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final StatusManager statusManager = new NoOpStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator generator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent event) {}
    }

    /** --------------------------------------------------------------------
     *  Simple {@link Appender} implementation that also implements
     *  {@link LifeCycle} and {@link FilterAttachable}.  All methods are
     *  no‑ops except for {@code start()} which flips a flag that the
     *  test can assert on.
     * -------------------------------------------------------------------- */
    static class SimpleAppender<E> extends ContextAwareBase implements
            Appender<E>, LifeCycle, AppenderAttachable<E>, FilterAttachable<E> {

        private String name;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(E event) throws LogbackException {}

        // ----- FilterAttachable (no‑op) ------------------------------------
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.Iterator<ch.qos.logback.core.filter.Filter<E>> iteratorForAppenders() { return null; }
        @Override public void addAppender(Appender<E> newAppender) {}
        @Override public java.util.Iterator<Appender<E>> iteratorForAppenders() { return null; }
        @Override public Appender<E> getAppender(String name) { return null; }
        @Override public boolean isAttached(Appender<E> appender) { return false; }
        @Override public void detachAndStopAllAppenders() {}
        @Override public boolean detachAppender(Appender<E> appender) { return false; }
        @Override public boolean detachAppender(String name) { return false; }
    }

    /** --------------------------------------------------------------------
     *  Test‑specific {@link ModelInterpretationContext} that allows us to
     *  control the behaviour of {@code hasDependers()} and to capture
     *  calls to {@code markStartOfNamedDependee()}.
     * -------------------------------------------------------------------- */
    static class TestMic extends ModelInterpretationContext {
        private final boolean dependersPresent;
        private final Map<String, Boolean> startedDependees = new HashMap<>();

        public TestMic(Context context, boolean dependersPresent) {
            super(context);
            this.dependersPresent = dependersPresent;
        }

        @Override public boolean hasDependers(String dependeeName) {
            return dependersPresent;
        }

        @Override public void markStartOfNamedDependee(String name) {
            startedDependees.put(name, true);
        }

        public boolean isDependeeStarted(String name) {
            return startedDependees.getOrDefault(name, false);
        }
    }

    /** --------------------------------------------------------------------
     *  A tiny concrete subclass of {@link AppenderModel} exposing the
     *  setters required for the test.
     * -------------------------------------------------------------------- */
    static class TestAppenderModel extends AppenderModel {
        private String name;
        private String className;

        public TestAppenderModel(String name, String className) {
            this.name = name;
            this.className = className;
        }

        @Override public String getName() { return name; }
        @Override public String getClassName() { return className; }
    }

    /** --------------------------------------------------------------------
     *  1. Normal successful handling.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleAndPostHandleSuccessful() throws Exception {
        // ----- arrange ----------------------------------------------------
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);          // dependers are present
        mic.createAppenderBags();                         // creates the APPENDER_BAG map

        // import map: logical name -> fully qualified class name
        String logicalClassName = "mySimpleAppender";
        mic.addImport(logicalClassName, SimpleAppender.class.getName());

        // model describing the appender
        String appenderName = "myAppender";
        TestAppenderModel model = new TestAppenderModel(appenderName, logicalClassName);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);

        // ----- act --------------------------------------------------------
        handler.handle(mic, model);        // should instantiate and push appender
        handler.postHandle(mic, model);    // should start and register the appender

        // ----- assert -----------------------------------------------------
        // 1) the appender should be stored in the APPENDER_BAG
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> bag = (Map<String, Appender<String>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag must exist", bag);
        assertTrue("Bag must contain the appender", bag.containsKey(appenderName));

        Appender<String> storedAppender = bag.get(appenderName);
        assertTrue("Stored appender must be a SimpleAppender", storedAppender instanceof SimpleAppender);
        SimpleAppender<String> simpleAppender = (SimpleAppender<String>) storedAppender;
        assertTrue("Appender.start() must have been called", simpleAppender.isStarted());

        // 2) the dependant name must have been marked as started
        assertTrue("Dependee should be marked as started", mic.isDependeeStarted(appenderName));

        // 3) the object stack must be empty (appender popped)
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  2. Appender is skipped because there is no dependant.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleSkippedWhenNoDepender() throws Exception {
        // ----- arrange ----------------------------------------------------
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, false); // no dependers
        mic.createAppenderBags();

        String logicalClassName = "mySimpleAppender";
        mic.addImport(logicalClassName, SimpleAppender.class.getName());

        String appenderName = "unusedAppender";
        TestAppenderModel model = new TestAppenderModel(appenderName, logicalClassName);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);

        // ----- act --------------------------------------------------------
        handler.handle(mic, model);
        // postHandle should be a no‑op because the handler marked the model as skipped
        handler.postHandle(mic, model);

        // ----- assert -----------------------------------------------------
        // Model should be marked as skipped
        assertTrue("Model must be marked as skipped", model.isSkipped());

        // No appender should have been created or placed in the bag
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> bag = (Map<String, Appender<String>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must be empty when skipped", bag.isEmpty());

        // Object stack must stay empty
        assertTrue("Object stack must be empty", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  3. Instantiation failure leads to ModelHandlerException.
     * -------------------------------------------------------------------- */
    @Test(expected = ModelHandlerException.class)
    public void testHandleInstantiationFailureThrowsException() throws Exception {
        // ----- arrange ----------------------------------------------------
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();

        // Import a non‑existent class name
        String bogusClass = "non.existent.FooBarAppender";
        mic.addImport("bogus", bogusClass);

        TestAppenderModel model = new TestAppenderModel("badAppender", "bogus");

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(context);

        // ----- act --------------------------------------------------------
        // This should throw ModelHandlerException because OptionHelper cannot
        // load the bogus class.
        handler.handle(mic, model);
    }
}
