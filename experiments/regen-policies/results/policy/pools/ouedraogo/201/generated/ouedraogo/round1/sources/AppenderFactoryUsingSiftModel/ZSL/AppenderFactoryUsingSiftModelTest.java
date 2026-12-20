package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderFactoryUsingSiftModel}.
 *
 * The tests use only the public API that is available in the source snippet
 * and do not rely on any external mocking frameworks.  A very small concrete
 * {@link Context} implementation ( {@link MinimalContext} ) is provided to
 * satisfy the dependencies of {@link ModelInterpretationContext}.
 *
 * The test cases cover:
 * <ul>
 *   <li>Constructor behaviour – the supplied model is duplicated.</li>
 *   <li>Retrieving the sift model.</li>
 *   <li>Creation of a {@link SiftProcessor} and the overridden {@code hasDependers}
 *       method.</li>
 *   <li>Building an appender when the sift model does not define any
 *       {@code <appender>} element – the method must return {@code null}.</li>
 *   <li>Building an appender when an appender is already present in the
 *       {@code APPENDER_BAG}; the same appender should be returned.</li>
 * </ul>
 */
public class AppenderFactoryUsingSiftModelTest {

    /** Simple {@link Context} implementation used for the tests. */
    private static class MinimalContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link Appender} implementation used to verify that the factory returns the instance stored in the appender bag. */
    private static class DummyAppender implements Appender<String> {
        private String name;
        private boolean started = false;
        private Context context;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(String event) { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) { /* no‑op */ }
        @Override public void clearAllFilters() { /* no‑op */ }
        @Override public java.util.Iterator<ch.qos.logback.core.filter.Filter<String>> iteratorForAppenders() { return null; }
    }

    private MinimalContext minimalContext;
    private ModelInterpretationContext parentMic;
    private SiftModel originalSiftModel;

    @Before
    public void setUp() {
        minimalContext = new MinimalContext();
        parentMic = new ModelInterpretationContext(minimalContext);
        // Ensure the APPENDER_BAG exists – the factory expects it.
        parentMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());

        originalSiftModel = new SiftModel();
        originalSiftModel.setTag("sift");
    }

    @Test
    public void constructorDuplicatesModel() {
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, originalSiftModel, "myKey");

        // The stored model must be a different instance but have the same tag.
        Model storedModel = factory.getSiftModel();
        assertNotSame("Factory should store a duplicate of the supplied model", originalSiftModel, storedModel);
        assertEquals("Duplicated model must preserve the tag", originalSiftModel.getTag(), storedModel.getTag());
    }

    @Test
    public void getSiftModelReturnsStoredDuplicate() {
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, originalSiftModel, "myKey");

        Model siftModel = factory.getSiftModel();
        assertNotNull("getSiftModel must not return null", siftModel);
        assertEquals("Tag must be preserved", "sift", siftModel.getTag());
    }

    @Test
    public void getSiftingModelProcessorCreatesProcessorWithOverriddenHasDependers() {
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, originalSiftModel, "myKey");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("someValue");
        assertNotNull("Processor must not be null", processor);

        // The processor creates a ModelInterpretationContext that overrides hasDependers to always return true.
        ModelInterpretationContext mic = processor.getModelInterpretationContext();
        assertTrue("hasDependers should always return true in the overridden MIC",
                mic.hasDependers("anyRandomName"));
    }

    @Test
    public void buildAppenderReturnsNullWhenNoAppenderDefined() throws JoranException {
        // The sift model contains no <appender> child – the processor will not populate the APPENDER_BAG.
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, originalSiftModel, "myKey");

        Appender<String> result = factory.buildAppender(minimalContext, "value1");
        assertNull("When the sift model does not create any appender, buildAppender should return null", result);
    }

    @Test
    public void buildAppenderReturnsAppenderFromBagWhenPresent() throws JoranException {
        // Prepare a dummy appender and put it into the APPENDER_BAG before invoking the factory.
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> appenderBag =
                (Map<String, Appender<String>>) parentMic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        DummyAppender dummyAppender = new DummyAppender();
        dummyAppender.setName("myDummy");
        appenderBag.put("myDummy", dummyAppender);

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, originalSiftModel, "myKey");

        Appender<String> obtained = factory.buildAppender(minimalContext, "anyValue");
        assertNotNull("Appender should be retrieved from the bag", obtained);
        assertSame("The appender returned must be the one stored in the bag", dummyAppender, obtained);
        assertEquals("The name of the returned appender must match the stored one", "myDummy", obtained.getName());
    }
}
