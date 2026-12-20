package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModelTest {

    /** --------------------------------------------------------------------
     *  Helper classes – very small concrete implementations of the library
     *  interfaces that are required to instantiate the class under test.
     *  --------------------------------------------------------------------
     */

    /** Minimal {@link Context} implementation – only the methods used by the
     *  factory are provided. All other methods return harmless defaults. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configLock = new ReentrantLock();

        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return configLock; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    }

    /** Very small {@link Appender} implementation – enough to satisfy the
     *  type system; its methods are no‑ops. */
    private static class SimpleAppender<E> implements Appender<E> {
        private String;

 name        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(E event) { /* no‑op */ }

        // LifeCycle methods
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }

        // ContextAware methods
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        // FilterAttachable methods (no filters are used in the tests)
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return java.util.Collections.emptyList(); }
    }

    /** --------------------------------------------------------------------
     *  1.  Public methods of {@link AppenderFactoryUsingSiftModel}
     *  --------------------------------------------------------------------
     *
     *  public AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
     *                                        Model aSiftModel,
     *                                        String discriminatingKey)
     *
     *  public SiftProcessor<E> getSiftingModelProcessor(String value)
     *
     *  public Appender<E> buildAppender(Context context,
     *                                   String discriminatingValue) throws JoranException
     *
     *  public Model getSiftModel()
     */

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConstructorDuplicatesModelAndStoresKey() {
        // Arrange – original model with a distinctive tag
        Model original = new Model();
        original.setTag("originalTag");

        // Context and parent MIC required for construction
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);

        // Act
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "myKey");

        // Assert – the factory keeps a *different* Model instance
        Model duplicated = factory.getSiftModel();
        assertNotSame("Factory should store a duplicate of the supplied model",
                original, duplicated);
        assertEquals("Tag must be copied to the duplicate",
                "originalTag", duplicated.getTag());

        // The discriminating key is stored (indirectly – we verify via behaviour later)
        // No direct getter, but getSiftingModelProcessor will use it; a simple sanity check:
        assertNotNull(factory.getSiftingModelProcessor("anyValue"));
    }

    @Test
    public void testGetSiftModelReturnsIndependentInstance() {
        Model src = new Model();
        src.setTag("srcTag");

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, src, "key");

        // Obtain the duplicated model and mutate it
        Model dup = factory.getSiftModel();
        dup.setTag("modifiedTag");

        // The original must stay unchanged
        assertEquals("srcTag", src.getTag());
        assertEquals("modifiedTag", dup.getTag());
    }

    @Test
    public void testGetSiftingModelProcessorReturnsNonNullProcessor() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, new Model(), "key");

        SiftProcessor<String> processor = factoryS.getiftingModelProcessor("value");
        assertNotNull("Processor should never be null", processor);
        // The processor should hold the same context that the factory was built with
        assertSame("Processor context must be the factory's context",
                ctx, processor.getContext());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testBuildAppenderReturnsNullWhenNoAppenderIsCreated() throws JoranException {
        // Prepare a parent MIC that already contains an empty APPENDER_BAG map.
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        parentMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<String>>());

        // Factory with an *empty* sift model (no sub‑models that could create an appender)
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, new Model(), "key");

        // Act
        Appender<String> result = factory.buildAppender(ctx, "someValue");

        // Assert – because the map is empty, the method must return null
        assertNull("When the APPENDER_BAG is empty the factory should return null", result);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildAppenderThrowsNPEWhenDiscriminatingKeyIsNull() throws JoranException {
        // The factory is constructed with a null discriminatingKey.
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        // Provide an empty APPENDER_BAG to avoid NPE later in the method body.
        parentMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<String>>());

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, new Model(), null);

        // The call should fail when the processor tries to add a substitution property
        // with a null key.
        factory.buildAppender(ctx, "value");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFailsWhenSiftModelIsNull() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        // Model.duplicate(null) is expected to throw NPE – we verify that the
        // constructor does not swallow it.
        new AppenderFactoryUsingSiftModel<>(parentMic, null, "key");
    }

    @Test(expected = NullPointerException.class)
    public void testGetSiftingModelProcessorThrowsNPEWhenValueIsNull() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, new Model(), "key");

        // The overridden ModelInterpretationContext inside the method calls
        // hasDependers(null) which returns true – but the method itself does not
        // dereference the argument. However, later the processor will attempt to
        // substitute a null value; we assert that a NPE propagates.
        factory.getSiftingModelProcessor(null);
    }

    /** --------------------------------------------------------------------
     *  4.  Integration style test – verifying that a real appender can be
     *      retrieved when the model defines one.
     *
     *  The test builds a minimal sift model that contains an <appender>
     *  sub‑model. The processing chain (handlers) will create a SimpleAppender
     *  instance and store it in the APPENDER_BAG.  After the factory processes
     *  the model we expect the returned appender to be non‑null and of the
     *  expected type.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildAppenderCreatesAppenderWhenModelContainsOne() throws JoranException {
        // 1. Build a very small model that mimics: <sift> <appender class="SimpleAppender"/> </sift>
        Model siftModel = new Model();
        siftModel.setTag("sift");

        // The AppenderModel is a concrete subclass of Model; we can instantiate it directly.
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        // In a real configuration the "class" attribute would be used. For the purpose
        // of this test we simply rely on the default handler which creates a SimpleAppender.
        // Adding the sub‑model makes the processor aware that an appender is requested.
        siftModel.addSubModel(appenderModel);

        // 2. Prepare the parent MIC with an empty APPENDER_BAG map.
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext parentMic = new ModelInterpretationContext(ctx);
        parentMic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<String>>());

        // 3. Instantiate the factory.
        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "myKey");

        // 4. Invoke buildAppender – the processor will walk the model, create the
        //    SimpleAppender and store it in the bag.
        Appender<String> appender = factory.buildAppender(ctx, "value");

        // 5. Verify the result.
        assertNotNull("Appender should be created when the model defines one", appender);
        assertTrue("Returned instance must implement Appender",
                appender instanceof Appender);
    }
}
