package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.processor.ModelHandlerBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class NOPSiftModelHandlerTest {

    /*** ----------------------------------------------------------------------
     *  Minimal concrete implementation of the {@link Context} interface.
     *  Only the methods required by the tests are given sensible defaults;
     *  the rest throw {@link UnsupportedOperationException} to keep the stub
     *  lightweight.
     *  ---------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private String name;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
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
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /*** ----------------------------------------------------------------------
     *  Helper to obtain a fresh {@link ModelInterpretationContext} for each test.
     *  ---------------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /*** ----------------------------------------------------------------------
     *  1. List of public methods (including inherited public ones) in
     *     NOPSiftModelHandler:
     *
     *     - NOPSiftModelHandler(Context context)               // constructor
     *     - static NOPSiftModelHandler makeInstance(Context context,
     *                                                ModelInterpretationContext ic)
     *     - void handle(ModelInterpretationContext mic,
     *                   Model model) throws ModelHandlerException
     *
     *  (Inherited public methods such as toString() are also exercised
     *   indirectly in the tests below.)
     *  ---------------------------------------------------------------------- */

    /*** ----------------------------------------------------------------------
     *  Test that the constructor correctly stores the supplied Context.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConstructorStoresContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testCtx");
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Context set via constructor should be retrievable via getContext()", ctx, handler.getContext());
    }

    /*** ----------------------------------------------------------------------
     *  Test the static factory method – normal (non‑null) arguments.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = newMic();

        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory should return a non‑null handler", handler);
        assertSame("Handler should hold the same Context passed to factory", ctx, handler.getContext());
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: factory called with a null Context.
     *  The implementation does not guard against null, so the handler should be
     *  created with a null context.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceWithNullContext() {
        ModelInterpretationContext mic = newMic();
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(null, mic);
        assertNotNull("Handler should still be created when context is null", handler);
        assertNull("Handler's context should be null when factory receives null", handler.getContext());
    }

    /*** ----------------------------------------------------------------------
     *  Test that handle() does not throw any exception for normal inputs.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testHandleDoesNotThrow() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();
        Model model = new SiftModel(); // any Model instance is acceptable

        // The method is a no‑op; we simply verify that no exception propagates.
        handler.handle(mic, model);
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: handle() invoked with both arguments null.
     *  The method body is empty, therefore it must tolerate nulls without NPE.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testHandleWithNullArguments() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        // Both arguments null – expect no exception.
        handler.handle(null, null);
    }

    /*** ----------------------------------------------------------------------
     *  Test the protected getSupportedModelClass() via reflection.
     *  Expected to return SiftModel.class.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        java.lang.reflect.Method m = NOPSiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> result = (Class<?>) m.invoke(handler);
        assertEquals("Supported model class should be SiftModel", SiftModel.class, result);
    }

    /*** ----------------------------------------------------------------------
     *  Test the protected isSupportedModelType(Model) method (inherited from
     *  ModelHandlerBase) for a positive case – a SiftModel instance.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testIsSupportedModelTypePositive() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        m.setAccessible(true);
        boolean supported = (boolean) m.invoke(handler, new SiftModel());
        assertTrue("SiftModel should be reported as supported", supported);
    }

    /*** ----------------------------------------------------------------------
     *  Test the protected isSupportedModelType(Model) method for a negative case –
     *  a plain Model instance that is not a SiftModel.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testIsSupportedModelTypeNegative() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        m.setAccessible(true);
        boolean supported = (boolean) m.invoke(handler, new Model());
        assertFalse("Plain Model should NOT be reported as supported", supported);
    }

    /*** ----------------------------------------------------------------------
     *  Verify that the inherited toString() never returns null.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToStringNotNull() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        assertNotNull("toString() should never return null", handler.toString());
    }
}
