/**
 * JUnit 4 tests for {@link ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel}.
 *
 * The test suite covers:
 * <ul>
 *   <li>Extraction of public methods (documented in comments).</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case tests for null arguments and missing configuration.</li>
 * </ul>
 *
 * The tests rely only on the public APIs that are part of the source snippet
 * and on tiny concrete helper classes defined inside this test file.  No
 * external mocking frameworks are used – all objects are instantiated directly.
 */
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
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Helper implementation of {@link Context}.  Only the methods needed by the
 * production code are implemented; everything else returns {@code null} or a
 * no‑op implementation.
 */
class SimpleContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final Map<String, String> propertyMap = new HashMap<>();

    @Override public StatusManager getStatusManager() { return null; }

    @Override public Object getObject(String key) { return objectMap.get(key); }

    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

    @Override public String getProperty(String key) { return propertyMap.get(key); }

    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

    @Override public String getName() { return "simple-context"; }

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
}

/**
 * Minimal concrete subclass of {@link Model} used to create a model instance
 * for the tests.  No additional behaviour is required.
 */
class SimpleModel extends Model {
    public SimpleModel() { /* default constructor */ }
}

/**
 * Test class for {@link AppenderFactoryUsingSiftModel}.
 */
public class AppenderFactoryUsingSiftModelTest {

    // -------------------------------------------------------------------------
    // 1. List of public methods (extracted from the source)
    // -------------------------------------------------------------------------
    // public AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
    //                                      Model aSiftModel,
    //                                      String discriminatingKey)
    // public SiftProcessor<E> getSiftingModelProcessor(String value)
    // public Appender<E> buildAppender(Context context,
    //                                  String discriminatingValue) throws JoranException
    // public Model getSiftModel()

    // -------------------------------------------------------------------------
    // 2. Basic functional tests
    // -------------------------------------------------------------------------

    /**
     * Verifies that the constructor stores a duplicate of the supplied model.
     */
    @Test
    public void testConstructorDuplicatesModel() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model original = new SimpleModel();
        original.setTag("original");
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, original, "key");

        Model stored = factory.getSiftModel();

        // The stored model must not be the same instance (duplicate) but must have
        // the same tag value, proving that duplication was performed.
        assertNotSame("Factory should store a duplicate of the original model", original, stored);
        assertEquals("Tag should be copied during duplication", "original", stored.getTag());
    }

    /**
     * Checks that {@code getSiftingModelProcessor} returns a non‑null processor
     * and that the processor can be used without throwing an exception.
     */
    @Test
    public void testGetSiftingModelProcessorNotNull() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model siftModel = new SimpleModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, siftModel, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("value");
        assertNotNull("Processor must not be null", processor);
        // The processor should accept a model; we use a trivial duplicate.
        Model duplicate = Model.duplicate(siftModel);
        // No exception should be thrown during processing (even though the model
        // does not define any appenders).
        processor.process(duplicate);
    }

    /**
     * When the sift model does not define any appenders, {@code buildAppender}
     * should return {@code null}.  The test uses an empty {@link SiftModel}
     * which leads to an empty appender bag after processing.
     */
    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderDefined() throws Exception {
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        // Ensure the parent mic has a place for the appender bag – the SiftProcessor
        // creates it, but we initialise it explicitly to avoid NPE inside the
        // production code.
        parentMic.createAppenderBags();

        SiftModel emptySift = new SiftModel(); // no sub‑models, no appender
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySift, "user");

        Appender<Object> appender = factory.buildAppender(new SimpleContext(), "alice");
        assertNull("No appender is defined, so buildAppender should return null", appender);
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    /**
     * Passing {@code null} as the discriminating value leads to a
     * {@link NullPointerException} when the code tries to add the substitution
     * property.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildAppenderNullDiscriminatingValue() throws Exception {
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        SiftModel sift = new SiftModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, sift, "key");

        // The following call must throw NPE because discriminatingValue is null.
        factory.buildAppender(new SimpleContext(), null);
    }

    /**
     * If the {@code discriminatingKey} supplied to the constructor is {@code null},
     * the subsequent call to {@code buildAppender} will also result in a
     * {@link NullPointerException} when the processor tries to add the substitution
     * property.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullDiscriminatingKeyLeadsToException() throws Exception {
        ModelInterpretationContext parentMic = new ModelInterpretationContext(new SimpleContext());
        SiftModel sift = new SiftModel();

        // Construct with a null discriminating key.
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, sift, null);

        // Any call that triggers substitution property handling will NPE.
        factory.buildAppender(new SimpleContext(), "value");
    }

    /**
     * Verifies that {@code getSiftModel} never returns {@code null}.
     */
    @Test
    public void testGetSiftModelNeverNull() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model model = new SimpleModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, model, "key");

        assertNotNull("getSiftModel must never return null", factory.getSiftModel());
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks (optional)
    // -------------------------------------------------------------------------

    /**
     * The processor returned by {@code getSiftingModelProcessor} must expose a
     * non‑null {@link ModelInterpretationContext}.
     */
    @Test
    public void testProcessorHasMic() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model sift = new SimpleModel();
        AppenderFactoryUsingSiftModel<Object> factory =
                new AppenderFactoryUsingSiftModel<>(mic, sift, "key");

        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("any");
        assertNotNull("Processor's ModelInterpretationContext must not be null", processor.getModelInterpretationContext());
    }
}
