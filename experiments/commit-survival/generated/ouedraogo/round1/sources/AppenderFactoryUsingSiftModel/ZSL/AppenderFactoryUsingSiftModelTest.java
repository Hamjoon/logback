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

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /**
     * A very small stub implementation of {@link Context}.  Only the methods
     * required for the tests are given a concrete implementation; the rest
     * throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that creates a minimal {@link Model} with a known tag.
     */
    private Model createSimpleModel(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    @Test
    public void testConstructorDuplicatesModel() {
        // original model
        Model original = createSimpleModel("original-tag");
        original.addText("some body");

        // create the factory
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "myKey");

        // mutate the original after construction
        original.setTag("changed-tag");
        original.addText("additional text");

        // verify that the factory kept a duplicated, unchanged model
        Model duplicated = factory.getSiftModel();
        assertNotSame("Factory should hold a different Model instance", original, duplicated);
        assertEquals("Tag should be the one from construction time", "original-tag", duplicated.getTag());
        // the duplicated model must not contain the text added after construction
        assertEquals("Body text should be unchanged", "some body", duplicated.getBodyText());
    }

    @Test
    public void testGetSiftingModelProcessorHasDependersAlwaysTrue() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        Model dummySiftModel = createSimpleModel("sift");
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, dummySiftModel, "key");

        // Obtain a processor for an arbitrary discriminating value
        SiftProcessor<String> processor = factory.getSiftingModelProcessor("value1");
        assertNotNull("Processor must not be null", processor);

        // The processor exposes its ModelInterpretationContext via a public method
        ModelInterpretationContext mic = processor.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext inside processor must not be null", mic);

        // The overridden hasDependers method should always return true
        assertTrue("hasDependers should return true for any argument", mic.hasDependers("anyName"));
    }

    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderCreated() throws JoranException {
        // Build a completely empty sift model – it contains no <appender> child.
        Model emptySiftModel = createSimpleModel("sift");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        // Ensure the parent MIC has an empty appender bag – this mirrors what the
        // real configuration would have done.
        parentMic.createAppenderBags();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "userKey");

        // Attempt to build an appender; because the model does not define any,
        // the method should return null.
        Appender<String> appender = factory.buildAppender(ctx, "someValue");
        assertNull("When the sift model does not define an appender, buildAppender must return null", appender);
    }
}
