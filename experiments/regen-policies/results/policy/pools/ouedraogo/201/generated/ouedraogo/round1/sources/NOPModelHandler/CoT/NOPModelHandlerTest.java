package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class NOPModelHandlerTest {

    // -------------------------------------------------------------------------
    // Minimal stub implementation of the Context interface required for tests
    // -------------------------------------------------------------------------
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for these tests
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
            return new HashMap<>(propertyMap);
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

    // -------------------------------------------------------------------------
    // 1. Public API extraction (for documentation purpose)
    // -------------------------------------------------------------------------
    // public NOPModelHandler(Context context)
    // public static NOPModelHandler makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext interpretationContext, Model model)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void constructor_shouldStoreContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Context passed to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void makeInstance_shouldCreateHandlerWithSameContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Factory method must preserve the supplied Context", ctx, handler.getContext());
    }

    @Test
    public void handle_shouldLeaveModelAndMicUnchanged() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a dummy object to verify stack is untouched
        Object dummy = new Object();
        mic.pushObject(dummy);
        int stackSizeBefore = mic.getObjectStack().size();

        Model model = new Model(); // fresh model, not handled
        assertFalse("Model should start as not handled", model.isHandled());

        NOPModelHandler handler = new NOPModelHandler(ctx);
        handler.handle(mic, model); // no exception expected

        // Verify that the model state has not been altered
        assertFalse("handle() must not mark the model as handled", model.isHandled());

        // Verify that the MIC object stack is unchanged
        assertEquals("Object stack size must stay the same after handle()", stackSizeBefore, mic.getObjectStack().size());
        assertSame("Top of object stack must be the same object after handle()", dummy, mic.peekObject());
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void handle_withNullParameters_shouldNotThrow() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        try {
            handler.handle(null, null); // method does nothing, should accept nulls
        } catch (Exception e) {
            fail("handle(null, null) must not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void handle_withAlreadyHandledModel_shouldLeaveStateUnchanged() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        model.markAsHandled(); // set handled flag before invoking handle()
        assertTrue("Pre‑condition: model must be marked as handled", model.isHandled());

        NOPModelHandler handler = new NOPModelHandler(ctx);
        handler.handle(mic, model);

        // The handler must not change the flag back to false
        assertTrue("handle() must not modify an already handled model", model.isHandled());
    }

    // -------------------------------------------------------------------------
    // Additional sanity test: toString should delegate to ModelHandlerBase implementation
    // -------------------------------------------------------------------------

    @Test
    public void toString_shouldReturnNonNullString() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        String s = handler.toString();
        assertNotNull("toString() must never return null", s);
        assertFalse("toString() should contain class name", s.trim().isEmpty());
    }
}
