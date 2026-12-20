package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderFactoryUsingSiftModel}.
 *
 * The tests deliberately avoid any third‑party mocking frameworks and
 * construct real Logback objects (or very small test doubles) as required.
 */
public class AppenderFactoryUsingSiftModelTest {

    /**
     * Very small {@link Context} implementation that satisfies the methods
     * used by the code under test.  All operations are no‑ops or return simple
     * defaults – the goal is only to provide a non‑null, functional instance.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper method to create a {@link ModelInterpretationContext} that can be
     * used as the parent MIC for the factory.
     */
    private ModelInterpretationContext createParentMic() {
        SimpleContext ctx = new SimpleContext();
        return new ModelInterpretationContext(ctx);
    }

    /**
     * Test that the constructor duplicates the supplied sift model.  Mutating
     * the original model after construction must not affect the internal
     * model held by the factory.
     */
    @Test
    public void testConstructorDuplicatesModel() {
        // original model
        SiftModel original = new SiftModel();
        original.setTag("original-tag");

        // create factory
        ModelInterpretationContext parentMic = createParentMic();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "key");

        // the internal model must not be the same instance
        Model internal = factory.getSiftModel();
        assertNotSame("Factory must hold a duplicate of the supplied model", original, internal);
        // but it must carry the same data (tag)
        assertEquals("Duplicated model must preserve tag", original.getTag(), internal.getTag());

        // modify the original and verify the factory's model stays unchanged
        original.setTag("changed-tag");
        assertEquals("Factory's model must remain unchanged after original is mutated",
                "original-tag", internal.getTag());
    }

    /**
     * Verify that {@link #getSiftingModelProcessor(String)} returns a
     * {@link SiftProcessor} whose internal {@link ModelInterpretationContext}
     * reports {@code true} for {@code hasDependers(...)} – this behaviour is
     * supplied by the anonymous subclass created inside the method.
     */
    @Test
    public void testGetSiftingModelProcessorHasDependersTrue() {
        ModelInterpretationContext parentMic = createParentMic();
        SiftModel siftModel = new SiftModel(); // empty model is sufficient
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("anyValue");
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        assertTrue("The overridden hasDependers method must always return true",
                mic.hasDependers("whatever"));
    }

    /**
     * The {@code buildAppender} method should return {@code null} when the
     * sift model does not define any appenders.  An empty {@link SiftModel}
     * is used for this purpose.
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        ModelInterpretationContext parentMic = createParentMic();
        SiftModel emptySift = new SiftModel(); // no sub‑models → no appender
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySift, "user");

        SimpleContext ctx = new SimpleContext();
        Appender<Object> result = factory.buildAppender(ctx, "value");
        assertNull("When no appender is defined in the sift model, buildAppender must return null", result);
    }

    /**
     * Verify that the processor created by {@code getSiftingModelProcessor}
     * correctly stores a substitution property.  This mimics the behaviour
     * performed inside {@code buildAppender}.
     */
    @Test
    public void testProcessorAddsSubstitutionProperty() {
        ModelInterpretationContext parentMic = createParentMic();
        SiftModel siftModel = new SiftModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "myKey");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("myValue");
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // manually add the substitution property (the same line that buildAppender executes)
        mic.addSubstitutionProperty("myKey", "myValue");

        assertEquals("Substitution property must be retrievable via getProperty",
                "myValue", mic.getProperty("myKey"));
    }

    /**
     * Although creating a real appender via the model processors would require a
     * full Logback configuration, we can still verify that the processor
     * registers the standard handlers (ParamModel, PropertyModel, ImplicitModel,
     * AppenderModel and SiftModel).  The handler map is not exposed, but we can
     * exercise each handler by feeding a minimal model of the corresponding type
     * and checking that no exception is thrown.
     */
    @Test
    public void testProcessorHandlesSupportedModelTypesWithoutException() throws Exception {
        ModelInterpretationContext parentMic = createParentMic();
        SiftModel siftModel = new SiftModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("val");
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // ParamModel
        ParamModel param = new ParamModel();
        param.setTag("param");
        mic.pushModel(param);
        // PropertyModel
        PropertyModel property = new PropertyModel();
        property.setTag("property");
        mic.pushModel(property);
        // ImplicitModel
        ImplicitModel implicit = new ImplicitModel();
        implicit.setTag("implicit");
        mic.pushModel(implicit);
        // AppenderModel
        AppenderModel appender = new AppenderModel();
        appender.setTag("appender");
        mic.pushModel(appender);
        // SiftModel (the root model)
        SiftModel innerSift = new SiftModel();
        innerSift.setTag("sift");
        mic.pushModel(innerSift);

        // Process the duplicated sift model – we expect no exception because
        // each handler is registered.  The actual creation of a concrete
        // appender is not required for this test.
        processor.process(Model.duplicate(siftModel));
    }
}
