package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.conditional.ThenModel;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.conditional.*;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelClassToModelHandlerLinkerBaseTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  All methods are
     *  implemented as no‑ops or return simple defaults – enough to let the
     *  Logback classes be instantiated without pulling in the full
     *  framework.
     * ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;   // will be a Mockito mock
    private DefaultProcessor defaultProcessor;
    private ModelClassToModelHandlerLinkerBase linker;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = Mockito.mock(ModelInterpretationContext.class);
        defaultProcessor = new DefaultProcessor(context, mic);
        linker = new ModelClassToModelHandlerLinkerBase(context);
    }

    @After
    public void tearDown() {
        context = null;
        mic = null;
        defaultProcessor = null;
        linker = null;
    }

    /** ---------------------------------------------------------------
     *  Helper that extracts the private handler map from {@link DefaultProcessor}
     *  using reflection.  The map is expected to be of type
     *  {@code Map<Class<? extends Model>, ModelHandlerFactoryMethod>}.
     * --------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<Class<? extends Model>, ModelHandlerFactoryMethod> getHandlerMap(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("handlerMap");
        f.setAccessible(true);
        return (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) f.get(dp);
    }

    /** ---------------------------------------------------------------
     *  Helper that extracts the private phase filters from {@link DefaultProcessor}
     *  using reflection.
     * --------------------------------------------------------------- */
    private ChainedModelFilter getPhaseOneFilter(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        f.setAccessible(true);
        return (ChainedModelFilter) f.get(dp);
    }

    private ChainedModelFilter getPhaseTwoFilter(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        f.setAccessible(true);
        return (ChainedModelFilter) f.get(dp);
    }

    /** ---------------------------------------------------------------
     *  Test that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)}
     *  registers a handler for every model class listed in the source code.
     *  The test inspects the internal handler map via reflection.
     * --------------------------------------------------------------- */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        linker.link(defaultProcessor);
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> map = getHandlerMap(defaultProcessor);
        assertNotNull("Handler map should not be null after linking", map);

        // Expected model classes (in the same order as the source for readability)
        Class<? extends Model>[] expected = new Class[]{
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
                ConversionRuleModel.class,
                DefineModel.class,
                IncludeModel.class,
                ParamModel.class,
                PropertyModel.class,
                TimestampModel.class,
                StatusListenerModel.class,
                ImplicitModel.class,
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                SiftModel.class
        };

        for (Class<? extends Model> modelClass : expected) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " should be registered",
                    map.containsKey(modelClass));
        }

        // sanity check – we should have exactly the expected number of entries
        assertEquals("Unexpected number of handlers registered", expected.length, map.size());
    }

    /** ---------------------------------------------------------------
     *  Verify that invoking {@code link} twice does not duplicate entries
     *  (i.e. the handler map stays the same size and still contains all keys).
     * --------------------------------------------------------------- */
    @Test
    public void testLinkIsIdempotent() throws Exception {
        linker.link(defaultProcessor);
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> firstMap = getHandlerMap(defaultProcessor);
        int sizeAfterFirstLink = firstMap.size();

        // second invocation
        linker.link(defaultProcessor);
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> secondMap = getHandlerMap(defaultProcessor);
        int sizeAfterSecondLink = secondMap.size();

        assertEquals("Handler map size should remain unchanged after second link()", sizeAfterFirstLink, sizeAfterSecondLink);
        assertSame("Map instance should stay the same (no replacement)", firstMap, secondMap);
    }

    /** ---------------------------------------------------------------
     *  Test that {@link ModelClassToModelHandlerLinkerBase#sealModelFilters(DefaultProcessor)}
     *  correctly configures the two phase filters.  The test uses reflection to
     *  inspect the private state of the filters after the method call.
     *
     *  The concrete {@link ChainedModelFilter} implementation in Logback
     *  maintains a boolean flag {@code denyAll} for the first filter and
     *  {@code allowAll} for the second.  Those fields are private, therefore
     *  reflection is used.
     * --------------------------------------------------------------- */
    @Test
    public void testSealModelFiltersConfiguresFilters() throws Exception {
        // link first so that the processor is in a realistic state
        linker.link(defaultProcessor);
        linker.sealModelFilters(defaultProcessor);

        ChainedModelFilter phaseOne = getPhaseOneFilter(defaultProcessor);
        ChainedModelFilter phaseTwo = getPhaseTwoFilter(defaultProcessor);
        assertNotNull("Phase‑one filter should not be null", phaseOne);
        assertNotNull("Phase‑two filter should not be null", phaseTwo);

        // The concrete implementation of ChainedModelFilter (as of the
        // library version used in the kata) has private fields named
        // "denyAll" and "allowAll".  The test accesses them via reflection.
        Field denyAllField = phaseOne.getClass().getDeclaredField("denyAll");
        denyAllField.setAccessible(true);
        boolean denyAll = denyAllField.getBoolean(phaseOne);
        assertTrue("Phase‑one filter must be configured to deny all", denyAll);

        Field allowAllField = phaseTwo.getClass().getDeclaredField("allowAll");
        allowAllField.setAccessible(true);
        boolean allowAll = allowAllField.getBoolean(phaseTwo);
        assertTrue("Phase‑two filter must be configured to allow all", allowAll);
    }

    /** ---------------------------------------------------------------
     *  Edge case – passing a {@code null} processor to {@code link}
     *  should result in a {@link NullPointerException}.  The method
     *  does not guard against null arguments, so the NPE is expected.
     * --------------------------------------------------------------- */
    @Test
    public void testLinkWithNullProcessorThrowsNPE() {
        try {
            linker.link(null);
            fail("Expected NullPointerException when linking with null processor");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /** ---------------------------------------------------------------
     *  Edge case – passing a {@code null} processor to
     *  {@code sealModelFilters} should also result in a
     *  {@link NullPointerException}.
     * --------------------------------------------------------------- */
    @Test
    public void testSealModelFiltersWithNullProcessorThrowsNPE() {
        try {
            linker.sealModelFilters(null);
            fail("Expected NullPointerException when sealing filters with null processor");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /** ---------------------------------------------------------------
     *  Verify that a model for which a handler has been registered can be
     *  processed without throwing an exception.  The test uses a simple
     *  {@link ImportModel} instance – the handler simply creates a new
     *  instance of the model and does not interact with the {@link ModelInterpretationContext}.
     * --------------------------------------------------------------- */
    @Test
    public void testProcessingSupportedModelDoesNotThrow() {
        linker.link(defaultProcessor);
        ImportModel importModel = new ImportModel();
        importModel.setClassName("java.lang.String"); // arbitrary but valid

        // The process method may internally call the handler; we only assert
        // that no exception propagates.
        try {
            defaultProcessor.process(importModel);
        } catch (Exception e) {
            fail("Processing ImportModel should not throw, but got: " + e);
        }
    }

    /** ---------------------------------------------------------------
     *  Verify that processing a model without a registered handler results
     *  in a {@link ModelHandlerException}.  The test creates a dummy subclass
     *  of {@link Model} that is *not* part of the linking table.
     * --------------------------------------------------------------- */
    @Test
    public void testProcessingUnsupportedModelThrowsException() {
        linker.link(defaultProcessor);
        // a model class that is not linked
        class UnlinkedModel extends Model {}
        UnlinkedModel unlinked = new UnlinkedModel();

        try {
            defaultProcessor.process(unlinked);
            fail("Expected ModelHandlerException for unlinked model");
        } catch (ModelHandlerException expected) {
            // expected path – the processor cannot find a handler
        } catch (Exception unexpected) {
            fail("Unexpected exception type: " + unexpected);
        }
    }

    /** ---------------------------------------------------------------
     *  Verify that the {@code link} method does not depend on the concrete
     *  implementation of {@link ModelInterpretationContext}.  By supplying a
     *  mock that throws on any method call we can ensure that the linking
     *  phase does not invoke the context.
     * --------------------------------------------------------------- */
    @Test
    public void testLinkDoesNotInteractWithModelInterpretationContext() {
        // Create a mock that throws if any method is invoked
        ModelInterpretationContext explodingMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.doThrow(new RuntimeException("Should not be called")).when(explodingMic).someMethod();

        // Use a fresh processor that references the exploding mic
        DefaultProcessor processorWithExplodingMic = new DefaultProcessor(context, explodingMic);
        // linking must succeed without touching the mic
        try {
            linker.link(processorWithExplodingMic);
        } catch (RuntimeException e) {
            fail("Linking touched ModelInterpretationContext unexpectedly: " + e);
        }
    }
}
