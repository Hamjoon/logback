package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.Properties;

/**
 * Minimal stub implementation of {@link Context}.  Only the methods that are
 * required for the tests are implemented; the rest are no‑ops or return
 * harmless defaults.
 */
class SimpleContext implements Context {

    private final java.util.Map<String, Object> objectMap = new java.util.HashMap<>();
    private final java.util.Map<String, String> propertyMap = new java.util.HashMap<>();

    @Override public StatusManager getStatusManager() { return null; }
    @Override public Object getObject(String key) { return objectMap.get(key); }
    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    @Override public String getProperty(String key) { return propertyMap.get(key); }
    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(propertyMap); }
    @Override public String getName() { return "SimpleContext"; }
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

/**
 * Test suite for {@link AppenderFactoryUsingSiftModel}.
 */
public class AppenderFactoryUsingSiftModelTest {

    /** Helper to create a factory with a fresh context and a simple model. */
    private AppenderFactoryUsingSiftModel<String> createFactory(String discriminatingKey) {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // The sift model does not contain any sub‑models – this is sufficient for
        // exercising the factory logic that does not depend on the content.
        Model siftModel = new Model();
        siftModel.setTag("sift"); // just a recognizable tag
        return new AppenderFactoryUsingSiftModel<>(mic, siftModel, discriminatingKey);
    }

    // -----------------------------------------------------------------------
    // 1.  Public method list (extracted from the source)
    // -----------------------------------------------------------------------
    // public AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
    //                                      Model aSiftModel,
    //                                      String discriminatingKey)
    // public SiftProcessor<E> getSiftingModelProcessor(String value)
    // public Appender<E> buildAppender(Context context,
    //                                 String discriminatingValue) throws JoranException
    // public Model getSiftModel()

    // -----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void constructor_initialisesFieldsCorrectly() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model original = new Model();
        original.setTag("original");
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, original, "myKey");

        // The stored model must be a duplicate, i.e. not the same instance
        assertNotSame("siftModel should be a duplicate of the supplied model",
                original, factory.getSiftModel());

        // The discriminating key must be stored unchanged
        // (access via reflection because the field is protected)
        try {
            java.lang.reflect.Field f = AppenderFactoryUsingSiftModel.class.getDeclaredField("discriminatingKey");
            f.setAccessible(true);
            assertEquals("myKey", f.get(factory));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void getSiftingModelProcessor_returnsProcessorWithHandlers() {
        AppenderFactoryUsingSiftModel<String> factory = createFactory("key");
        SiftProcessor<String> processor = factory.getSiftingModelProcessor("value");

        assertNotNull("Processor should not be null", processor);
        // The processor must have the same context that we passed in via the factory
        // (the field is private – we verify indirectly by calling a method that uses it)
        // The processor’s mic should be a subclass of ModelInterpretationContext
        ModelInterpretationContext mic = processor.getModelInterpretationContext();
        assertNotNull("Processor’s ModelInterpretationContext must be non‑null", mic);
    }

    @Test
    public void getSiftModel_returnsTheStoredModel() {
        Model model = new Model();
        model.setTag("testTag");
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, model, "key");

        Model returned = factory.getSiftModel();
        assertNotNull(returned);
        assertEquals("testTag", returned.getTag());
        // Ensure it is not the original instance (duplicate semantics)
        assertNotSame(model, returned);
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case and exception tests
    // -----------------------------------------------------------------------

    @Test
    public void buildAppender_returnsNullWhenNoAppenderCreated() throws Exception {
        // An empty sift model (no sub‑models) results in no appender being placed
        // into the APPENDER_BAG, therefore the method should return null.
        AppenderFactoryUsingSiftModel<String> factory = createFactory("emptyKey");
        Context ctx = new SimpleContext();

        Appender<String> appender = factory.buildAppender(ctx, "anyValue");
        assertNull("When the sift model does not define an appender, buildAppender should return null", appender);
    }

    @Test
    public void buildAppender_handlesNullDiscriminatingValueGracefully() throws Exception {
        // Passing a null discriminating value should not cause a NPE inside the
        // factory – the substitution property will receive a null string.
        AppenderFactoryUsingSiftModel<String> factory = createFactory("nullKey");
        Context ctx = new SimpleContext();

        Appender<String> appender = factory.buildAppender(ctx, null);
        // With the model still empty, we expect null, but the call must not throw.
        assertNull(appender);
    }

    @Test
    public void buildAppender_propagatesJoranExceptionFromProcessor() {
        // To provoke a JoranException we supply a malformed model that the
        // SiftProcessor will try to handle.  The simplest way without deep
        // knowledge of the processor is to pass a model that throws when
        // duplicated – we achieve this by extending Model with an overridden
        // duplicate method that always throws.
        class BadModel extends Model {
            @Override
            public Model duplicate(Model that) {
                throw new RuntimeException("forced failure");
            }
        }

        Model badModel = new BadModel();
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(mic, badModel, "badKey");

        try {
            factory.buildAppender(ctx, "value");
            fail("Expected JoranException to be thrown");
        } catch (JoranException je) {
            // Expected path – the original RuntimeException is wrapped.
            assertTrue(je.getCause() instanceof RuntimeException);
            assertEquals("forced failure", je.getCause().getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void getSiftingModelProcessor_allowsMultipleCalls() {
        // Ensure that calling the method repeatedly returns distinct processors
        // (each call creates a new ModelInterpretationContext).
        AppenderFactoryUsingSiftModel<String> factory = createFactory("repeatKey");
        SiftProcessor<String> first = factory.getSiftingModelProcessor("v1");
        SiftProcessor<String> second = factory.getSiftingModelProcessor("v2");

        assertNotSame("Each call should produce a new SiftProcessor instance", first, second);
        assertNotSame("Each processor must have its own ModelInterpretationContext",
                first.getModelInterpretationContext(),
                second.getModelInterpretationContext());
    }

    // -----------------------------------------------------------------------
    // 4.  Helper assertions (none needed beyond standard JUnit asserts)
    // -----------------------------------------------------------------------
}
