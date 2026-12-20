package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class NOPSiftModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that satisfies the contract
     * needed for the tests.  All methods return harmless defaults.
     */
    private static class DummyContext implements Context {

        private String name = "dummy";

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    private final DummyContext dummyContext = new DummyContext();

    /**
     * List of public methods (including inherited) that belong to
     * {@link NOPSiftModelHandler}.
     *
     * <pre>
     *   NOPSiftModelHandler(Context context)
     *   static NOPSiftModelHandler makeInstance(Context context, ModelInterpretationContext ic)
     *   void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
     *   boolean isSupportedModelType(Model model)               // inherited
     *   void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException // inherited
     *   String toString()                                      // inherited
     * </pre>
     */

    /*** Constructor ***/
    @Test
    public void testConstructorSetsContext() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        assertSame("Context passed to constructor must be stored",
                dummyContext, handler.getContext());
    }

    /*** Static factory ***/
    @Test
    public void testMakeInstanceCreatesNonNullHandler() {
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(dummyContext, mic);
        assertNotNull("Factory method must return a non‑null instance", handler);
        assertSame("Factory‑created handler must retain the supplied context",
                dummyContext, handler.getContext());
    }

    /*** getSupportedModelClass (protected, but visible via reflection) ***/
    @Test
    public void testGetSupportedModelClassReturnsSiftModel() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        // Use reflection because the method is protected
        java.lang.reflect.Method m = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> result = (Class<?>) m.invoke(handler);
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, result);
    }

    /*** handle – normal execution ***/
    @Test
    public void testHandleDoesNotThrow() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        Model model = new Model();   // generic model, any instance works
        // The method is empty; it should simply return without exception
        handler.handle(mic, model);
    }

    /*** handle – null arguments ***/
    @Test
    public void testHandleWithNullArguments() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        // Both arguments null – should not cause NPE because the method does nothing
        handler.handle(null, null);
    }

    /*** isSupportedModelType – positive case ***/
    @Test
    public void testIsSupportedModelTypeTrueForSiftModel() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        Model sift = new SiftModel();
        assertTrue("SiftModel should be recognised as supported type",
                handler.isSupportedModelType(sift));
    }

    /*** isSupportedModelType – negative case ***/
    @Test
    public void testIsSupportedModelTypeFalseForOtherModel() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        Model generic = new Model();
        assertFalse("Plain Model must not be recognised as supported type",
                handler.isSupportedModelType(generic));
    }

    /*** postHandle – default implementation should be a no‑op ***/
    @Test
    public void testPostHandleDoesNotThrow() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        Model model = new Model();
        // Default implementation does nothing and must not throw
        handler.postHandle(mic, model);
    }

    /*** toString – must return a non‑null, informative string ***/
    @Test
    public void testToStringReturnsNonNull() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(dummyContext);
        String s = handler.toString();
        assertNotNull("toString must never return null", s);
        assertFalse("toString should contain some characters", s.trim().isEmpty());
    }

    /*** Edge case: makeInstance with null context ***/
    @Test(expected = NullPointerException.class)
    public void testMakeInstanceWithNullContextThrows() {
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        // The constructor in ModelHandlerBase will try to set the context;
        // passing null should provoke a NPE at some point.
        NOPSiftModelHandler.makeInstance(null, mic);
    }
}
