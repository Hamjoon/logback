package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NOPModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Static factory method {@code makeInstance}</li>
 *   <li>Method {@code handle} – normal use and edge cases (null arguments)</li>
 * </ul>
 *
 * A minimal in‑test implementation of {@link Context} is provided because the
 * library does not expose a concrete implementation.  The stub implements only
 * the methods required for the tests; all other methods return harmless defaults.
 */
public class NOPModelHandlerTest {

    /** Simple stub implementation of {@link Context}. */
    private static class StubContext implements Context {

        private String name = "stub";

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
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    private StubContext stubContext;
    private ModelInterpretationContext mic;
    private Model model;

    @Before
    public void setUp() {
        stubContext = new StubContext();
        mic = new ModelInterpretationContext(stubContext);
        model = new Model(); // default Model instance
    }

    /** 
     * Test that the public constructor stores the supplied {@link Context}
     * and does not throw.
     */
    @Test
    public void testConstructorStoresContext() {
        NOPModelHandler handler = new NOPModelHandler(stubContext);
        assertNotNull("Handler should not be null", handler);
        assertSame("Context returned by getContext() must be the one supplied",
                stubContext, handler.getContext());
    }

    /** 
     * Test the static factory method {@code makeInstance}.
     * It must return a non‑null instance whose context equals the supplied one.
     */
    @Test
    public void testMakeInstanceCreatesHandler() {
        NOPModelHandler handler = NOPModelHandler.makeInstance(stubContext, null);
        assertNotNull("Factory method should return a handler", handler);
        assertSame("Handler's context must be the supplied context",
                stubContext, handler.getContext());
    }

    /** 
     * Verify that {@code handle} executes without throwing and does not
     * modify the supplied {@link Model}.
     */
    @Test
    public void testHandleDoesNothing() {
        NOPModelHandler handler = new NOPModelHandler(stubContext);
        // Ensure the model is in a known state before the call
        assertFalse("Model should not be marked handled initially", model.isHandled());

        // Call the method under test
        handler.handle(mic, model);

        // After the call the model must remain unchanged
        assertFalse("Model must still be unhandled after handle()", model.isHandled());
    }

    /**
     * Edge‑case test: {@code handle} must tolerate {@code null} arguments.
     * Because the implementation is a no‑op, no exception should be thrown.
     */
    @Test
    public void testHandleAcceptsNullArguments() {
        NOPModelHandler handler = new NOPModelHandler(stubContext);

        // 1. Both arguments null
        try {
            handler.handle(null, null);
        } catch (Exception e) {
            fail("handle(null, null) should not throw, but threw: " + e);
        }

        // 2. Null interpretation context, non‑null model
        try {
            handler.handle(null, model);
        } catch (Exception e) {
            fail("handle(null, model) should not throw, but threw: " + e);
        }

        // 3. Non‑null interpretation context, null model
        try {
            handler.handle(mic, null);
        } catch (Exception e) {
            fail("handle(mic, null) should not throw, but threw: " + e);
        }
    }

    /**
     * Edge‑case test: creating a handler with a {@code null} context should
     * still produce an instance (the base class does not enforce non‑null).
     * The stored context will be {@code null}.
     */
    @Test
    public void testConstructorWithNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNotNull("Handler must be created even with null context", handler);
        assertNull("Stored context should be null", handler.getContext());
    }

    /**
     * Edge‑case test: the factory method should also accept a {@code null}
     * context without failing.
     */
    @Test
    public void testMakeInstanceWithNullContext() {
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, null);
        assertNotNull("Factory should create handler even with null context", handler);
        assertNull("Handler's context must be null", handler.getContext());
    }
}
