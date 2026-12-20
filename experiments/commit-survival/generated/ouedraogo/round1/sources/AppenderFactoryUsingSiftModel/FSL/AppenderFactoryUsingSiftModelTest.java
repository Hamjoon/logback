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
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /**
     * A very small {@link Context} implementation that satisfies the
     * contract required by {@link AppenderFactoryUsingSiftModel}.  All
     * methods return harmless defaults – the test suite only needs a
     * concrete instance, not full Logback behaviour.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return Collections.unmodifiableMap(propertyMap);
        }

        @Override
        public String getName() {
            return "simple-context";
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
            return this;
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
     * Verify that the {@code getSiftModel()} method returns a *duplicate*
     * of the model supplied to the constructor.  Mutating the original
     * model after construction must not affect the model held by the
     * factory.
     */
    @Test
    public void testGetSiftModelIsDuplicate() {
        // Arrange – create a simple model with a tag
        Model original = new Model();
        original.setTag("original-tag");

        // parent Mic – the only required argument for the factory
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());

        // Act – build the factory and obtain the internal sift model
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "key");

        Model siftModel = factory.getSiftModel();

        // Assert – the returned model is a different instance but with the same tag
        assertNotSame("The sift model must be a duplicate, not the original instance",
                original, siftModel);
        assertEquals("The duplicate must preserve the original tag",
                "original-tag", siftModel.getTag());

        // Mutate the original after factory creation and verify the factory's model is unchanged
        Model sub = new Model();
        sub.setTag("sub");
        original.addSubModel(sub);

        // The sift model should still have zero sub‑models
        assertTrue("The duplicated sift model must not see sub‑models added later to the original",
                siftModel.getSubModels().isEmpty());
    }

    /**
     * The {@code buildAppender(...)} method ultimately looks for an
     * {@code APPENDER_BAG} entry in the {@link ModelInterpretationContext}
     * created inside {@code getSiftingModelProcessor}.  If the bag is empty
     * the method must return {@code null}.
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppender() throws JoranException {
        // Arrange – a parent MIC that already contains an (empty) appender bag
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        parentMic.createAppenderBags(); // populates APPENDER_BAG with an empty map

        // A minimal sift model – it does not contain any AppenderModel sub‑model
        SiftModel siftModel = new SiftModel();
        siftModel.setTag("sift");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "myKey");

        // Act – invoke the method under test
        Appender<String> result = factory.buildAppender(new SimpleContext(), "anyValue");

        // Assert – because no appender was defined the result must be null
        assertNull("When the sift model does not define an appender, buildAppender must return null",
                result);
    }

    /**
     * The {@code getSiftingModelProcessor} method creates a dedicated
     * {@link ModelInterpretationContext} whose {@code hasDependers}
     * implementation always returns {@code true}.  This test verifies that
     * the overridden behaviour is present.
     */
    @Test
    public void testGetSiftingModelProcessorHasDependersAlwaysTrue() {
        // Arrange – a simple parent MIC and a dummy sift model
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        Model dummyModel = new Model();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, dummyModel, "key");

        // Act – obtain the processor for an arbitrary discriminating value
        SiftProcessor<String> processor = factory.getSiftingModelProcessor("any");

        // The processor holds the custom ModelInterpretationContext; we can
        // reach it via reflection because the API does not expose the field.
        ModelInterpretationContext mic = null;
        try {
            java.lang.reflect.Field f = SiftProcessor.class.getDeclaredField("mic");
            f.setAccessible(true);
            mic = (ModelInterpretationContext) f.get(processor);
        } catch (Exception e) {
            fail("Unable to reflectively obtain ModelInterpretationContext from SiftProcessor: " + e);
        }

        // Assert – the overridden method must return true for any input
        assertTrue("The custom ModelInterpretationContext must report hasDependers(true) for any name",
                mic.hasDependers("whatever"));
    }
}
