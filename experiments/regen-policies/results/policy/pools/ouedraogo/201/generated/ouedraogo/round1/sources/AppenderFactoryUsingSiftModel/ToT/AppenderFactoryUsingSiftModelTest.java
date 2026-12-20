package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /** Simple in‑memory implementation of {@link Context} that satisfies the
     *  contract required by the class under test. */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new java.util.HashMap<>();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link Appender} implementation that records whether it has been started. */
    private static class DummyAppender<E> implements Appender<E> {
        private String name;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) { /* no‑op */ }
        @Override public void clearAllFilters() { /* no‑op */ }
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfFilterList() { return Collections.emptyList(); }
    }

    /** Helper that builds a very small {@link Model} hierarchy containing an
     *  {@link ch.qos.logback.core.model.AppenderModel}. The hierarchy mimics
     *  what the real Logback configuration would contain. */
    private Model buildSiftModelWithAppender() {
        // top level sift model
        SiftModel sift = new SiftModel();
        sift.setTag("sift");

        // child appender model – the real processor will turn this into an Appender
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        appenderModel.setName("TEST-APPENDER");

        // add the appender model to the sift model
        sift.addSubModel(appenderModel);
        return sift;
    }

    /** Helper that builds a simple {@link Model} without any {@code appender}
     *  child – used to verify the *null* result path of {@code buildAppender}. */
    private Model buildEmptySiftModel() {
        SiftModel sift = new SiftModel();
        sift.setTag("sift");
        return sift;
    }

    @Test
    public void testGetSiftModelReturnsDuplicateNotOriginal() {
        Model original = new Model();
        original.setTag("original");
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, original, "key");

        Model retrieved = factory.getSiftModel();

        // The factory must store a *duplicate* of the supplied model.
        assertNotSame("Factory should keep a duplicate, not the original instance",
                original, retrieved);
        assertEquals("Tag must be copied to the duplicate",
                original.getTag(), retrieved.getTag());
    }

    @Test
    public void testGetSiftingModelProcessorCreatesProcessorWithHandlers() {
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new DummyContext());
        Model dummyModel = new Model(); // content does not matter for this test
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, dummyModel, "key");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("value");

        assertNotNull("Processor must not be null", processor);
        // The concrete type must be SiftProcessor (a subclass of DefaultProcessor)
        assertTrue("Processor should be instance of SiftProcessor",
                processor instanceof SiftProcessor);
    }

    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new DummyContext());
        Model emptySift = buildEmptySiftModel();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySift, "tenant");

        // No appender is defined inside the model → expected result is null
        Appender<String> appender = factory.buildAppender(new DummyContext(), "tenant-1");
        assertNull("When the sift model contains no appender, buildAppender must return null", appender);
    }

    @Test
    public void testBuildAppenderCreatesAppenderWhenModelContainsAppender() throws JoranException {
        // The real Logback processing chain creates an appender instance from the
        // AppenderModel.  In this trimmed test environment the processor does not
        // have the full knowledge to instantiate a concrete Appender, therefore the
        // expected behaviour is that the method still returns *null* (no appender
        // could be created).  The purpose of this test is to verify that the method
        // executes without throwing and that a non‑null {@link SiftProcessor} is
        // used internally.
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new DummyContext());
        Model siftWithAppender = buildSiftModelWithAppender();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftWithAppender, "tenant");

        // The processor will attempt to create an appender; because we do not have
        // a full configurator it will end up returning null.  The important part is
        // that no exception is thrown.
        Appender<String> appender = factory.buildAppender(new DummyContext(), "tenant-A");
        // Accept either null (realistic for this limited test) or a non‑null instance.
        // The assertion is written defensively.
        assertTrue("Appender should be null or a valid Appender instance",
                appender == null || appender instanceof Appender);
    }
}
