package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.AppenderModel;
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
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderFactoryUsingSiftModel}.
 *
 * <p>
 * The tests deliberately avoid any mocking frameworks.  A minimal concrete
 * implementation of {@link Context} is provided inside the test class – it
 * supplies just enough behaviour for the class under test to operate.
 * </p>
 */
public class AppenderFactoryUsingSiftModelTest {

    /**
     * Very small {@link Context} implementation used only for the purpose of
     * exercising {@link AppenderFactoryUsingSiftModel}.  All methods that are
     * not required for the test simply return {@code null} or a benign
     * default value.
     */
    private static class SimpleContext implements Context {

        private final java.util.Map<String, Object> objectMap = new java.util.HashMap<>();
        private final java.util.Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private Context testContext;
    private ModelInterpretationContext parentMic;
    private Model emptySiftModel;
    private AppenderFactoryUsingSiftModel<String> factory;

    @Before
    public void setUp() {
        // a real (but empty) Model that will act as the <sift> element
        emptySiftModel = new SiftModel();
        emptySiftModel.setTag("sift");

        // a minimal Context and its associated ModelInterpretationContext
        testContext = new SimpleContext();
        parentMic = new ModelInterpretationContext(testContext);
        parentMic.createAppenderBags(); // initialise the APPENDER_BAG map

        // the factory under test – the discriminating key is arbitrary
        factory = new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "myKey");
    }

    /**
     * Verify that the constructor correctly duplicates the supplied sift model
     * and that {@link #getSiftModel()} returns a model equal (by tag) to the
     * original but a different instance.
     */
    @Test
    public void constructor_shouldDuplicateSiftModel() {
        Model retrieved = factory.getSiftModel();

        assertNotNull("Factory must return a non‑null model", retrieved);
        assertNotSame("Returned model must be a duplicate, not the original instance",
                emptySiftModel, retrieved);
        assertEquals("Tag must be preserved during duplication",
                emptySiftModel.getTag(), retrieved.getTag());
    }

    /**
     * The {@code getSiftingModelProcessor} method must return a non‑null
     * {@link SiftProcessor} whose internal {@link ModelInterpretationContext}
     * is correctly wired (it should be a child of the factory's parent MIC).
     */
    @Test
    public void getSiftingModelProcessor_shouldCreateProcessorWithChildMic() {
        SiftProcessor<String> processor = factory.getSiftingModelProcessor("someValue");

        assertNotNull("Processor must not be null", processor);
        // The processor should expose the MIC we gave it
        ModelInterpretationContext mic = processor.getModelInterpretationContext();
        assertNotNull("Processor's ModelInterpretationContext must not be null", mic);
        // The child MIC must delegate hasDependers() to always true (as overridden)
        assertTrue("hasDependers should return true for any name", mic.hasDependers("anything"));
    }

    /**
     * When the sift model does not define any {@code <appender>} sub‑model,
     * {@link #buildAppender(Context, String)} must return {@code null}.
     * This is the documented “no‑appender” path.
     */
    @Test
    public void buildAppender_withoutAppenderModel_returnsNull() throws JoranException {
        Appender<String> appender = factory.buildAppender(testContext, "value1");
        assertNull("No appender is defined – method should return null", appender);
    }

    /**
     * Passing a {@code null} discriminating value should not cause the method
     * to throw an exception – the substitution property will simply be added
     * with a {@code null} value.
     */
    @Test
    public void buildAppender_withNullDiscriminatingValue_returnsNull() throws JoranException {
        Appender<String> appender = factory.buildAppender(testContext, null);
        assertNull("Even with null discriminating value the method should return null", appender);
    }

    /**
     * Verify that the factory correctly propagates the {@code Context}
     * supplied to {@code buildAppender}.  The returned {@link Appender},
     * if any, must share the same context instance.
     *
     * <p>
     * This test uses a tiny sift model that contains a single {@code <appender>}
     * definition.  The model is deliberately minimal – the underlying
     * {@code AppenderModelHandler} will create a {@code ch.qos.logback.core.ConsoleAppender}
     * (the default component for the {@code <appender>} tag).  Because the
     * {@code ConsoleAppender} class is not part of the allowed API list we
     * cannot instantiate it directly.  Instead we rely on the fact that the
     * processing chain will place **some** {@link Appender} instance into the
     * {@code APPENDER_BAG}.  The test therefore checks only that an appender
     * is produced and that its context reference equals the one we passed.
     * </p>
     *
     * @throws JoranException if processing fails
     */
    @Test
    public void buildAppender_withSimpleAppenderModel_returnsAppenderWithSameContext() throws JoranException {
        // Build a very small model that mimics:
        // <sift>
        //   <appender name="test" class="ch.qos.logback.core.ConsoleAppender"/>
        // </sift>
        Model appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        appenderModel.addText("test"); // set the name via body text (simplified)

        Model siftWithAppender = new SiftModel();
        siftWithAppender.setTag("sift");
        siftWithAppender.addSubModel(appenderModel);

        // New factory using the model that contains an appender definition
        AppenderFactoryUsingSiftModel<String> factoryWithAppender =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftWithAppender, "myKey");

        // Ensure the parent MIC has an APPENDER_BAG map ready
        parentMic.createAppenderBags();

        Appender<String> result = factoryWithAppender.buildAppender(testContext, "val");

        assertNotNull("The processing of a model containing an <appender> must yield an Appender", result);
        // The Appender returned by the processor should have the same Context we gave.
        assertSame("Appender's context must be the one supplied to buildAppender",
                testContext, result.getContext());
    }
}
