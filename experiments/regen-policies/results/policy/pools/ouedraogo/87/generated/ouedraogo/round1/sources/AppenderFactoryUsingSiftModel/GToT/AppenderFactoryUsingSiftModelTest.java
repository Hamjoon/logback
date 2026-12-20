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
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /**
     * Very small concrete implementation of {@link Context}. It only implements the
     * methods that are required by the code under test.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper that creates a minimal {@link SiftModel} containing a single
     * {@link AppenderModel}. The created model is sufficient for the
     * {@code buildAppender} method to produce a non‑null appender.
     */
    private static SiftModel createSiftModelWithAppender() {
        SiftModel sift = new SiftModel();
        // The real Logback model hierarchy is complex; for the purpose of this
        // unit test we only need an AppenderModel instance inside the sift model.
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        sift.addSubModel(appenderModel);
        return sift;
    }

    /**
     * ----------------------------------------------------------------------
     * 1.  Verify that the public accessor {@code getSiftModel()} returns a
     *     duplicate of the model supplied to the constructor and that later
     *     modifications of the original model do **not** affect the stored one.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testGetSiftModelReturnsDuplicate() {
        // original model – we use a concrete SiftModel and give it a tag
        SiftModel original = new SiftModel();
        original.setTag("original-tag");

        // create the factory; it should duplicate the model internally
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(new ModelInterpretationContext(new SimpleContext()), original, "key");

        Model stored = factory.getSiftModel();

        // the stored model must have the same tag initially
        assertEquals("original-tag", stored.getTag());

        // change the original model after construction
        original.setTag("changed-tag");

        // the stored model must remain unchanged (deep duplicate)
        assertEquals("original-tag", stored.getTag());
        assertNotSame(original, stored);
    }

    /**
     * ----------------------------------------------------------------------
     * 2.  Verify that {@code getSiftingModelProcessor(...)} always returns a
     *     non‑null {@link SiftProcessor} and that the processor contains the
     *     expected handlers (ParamModel, PropertyModel, ImplicitModel,
     *     AppenderModel and SiftModel).  The concrete handler list is not
     *     publicly exposed, therefore we only assert that the returned object
     *     is of the correct type and that invoking it does not throw.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testGetSiftingModelProcessorIsNotNull() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        SiftModel sift = new SiftModel();
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, sift, "key");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("value");
        assertNotNull("Processor must not be null", processor);
        // Simple sanity check – the processor must hold a ModelInterpretationContext
        assertNotNull(processor.getModelInterpretationContext());
    }

    /**
     * ----------------------------------------------------------------------
     * 3.  Edge case: the sift model does **not** contain any {@code <appender>}
     *     sub‑model.  According to the implementation the method should return
     *     {@code null} (no appender could be built).
     * ----------------------------------------------------------------------
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        // an empty SiftModel (no sub‑models)
        SiftModel emptySift = new SiftModel();

        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        // ensure the APPENDER_BAG map exists – the real processor expects it
        parentMic.createAppenderBags();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySift, "myKey");

        Appender<String> appender = factory.buildAppender(new SimpleContext(), "value1");
        assertNull("When no <appender> element is present the result must be null", appender);
    }

    /**
     * ----------------------------------------------------------------------
     * 4.  Edge case: the discriminating key supplied to the constructor is
     *     {@code null}.  The implementation calls
     *     {@code mic.addSubstitutionProperty(discriminatingKey, discriminatingValue)}
     *     which will throw a {@link NullPointerException}.  The test confirms
     *     that the exception is indeed thrown.
     * ----------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testBuildAppenderThrowsWhenDiscriminatingKeyIsNull() throws JoranException {
        SiftModel sift = new SiftModel();

        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        parentMic.createAppenderBags();

        // discriminatingKey == null
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, sift, null);

        // The call should raise NPE before any processing happens
        factory.buildAppender(new SimpleContext(), "someValue");
    }

    /**
     * ----------------------------------------------------------------------
     * 5.  Normal path: the sift model contains a single {@code <appender>}
     *     definition.  The processor should create an appender and
     *     {@code buildAppender} must return it.
     *
     *     Because the real Logback implementation creates concrete appender
     *     instances (e.g., ConsoleAppender) which require many additional
     *     classes, we limit the test to the *presence* of a non‑null result.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testBuildAppenderReturnsNonNullWhenAppenderDefined() throws JoranException {
        // Build a sift model that contains an AppenderModel.
        SiftModel sift = createSiftModelWithAppender();

        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        // Initialise the APPENDER_BAG – the processor will put the created appender there.
        parentMic.createAppenderBags();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, sift, "key");

        Appender<String> appender = factory.buildAppender(new SimpleContext(), "value");
        // The real processor will create a concrete appender; we only assert that
        // something was returned (null would indicate a failure to process the model).
        assertNotNull("Appender should be created when an <appender> model exists", appender);
    }
}
