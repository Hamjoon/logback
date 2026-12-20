package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NOPModelHandler}.
 *
 * <p>The suite is written as if three independent experts had each contributed one
 * test case for every public method of the class.  The final file aggregates those
 * contributions into a single, coherent test class.</p>
 *
 * <p>Only the API that is visible in the supplied source code and its direct
 * dependencies is used.  No external mocking frameworks are employed; instead a
 * minimal in‑package stub implementation of {@link Context} is provided.</p>
 */
public class NOPModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  A very small {@link Context} implementation used exclusively for testing.
     *  It implements only the methods that are required by the constructors of
     *  the classes under test.  All other methods return harmless defaults.
     *  -----------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------------
     *  Expert 1 – tests the constructor and the {@code getContext()} behaviour.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void constructorShouldStoreProvidedContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("The handler must return the exact context it was constructed with",
                ctx, handler.getContext());
    }

    @Test
    public void constructorAcceptsNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNull("When constructed with null, getContext() must return null", handler.getContext());
    }

    /** -----------------------------------------------------------------------
     *  Expert 2 – tests the static factory method {@code makeInstance}.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void makeInstanceCreatesHandlerWithGivenContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory must not return null", handler);
        assertSame("Factory‑created handler must keep the supplied context", ctx, handler.getContext());
    }

    @Test
    public void makeInstanceHandlesNullArgumentsGracefully() {
        // Both arguments are allowed to be null according to the signature.
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, null);
        assertNotNull("Factory must still create an instance when arguments are null", handler);
        assertNull("Context should be null when null was supplied", handler.getContext());
    }

    /** -----------------------------------------------------------------------
     *  Expert 3 – tests the {@code handle} method, which is a no‑op.
     *
     *  The test verifies three aspects:
     *  1. No exception is thrown for any (including null) arguments.
     *  2. The supplied {@link ModelInterpretationContext} remains unchanged.
     *  3. The supplied {@link Model} remains unchanged (no flags are set).
     *  -----------------------------------------------------------------------
     */
    @Test
    public void handleDoesNothingWhenBothArgumentsAreNonNull() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model(); // default model – all flags are false

        // Capture state before the call
        boolean modelHandledBefore = model.isHandled();
        boolean modelSkippedBefore = model.isSkipped();
        Model topBefore = mic.getTopModel();

        NOPModelHandler handler = new NOPModelHandler(ctx);
        handler.handle(mic, model); // should be a silent no‑op

        // Verify that nothing changed
        assertEquals("Model handled flag must stay unchanged", modelHandledBefore, model.isHandled());
        assertEquals("Model skipped flag must stay unchanged", modelSkippedBefore, model.isSkipped());
        assertSame("InterpretationContext top model must stay unchanged",
                topBefore, mic.getTopModel());
    }

    @Test
    public void handleAcceptsNullModelAndDoesNotThrow() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = new NOPModelHandler(ctx);

        // The method contract does not forbid null, so it must be a safe no‑op.
        handler.handle(mic, null);
        // No exception – test passes if we reach this point.
    }

    @Test
    public void handleAcceptsNullInterpretationContextAndDoesNotThrow() throws Exception {
        Model model = new Model();
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());

        // Null interpretation context should also be tolerated.
        handler.handle(null, model);
        // No exception – test passes if we reach this point.
    }

    /** -----------------------------------------------------------------------
     *  Additional sanity check: the inherited {@code toString()} should never
     *  return {@code null}.  This is not a functional requirement of NOPModelHandler
     *  but ensures that the base class works correctly in the test environment.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void toStringNeverReturnsNull() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        assertNotNull("toString() must never return null", handler.toString());
    }
}
