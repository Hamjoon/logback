package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /*** --------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link Context}.  Only the methods
     *  required by the production code are implemented.
     *  -------------------------------------------------------------------*/
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
        // default methods from the interface are fine as‑is
    }

    /*** --------------------------------------------------------------------
     *  Minimal {@link Appender} implementation used in the tests.
     *  -------------------------------------------------------------------*/
    private static class SimpleAppender implements Appender<String> {
        private final String name;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { /* immutable for test */ }
        @Override public void doAppend(String event) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) { }
        @Override public void setName(String s) { }
    }

    /*** --------------------------------------------------------------------
     *  A fake {@link SiftProcessor} that does **not** perform any real
     *  processing – the test code can pre‑populate the MIC’s object map.
     *  -------------------------------------------------------------------*/
    private static class FakeSiftProcessor<E> extends SiftProcessor<E> {
        private final ModelInterpretationContext mic;

        FakeSiftProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
            this.mic = mic;
        }

        @Override
        public void process(Model model) {
            // intentionally left blank – test manually populates the MIC
        }

        @Override
        public ModelInterpretationContext getModelInterpretationContext() {
            return mic;
        }
    }

    /*** --------------------------------------------------------------------
     *  Sub‑class of the class under test that overrides the processor
     *  creation hook so that we can inject our {@link FakeSiftProcessor}.
     *  -------------------------------------------------------------------*/
    private static class TestableAppenderFactory extends AppenderFactoryUsingSiftModel<String> {

        private final FakeSiftProcessor<String> processorToReturn;

        TestableAppenderFactory(ModelInterpretationContext parentMic,
                                 Model siftModel,
                                 String discriminatingKey,
                                 FakeSiftProcessor<String> processorToReturn) {
            super(parentMic, siftModel, discriminatingKey);
            this.processorToReturn = processorToReturn;
        }

        @Override
        public SiftProcessor<String> getSiftingModelProcessor(String value) {
            // ignore the value – we already have a ready‑made processor
            return processorToReturn;
        }
    }

    /*** --------------------------------------------------------------------
     *  Test that the constructor creates a *duplicate* of the supplied model.
     *  -------------------------------------------------------------------*/
    @Test
    public void constructorCreatesDuplicateModel() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model original = new Model();
        original.setTag("originalTag");
        original.setLineNumber(123);

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "myKey");

        // The returned model must be equal in content but not the same instance
        Model dup = factory.getSiftModel();
        assertNotSame("duplicate should be a different instance", original, dup);
        assertEquals("tag must be copied", original.getTag(), dup.getTag());
        assertEquals("line number must be copied", original.getLineNumber(), dup.getLineNumber());
    }

    /*** --------------------------------------------------------------------
     *  When the MIC contains an empty appender bag, {@code buildAppender}
     *  must return {@code null}.
     *  -------------------------------------------------------------------*/
    @Test
    public void buildAppenderReturnsNullWhenNoAppenderCreated() throws JoranException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model siftModel = new Model(); // empty model – no sub‑models needed

        // Prepare an empty appender bag and a MIC that already contains it
        ModelInterpretationContext childMic = new ModelInterpretationContext(parentMic);
        childMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<String>>());

        FakeSiftProcessor<String> fakeProcessor = new FakeSiftProcessor<>(ctx, childMic);
        TestableAppenderFactory factory = new TestableAppenderFactory(parentMic, siftModel,
                "discriminatingKey", fakeProcessor);

        Appender<String> result = factory.buildAppender(ctx, "value");
        assertNull("When no appender is placed in the bag, result must be null", result);
    }

    /*** --------------------------------------------------------------------
     *  When the MIC contains a single appender, {@code buildAppender}
     *  must return that appender.
     *  -------------------------------------------------------------------*/
    @Test
    public void buildAppenderReturnsAppenderWhenPresent() throws JoranException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model siftModel = new Model(); // content is irrelevant for this test

        // Create a bag with one appender
        SimpleAppender expectedAppender = new SimpleAppender("myAppender");
        Map<String, Appender<String>> bag = new HashMap<>();
        bag.put("anyKey", expectedAppender);

        ModelInterpretationContext childMic = new ModelInterpretationContext(parentMic);
        childMic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        FakeSiftProcessor<String> fakeProcessor = new FakeSiftProcessor<>(ctx, childMic);
        TestableAppenderFactory factory = new TestableAppenderFactory(parentMic, siftModel,
                "discriminatingKey", fakeProcessor);

        Appender<String> result = factory.buildAppender(ctx, "someValue");
        assertNotNull("Appender should be returned", result);
        assertSame("Returned appender must be the one we pre‑populated", expectedAppender, result);
    }

    /*** --------------------------------------------------------------------
     *  The {@code getSiftingModelProcessor} method must always return a
     *  non‑null {@link SiftProcessor} and the processor must contain a
     *  {@link ModelInterpretationContext} with the same parent MIC.
     *  -------------------------------------------------------------------*/
    @Test
    public void getSiftingModelProcessorCreatesProcessorWithCorrectMic() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model siftModel = new Model();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("testValue");
        assertNotNull("Processor must not be null", processor);
        ModelInterpretationContext mic = processor.getModelInterpretationContext();
        assertNotNull("MIC inside processor must not be null", mic);
        // The child MIC must delegate to the parent for dependency checks
        assertTrue("Child MIC should report having dependers (overridden in factory)",
                mic.hasDependers("any"));
    }

    /*** --------------------------------------------------------------------
     *  Verify that the discriminating key/value pair is added to the MIC
     *  before processing.  This is done indirectly by checking that the
     *  MIC contains the property after {@code buildAppender} is called.
     *  -------------------------------------------------------------------*/
    @Test
    public void discriminatingPropertyIsAddedToMic() throws JoranException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model siftModel = new Model();

        // Child MIC will be created by the factory; we let the real processor run
        // but we will not rely on its internal processing – we only want to see
        // the property being set.
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "myKey");

        // Use the real processor but supply an empty appender bag to avoid NPE
        // The processor will add the property; we inspect the MIC afterwards.
        // Since the processor does real work (which we cannot predict), we
        // replace it with a fake one that only records the MIC.
        ModelInterpretationContext childMic = new ModelInterpretationContext(parentMic);
        childMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<String>>());
        FakeSiftProcessor<String> fakeProcessor = new FakeSiftProcessor<>(ctx, childMic);

        TestableAppenderFactory factoryWithFake = new TestableAppenderFactory(parentMic, siftModel,
                "myKey", fakeProcessor);

        factoryWithFake.buildAppender(ctx, "theValue");

        // After the call the property must be present in the child MIC
        assertEquals("The discriminating property should have been added",
                "theValue", childMic.getProperty("myKey"));
    }
}
