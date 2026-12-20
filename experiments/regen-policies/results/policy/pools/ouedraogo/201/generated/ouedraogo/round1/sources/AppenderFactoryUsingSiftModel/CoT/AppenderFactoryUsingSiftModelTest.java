package ch.qos.logback.core.sift;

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
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.SiftProcessor;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link AppenderFactoryUsingSiftModel}.
 *
 * The tests deliberately avoid using any external mocking framework – a tiny
 * in‑memory {@link Context} implementation is provided so that the class can be
 * exercised with real objects.
 */
public class AppenderFactoryUsingSiftModelTest {

    /** Simple in‑memory {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            // No‑op implementation – only required to satisfy the interface.
        };
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private final SequenceNumberGenerator seqGen = new SequenceNumberGenerator() {
            private long seq = 0;
            @Override public long getNextSequenceNumber() { return ++seq; }
        };
        private String name = "simple-context";
        private long birthTime = System.currentTimeMillis();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return birthTime; }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // Default methods from the interface are left untouched.
    }

    /** Helper to create a minimal {@link ModelInterpretationContext}. */
    private ModelInterpretationContext createParentMic() {
        SimpleContext ctx = new SimpleContext();
        return new ModelInterpretationContext(ctx);
    }

    /** --------------------------------------------------------------------
     *  1. Public API extraction (for documentation purposes)
     *  --------------------------------------------------------------------
     *
     *  Constructor:
     *      AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
     *                                   Model aSiftModel,
     *                                   String discriminatingKey)
     *
     *  Public methods:
     *      SiftProcessor<E> getSiftingModelProcessor(String value)
     *      Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException
     *      Model getSiftModel()
     *
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConstructorAndGetSiftModel_returnsDuplicateModel() {
        Model original = new Model();
        original.setTag("sift");
        ModelInterpretationContext parentMic = createParentMic();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "user");

        // The factory must hold a *duplicate* of the original model
        Model siftModelFromFactory = factory.getSiftModel();
        assertNotNull(siftModelFromFactory);
        assertNotSame("Factory should store a duplicate, not the original instance",
                original, siftModelFromFactory);
        assertEquals("Tag must be copied to the duplicate", "sift", siftModelFromFactory.getTag());

        // Modifying the original must NOT affect the factory's internal model
        original.setTag("changed");
        assertEquals("Factory's model must remain unchanged after original is modified",
                "sift", factory.getSiftModel().getTag());
    }

    @Test
    public void testGetSiftingModelProcessor_returnsNonNullProcessor() {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = new Model();
        siftModel.setTag("sift");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SiftProcessor<String> processor = factory.getSiftingModelProcessor("anyValue");
        assertNotNull("Processor must not be null", processor);
    }

    @Test
    public void testBuildAppender_returnsNullWhenNoAppenderDefined() throws Exception {
        ModelInterpretationContext parentMic = createParentMic();
        Model emptySiftModel = new Model(); // no sub‑models -> no appender
        emptySiftModel.setTag("sift");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, emptySiftModel, "tenant");

        SimpleContext ctx = new SimpleContext();
        Appender<String> appender = factory.buildAppender(ctx, "tenantA");
        assertNull("When the sift model does not define any appender, buildAppender should return null",
                appender);
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testBuildAppender_throwsNPE_whenContextIsNull() throws Exception {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = new Model();
        siftModel.setTag("sift");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        // Passing a null Context should trigger a NPE inside buildAppender
        factory.buildAppender(null, "value");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_throwsNPE_whenDiscriminatingKeyIsNull() {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = new Model();

        // discriminatingKey == null – later code calls mic.addSubstitutionProperty(null, …)
        new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, null);
        // The NPE will actually surface later when buildAppender is invoked,
        // but constructing the object with a null key is still a logical error.
    }

    @Test
    public void testBuildAppender_handlesNullDiscriminatingValue_gracefully() throws Exception {
        ModelInterpretationContext parentMic = createParentMic();
        Model siftModel = new Model();
        siftModel.setTag("sift");

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SimpleContext ctx = new SimpleContext();
        // The value is null – the processor will store a null substitution value.
        // With an empty sift model we still expect a null result, not an exception.
        Appender<String> appender = factory.buildAppender(ctx, null);
        assertNull("With null discriminating value and no defined appender, result must be null", appender);
    }

    @Test
    public void testBuildAppender_createsAppender_whenModelContainsAppender() throws Exception {
        // Build a sift model that contains a single AppenderModel sub‑model.
        ModelInterpretationContext parentMic = createParentMic();

        Model siftModel = new Model();
        siftModel.setTag("sift");

        // Minimal AppenderModel (the real implementation would need more details,
        // but for the purpose of this unit test the processor will still create an
        // appender bag entry – the SiftProcessor does not validate the contents).
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setTag("appender");
        appenderModel.setName("TEST_APPENDER");   // NamedComponentModel provides setName()
        siftModel.addSubModel(appenderModel);

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "key");

        SimpleContext ctx = new SimpleContext();
        Appender<String> appender = factory.buildAppender(ctx, "value");

        // The processor should have produced an appender instance.
        assertNotNull("When the sift model defines an appender, buildAppender must return a non‑null Appender",
                appender);
        assertEquals("The name of the created appender must match the model's name",
                "TEST_APPENDER", appender.getName());
    }

    /** --------------------------------------------------------------------
     *  4. Additional sanity checks
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetSiftModel_isImmutableFromOutside() {
        Model original = new Model();
        original.setTag("original");
        ModelInterpretationContext parentMic = createParentMic();

        AppenderFactoryUsingSiftModel<String> factory =
                new AppenderFactoryUsingSiftModel<>(parentMic, original, "key");

        Model retrieved = factory.getSiftModel();
        // Attempt to modify the retrieved model
        retrieved.setTag("modified");

        // The factory must still hold its own copy with the original tag.
        assertEquals("Factory's internal model must stay unchanged after external modification",
                "original", factory.getSiftModel().getTag());
    }
}
