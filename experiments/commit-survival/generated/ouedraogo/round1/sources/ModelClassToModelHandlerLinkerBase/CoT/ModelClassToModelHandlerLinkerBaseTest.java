package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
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
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public constructor behaviour.</li>
 *   <li>Correct registration of model‑handler factories by {@code link(..)}.</li>
 *   <li>Null‑argument edge cases for {@code link(..)} and {@code sealModelFilters(..)}.</li>
 *   <li>Basic execution of {@code sealModelFilters(..)} (ensuring no exception is thrown).</li>
 * </ul>
 * </p>
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /** Simple, non‑mock implementation of {@link Context}. */
    private static class SimpleContext implements Context {

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper that creates a {@link DefaultProcessor} with a minimal {@link ModelInterpretationContext}
     * (the context itself is not used by the code under test).
     */
    private DefaultProcessor createProcessor() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(); // default constructor is public
        return new DefaultProcessor(ctx, mic);
    }

    /** -------------------------------------------------------------
     *  1.  Public constructor
     * ------------------------------------------------------------- */
    @Test
    public void constructorShouldStoreContext() throws Exception {
        Context ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Verify via reflection that the protected field 'context' contains the same instance
        Field f = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        f.setAccessible(true);
        Object stored = f.get(linker);
        assertSame("Context passed to constructor must be stored", ctx, stored);
    }

    /** -------------------------------------------------------------
     *  2.  link(..) basic behaviour
     * ------------------------------------------------------------- */
    @Test
    public void linkShouldRegisterAllExpectedHandlers() throws Exception {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());

        linker.link(processor);

        // The DefaultProcessor keeps the handlers in a Map<Class<? extends Model>, ModelHandlerFactoryMethod>.
        // The exact field name is not part of the public API, so we locate it by type.
        Field mapField = null;
        for (Field f : DefaultProcessor.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("DefaultProcessor should contain a Map field for handlers", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ?> handlerMap = (Map<Class<?>, ?>) mapField.get(processor);
        assertNotNull("Handler map must not be null after linking", handlerMap);

        // Expected model classes (order is not important)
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
            assertTrue("Handler for " + modelClass.getSimpleName() + " must be registered",
                    handlerMap.containsKey(modelClass));
        }

        // The map should contain at least the expected number of entries (it may contain more internal handlers)
        assertTrue("Handler map should contain at least " + expected.length + " entries",
                handlerMap.size() >= expected.length);
    }

    @Test(expected = NullPointerException.class)
    public void linkShouldThrowNPEWhenProcessorIsNull() {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());
        linker.link(null); // should throw NPE
    }

    /** -------------------------------------------------------------
     *  3.  sealModelFilters(..) basic behaviour
     * ------------------------------------------------------------- */
    @Test
    public void sealModelFiltersShouldExecuteWithoutException() {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());

        // The method is protected – we invoke it via reflection.
        try {
            java.lang.reflect.Method m = ModelClassToModelHandlerLinkerBase.class
                    .getDeclaredMethod("sealModelFilters", DefaultProcessor.class);
            m.setAccessible(true);
            m.invoke(linker, processor);
        } catch (Exception e) {
            fail("sealModelFilters should not throw any exception, but got: " + e);
        }
    }

    @Test(expected = NullPointerException.class)
    public void sealModelFiltersShouldThrowNPEWhenProcessorIsNull() throws Exception {
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());
        java.lang.reflect.Method m = ModelClassToModelHandlerLinkerBase.class
                .getDeclaredMethod("sealModelFilters", DefaultProcessor.class);
        m.setAccessible(true);
        m.invoke(linker, (Object) null); // NPE expected
    }

    /** -------------------------------------------------------------
     *  4.  Edge‑case: calling sealModelFilters twice keeps filters in the
     *      expected state (no exception and idempotent behaviour).
     * ------------------------------------------------------------- */
    @Test
    public void sealModelFiltersIsIdempotent() throws Exception {
        DefaultProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());

        java.lang.reflect.Method sealMethod = ModelClassToModelHandlerLinkerBase.class
                .getDeclaredMethod("sealModelFilters", DefaultProcessor.class);
        sealMethod.setAccessible(true);

        // first call
        sealMethod.invoke(linker, processor);
        // second call – must not throw
        sealMethod.invoke(linker, processor);
    }
}
