package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the methods that
     *  are exercised by the class under test are provided.  All other methods
     *  throw {@link UnsupportedOperationException} to keep the stub small.
     *  --------------------------------------------------------------------
     */
    private static class StubContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "stub";

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // -----------------------------------------------------------------
        @Override public void start() { throw new UnsupportedOperationException(); }
        @Override public void stop() { throw new UnsupportedOperationException(); }
        @Override public boolean isStarted() { throw new UnsupportedOperationException(); }
        @Override public boolean isStopped() { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------
     *  A test‑specific subclass that remembers the {@link ModelInterpretationContext}
     *  created by {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}.
     *  This allows the test to inspect the substitution property that the factory
     *  adds.
     *  --------------------------------------------------------------------
     */
    private static class TestableAppenderFactory<E> extends AppenderFactoryUsingSiftModel<E> {
        private ModelInterpretationContext capturedMic;

        public TestableAppenderFactory(ModelInterpretationContext parentMic,
                                       Model siftModel,
                                       String discriminatingKey) {
            super(parentMic, siftModel, discriminatingKey);
        }

        @Override
        public SiftProcessor<E> getSiftingModelProcessor(String value) {
            SiftProcessor<E> processor = super.getSiftingModelProcessor(value);
            // capture the mic that the processor created
            this.capturedMic = processor.getModelInterpretationContext();
            return processor;
        }

        public ModelInterpretationContext getCapturedMic() {
            return capturedMic;
        }
    }

    /** --------------------------------------------------------------------
     *  Verify that the factory stores a *duplicate* of the supplied sift model.
     *  The returned model must be a different instance but with the same tag.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testGetSiftModelReturnsDuplicate() {
        // a very simple sift model – only the tag matters for this test
        SiftModel original = new SiftModel();
        original.setTag("sift");

        ModelInterpretationContext parentMic = new ModelInterpretationContext(new StubContext());
        parentMic.createAppenderBags(); // initialise the APPENDER_BAG map

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "key");

        Model retrieved = factory.getSiftModel();

        assertNotNull("Factory should return a non‑null model", retrieved);
        assertNotSame("Factory must return a duplicate (different instance)", original, retrieved);
        assertEquals("Tag of the duplicated model must be preserved", "sift", retrieved.getTag());
    }

    /** --------------------------------------------------------------------
     *  When the sift model does **not** contain any appender definition,
     *  {@link AppenderFactoryUsingSiftModel#buildAppender(Context,String)} must
     *  return {@code null}.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        // an empty sift model – no children, therefore no appender can be created
        SiftModel emptySift = new SiftModel();
        emptySift.setTag("sift");

        StubContext stubContext = new StubContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(stubContext);
        parentMic.createAppenderBags(); // required for the APPENDER_BAG entry

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySift, "myKey");

        Appender<Object> appender = factory.buildAppender(stubContext, "anyValue");

        assertNull("No appender should be created when the sift model is empty", appender);
    }

    /** --------------------------------------------------------------------
     *  The factory adds a substitution property (the discriminating key/value)
     *  to the child {@link ModelInterpretationContext}.  This test captures the
     *  internal MIC and checks that the property is present after {@code buildAppender}
     *  execution.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testDiscriminatingPropertyIsAdded() throws JoranException {
        // again we use an empty sift model – we are not interested in the resulting
        // appender, only in the side‑effect on the MIC.
        SiftModel sift = new SiftModel();
        sift.setTag("sift");

        StubContext stubContext = new StubContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(stubContext);
        parentMic.createAppenderBags();

        String discriminatingKey = "myKey";
        String discriminatingValue = "myValue";

        TestableAppenderFactory<Object> factory =
                new TestableAppenderFactory<>(parentMic, sift, discriminatingKey);

        // invoke buildAppender – it will internally call getSiftingModelProcessor,
        // which we have overridden to capture the MIC.
        factory.buildAppender(stubContext, discriminatingValue);

        ModelInterpretationContext childMic = factory.getCapturedMic();
        assertNotNull("The child ModelInterpretationContext should have been captured", childMic);
        assertEquals("The discriminating property must be stored in the child MIC",
                discriminatingValue,
                childMic.getProperty(discriminatingKey));
    }

    /** --------------------------------------------------------------------
     *  Ensure that {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}
     *  does not throw and returns a non‑null {@link SiftProcessor}.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testGetSiftingModelProcessorIsUsable() {
        SiftModel sift = new SiftModel();
        sift.setTag("sift");

        StubContext stubContext = new StubContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(stubContext);
        parentMic.createAppenderBags();

        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, sift, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("val");
        assertNotNull("Processor must not be null", processor);
    }
}
