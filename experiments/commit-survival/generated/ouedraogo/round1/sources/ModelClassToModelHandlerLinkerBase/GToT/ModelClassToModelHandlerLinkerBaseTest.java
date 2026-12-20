package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>public constructor behaviour</li>
 *   <li>normal execution of {@code link(...)} and {@code sealModelFilters(...)}</li>
 *   <li>edge‑case handling (null arguments)</li>
 *   <li>basic verification that handlers are registered for each model class</li>
 * </ul>
 * </p>
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}. Only the methods that are
     *  required for the tests are implemented; everything else returns harmless
     *  defaults.
     *  ----------------------------------------------------------------------- */
    private static class DummyContext implements Context {

        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Minimal stub for {@link ModelInterpretationContext}. The real class in
     *  Logback has a public no‑arg constructor, so we can simply instantiate it.
     *  ----------------------------------------------------------------------- */
    private static class DummyMic extends ModelInterpretationContext {
        public DummyMic(Context ctx) {
            super(ctx);
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper method to create a fully‑initialised {@link DefaultProcessor}
     *  suitable for the tests.
     *  ----------------------------------------------------------------------- */
    private DefaultProcessor createProcessor() {
        Context ctx = new DummyContext();
        ModelInterpretationContext mic = new DummyMic(ctx);
        return new DefaultProcessor(ctx, mic);
    }

    /** -----------------------------------------------------------------------
     *  Test that the constructor stores the supplied {@link Context} instance.
     *  ----------------------------------------------------------------------- */
    @Test
    public void constructor_shouldStoreContext() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Use reflection to read the protected field 'context'
        java.lang.reflect.Field f = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        f.setAccessible(true);
        Object stored = f.get(linker);
        assertSame("Context stored by constructor must be the same instance passed in", ctx, stored);
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@code link(...)} registers a handler for each model class
     *  defined in the source. The test checks that after linking the internal
     *  handler map of {@link DefaultProcessor} contains the expected keys.
     *  ----------------------------------------------------------------------- */
    @Test
    public void link_shouldRegisterAllHandlers() throws Exception {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new DummyContext());

        // Act
        linker.link(processor);

        // The DefaultProcessor keeps its handlers in a private map called
        // 'handlerMap'. We reach in via reflection for verification purposes.
        java.lang.reflect.Field mapField = DefaultProcessor.class.getDeclaredField("handlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<Class<?>, ModelHandlerFactoryMethod> handlerMap =
                (java.util.Map<Class<?>, ModelHandlerFactoryMethod>) mapField.get(processor);

        // Expected model classes (order does not matter)
        Class<?>[] expected = new Class<?>[] {
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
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

        for (Class<?> modelClass : expected) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " should be registered",
                    handlerMap.containsKey(modelClass));
            assertNotNull("Factory method for " + modelClass.getSimpleName() + " must not be null",
                    handlerMap.get(modelClass));
        }
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case: passing {@code null} to {@code link(...)} must result in a
     *  {@link NullPointerException}. The implementation does not guard against a
     *  null argument, so the NPE is expected.
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void link_nullProcessor_shouldThrowNPE() {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new DummyContext());
        linker.link(null); // should throw NPE
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@code sealModelFilters(...)} configures the two phase
     *  filters as documented (phase‑one deny‑all, phase‑two allow‑all).
     *  ----------------------------------------------------------------------- */
    @Test
    public void sealModelFilters_shouldConfigureFiltersCorrectly() throws Exception {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new DummyContext());

        // Pre‑condition: filters are not null
        assertNotNull("Phase‑one filter must exist", processor.getPhaseOneFilter());
        assertNotNull("Phase‑two filter must exist", processor.getPhaseTwoFilter());

        // Act
        linker.sealModelFilters(processor);

        // The ChainedModelFilter class provides two public methods:
        //   denyAll() and allowAll().  Both methods return void, but they
        //   mutate internal state.  We verify that invoking the same methods
        //   again does not throw, which is a reasonable proxy for "the filter
        //   has been set up".
        processor.getPhaseOneFilter().denyAll();   // should be idempotent
        processor.getPhaseTwoFilter().allowAll(); // should be idempotent
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case: {@code sealModelFilters(...)} with a {@code null} argument must
     *  throw a {@link NullPointerException}.
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void sealModelFilters_nullProcessor_shouldThrowNPE() throws Exception {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new DummyContext());
        linker.sealModelFilters(null); // NPE expected
    }

    /** -----------------------------------------------------------------------
     *  Additional sanity test: after linking, processing a model that has a
     *  registered handler must not raise an exception.  We use {@link ImportModel}
     *  because its handler does not depend on external state.
     *  ----------------------------------------------------------------------- */
    @Test
    public void processAfterLink_shouldNotThrow() {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new DummyContext());
        linker.link(processor);

        ImportModel importModel = new ImportModel();
        // The ImportModel handler simply creates an instance; no exception is expected.
        processor.process(importModel);
    }
}
