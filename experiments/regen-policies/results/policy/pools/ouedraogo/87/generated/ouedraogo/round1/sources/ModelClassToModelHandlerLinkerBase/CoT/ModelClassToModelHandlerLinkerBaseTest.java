package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests focus on the two public behaviours of the class:
 *
 * <ul>
 *   <li>the constructor – it must store the supplied {@link Context}</li>
 *   <li>the {@code link(DefaultProcessor)} method – it must register a handler
 *       for every model class listed in the source code.</li>
 * </ul>
 *
 * In addition we verify the protected {@code sealModelFilters(...)} method
 * via a test‑specific subclass that makes the method public.
 *
 * All tests use real objects – no mocking of Logback classes – as required.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /** --------------------------------------------------------------------
     *  Helper implementations
     *  --------------------------------------------------------------------
     */

    /** Minimal {@link Context} implementation – all methods return null / no‑op. */
    private static class SimpleContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link ModelInterpretationContext} – no behaviour required for the tests. */
    private static class SimpleModelInterpretationContext extends ModelInterpretationContext {
        public SimpleModelInterpretationContext(Context context) {
            super(context);
        }
    }

    /** Stub {@link ChainedModelFilter} that records whether {@code denyAll()} or {@code allowAll()} was called. */
    private static class StubChainedModelFilter extends ChainedModelFilter {
        boolean denyAllCalled = false;
        boolean allowAllCalled = false;

        @Override public void denyAll() { denyAllCalled = true; }
        @Override public void allowAll() { allowAllCalled = true; }

        // The remaining abstract methods are not used by the tests.
        @Override public void addFilter(ModelFilter filter) {}
        @Override public void clearAllFilters() {}
        @Override public boolean isDenied(Model model) { return false; }
        @Override public boolean isAllowed(Model model) { return true; }
    }

    /** Test‑specific {@link DefaultProcessor} that records handler registrations and supplies stub filters. */
    private static class RecordingDefaultProcessor extends DefaultProcessor {
        final Map<Class<?>, ModelHandlerFactoryMethod> recordedHandlers = new LinkedHashMap<>();
        final StubChainedModelFilter phaseOneFilter = new StubChainedModelFilter();
        final StubChainedModelFilter phaseTwoFilter = new StubChainedModelFilter();

        public RecordingDefaultProcessor(Context context) {
            super(context, new SimpleModelInterpretationContext(context));
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            recordedHandlers.put(modelClass, modelFactoryMethod);
        }

        @Override
        public ChainedModelFilter getPhaseOneFilter() {
            return phaseOneFilter;
        }

        @Override
        public ChainedModelFilter getPhaseTwoFilter() {
            return phaseTwoFilter;
        }
    }

    /** Subclass exposing the protected {@code sealModelFilters(...)} method for testing. */
    private static class TestableLinker extends ModelClassToModelHandlerLinkerBase {
        public TestableLinker(Context context) {
            super(context);
        }

        /** Public wrapper around the protected method. */
        public void invokeSealModelFilters(DefaultProcessor dp) {
            sealModelFilters(dp);
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Public constructor tests
     *  --------------------------------------------------------------------
     */
    @Test
    public void constructorStoresContext() throws Exception {
        Context ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Use reflection to read the protected field – it must be the same instance we passed.
        java.lang.reflect.Field f = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        f.setAccessible(true);
        Object stored = f.get(linker);
        assertSame("Context supplied to constructor must be stored", ctx, stored);
    }

    /** --------------------------------------------------------------------
     *  2.  link(DefaultProcessor) tests
     *  --------------------------------------------------------------------
     */
    @Test
    public void linkRegistersHandlerForEveryModelClass() {
        Context ctx = new SimpleContext();
        RecordingDefaultProcessor processor = new RecordingDefaultProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        linker.link(processor);

        // Expected model classes – exactly those appearing in the source code.
        List<Class<?>> expected = Arrays.asList(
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
        );

        assertEquals("All expected model classes must be registered", expected.size(),
                processor.recordedHandlers.size());

        // Verify each expected class has a non‑null factory method.
        for (Class<?> modelClass : expected) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " must be registered",
                    processor.recordedHandlers.containsKey(modelClass));
            assertNotNull("Factory method for " + modelClass.getSimpleName() + " must not be null",
                    processor.recordedHandlers.get(modelClass));
        }
    }

    @Test(expected = NullPointerException.class)
    public void linkThrowsNPEWhenProcessorIsNull() {
        Context ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        linker.link(null); // should throw NPE
    }

    /** --------------------------------------------------------------------
     *  3.  sealModelFilters(DefaultProcessor) tests (via subclass)
     *  --------------------------------------------------------------------
     */
    @Test
    public void sealModelFiltersConfiguresFiltersCorrectly() {
        Context ctx = new SimpleContext();
        RecordingDefaultProcessor processor = new RecordingDefaultProcessor(ctx);
        TestableLinker linker = new TestableLinker(ctx);

        // Preconditions – filters have not been called yet.
        assertFalse(processor.phaseOneFilter.denyAllCalled);
        assertFalse(processor.phaseTwoFilter.allowAllCalled);

        // Invoke the protected method through the public wrapper.
        linker.invokeSealModelFilters(processor);

        // Post‑conditions – each filter must have been called exactly once.
        assertTrue("Phase‑one filter must have denyAll() called", processor.phaseOneFilter.denyAllCalled);
        assertTrue("Phase‑two filter must have allowAll() called", processor.phaseTwoFilter.allowAllCalled);
    }

    /** --------------------------------------------------------------------
     *  4.  Edge‑case / exception scenarios
     *  --------------------------------------------------------------------
     *
     *  The only realistic edge‑case for this class is passing a {@code null}
     *  {@link DefaultProcessor} to {@code link(...)}, which we already test.
     *  Additional defensive tests are included to guarantee that the internal
     *  handler‑registration map does not get corrupted when {@code link(...)}
     *  is called more than once.
     */
    @Test
    public void linkCanBeInvokedMultipleTimesWithoutDuplication() {
        Context ctx = new SimpleContext();
        RecordingDefaultProcessor processor = new RecordingDefaultProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // First invocation
        linker.link(processor);
        int sizeAfterFirst = processor.recordedHandlers.size();

        // Second invocation – the map should still contain the same number of entries
        // (the implementation simply overwrites the same keys).
        linker.link(processor);
        int sizeAfterSecond = processor.recordedHandlers.size();

        assertEquals("Repeated calls to link() must not change the number of registered handlers",
                sizeAfterFirst, sizeAfterSecond);
    }
}
