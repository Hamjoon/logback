package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class NOPSiftModelHandlerTest {

    /**
     * A very small in‑memory implementation of {@link Context} that satisfies the
     * contract required by the classes under test.  Only the methods that are
     * exercised by the tests are fully implemented; the rest either return a
     * harmless default or throw {@link UnsupportedOperationException} if called.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private String name = "simple-context";
        private final long birthTime = System.currentTimeMillis();
        private final List<ConfigurationEventListener> listeners = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for our tests
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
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
            return birthTime;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return configurationLock;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null; // not used in the tests
        }

        @Override
        public ExecutorService getExecutorService() {
            return null; // not used in the tests
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null; // default method, safe to return null
        }

        @Override
        public void register(LifeCycle component) {
            // No‑op for the test harness
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // No‑op for the test harness
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // No‑op for the test harness
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            listeners.add(listener);
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            listeners.remove(listener);
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            for (ConfigurationEventListener l : listeners) {
                l.onConfigurationEvent(configurationEvent);
            }
        }
    }

    /** Helper that creates a fresh handler together with a context and MIC. */
    private NOPSiftModelHandler createHandler() {
        SimpleContext ctx = new SimpleContext();
        return new NOPSiftModelHandler(ctx);
    }

    @Test
    public void testMakeInstanceCreatesHandlerWithCorrectContext() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertTrue("Returned object must be an instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);
        assertSame("Context stored inside handler must be the one supplied",
                ctx, handler.getContext());
    }

    @Test
    public void testSupportedModelClassIsSiftModel() {
        NOPSiftModelHandler handler = createHandler();
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelTypeRecognisesSiftModel() {
        NOPSiftModelHandler handler = createHandler();
        SiftModel sift = new SiftModel();
        Model generic = new Model();
        assertTrue("SiftModel should be recognised as supported",
                handler.isSupportedModelType(sift));
        assertFalse("Plain Model should NOT be recognised as supported",
                handler.isSupportedModelType(generic));
    }

    @Test
    public void testHandleDoesNothingAndDoesNotThrow() throws ModelHandlerException {
        NOPSiftModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(handler.getContext());
        // No exception should be thrown for a supported model
        handler.handle(mic, new SiftModel());

        // Also verify that an unsupported model does not cause an exception
        handler.handle(mic, new Model());
    }

    @Test
    public void testToStringReturnsNonNullAndContainsClassName() {
        NOPSiftModelHandler handler = createHandler();
        String str = handler.toString();
        assertNotNull("toString must not return null", str);
        assertTrue("toString should contain the simple class name",
                str.contains(NOPSiftModelHandler.class.getSimpleName()));
    }
}
