package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (method signatures & return values)</li>
 *   <li>Normal usage scenarios</li>
 *   <li>Edge‑case behaviours (empty stacks, null arguments, exception handling)</li>
 *   <li>Interaction with a minimal {@link Context} implementation</li>
 * </ul>
 *
 * No external mocking frameworks are used – all required objects are built
 * from the APIs that are part of the supplied source snippets.
 */
public class SaxEventInterpretationContextTest {

    /**
     * A very small {@link Context} implementation used only for the purpose of
     * these unit tests.  It stores properties in a map and returns {@code null}
     * for all other methods that are not needed by the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods to build the objects used in many tests               */
    /* --------------------------------------------------------------------- */

    private SaxEventInterpretationContext newContext() {
        SimpleContext ctx = new SimpleContext();
        // The interpreter argument is not used inside the class under test,
        // therefore we can safely pass {@code null}.
        return new SaxEventInterpretationContext(ctx, null);
    }

    private Model newModel(String tag) {
        // The concrete Model class is not abstract, we can instantiate it directly.
        Model m = new Model() {
            // all abstract methods are already implemented in Model; we just need an instance.
        };
        m.setTag(tag);
        return m;
    }

    /* --------------------------------------------------------------------- */
    /*  1. Constructor & accessor                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorStoresContextAndInterpreter() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpreter interpreter = null; // null is acceptable for this class
        SaxEventInterpretationContext ic = new SaxEventInterpretContext(ctx, interpreter);

        assertSame("The stored context must be the one passed to the constructor",
                ctx, ic.getContext());
        assertSame("The stored interpreter must be the one passed to the constructor",
                interpreter, ic.getSaxEventInterpreter());
    }

    /* --------------------------------------------------------------------- */
    /*  2. Model‑stack related methods                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void modelStackIsInitiallyEmpty() {
        SaxEventInterpretationContext ic = newContext();
        assertTrue("A newly created context must have an empty model stack",
                ic.isModelStackEmpty());
        assertNull("peekModel() on an empty stack must return null",
                ic.peekModel());
    }

    @Test
    public void pushPeekAndPopModelWorkInLIFOOrder() {
        SaxEventInterpretationContext ic = newContext();
        Model m1 = newModel("first");
        Model m2 = newModel("second");

        ic.pushModel(m1);
        ic.pushModel(m2);

        assertFalse("Stack must not be empty after pushes", ic.isModelStackEmpty());

        // peek should see the last pushed element without removing it
        assertSame("peekModel() must return the top element", m2, ic.peekModel());

        // pop must remove and return the top element
        assertSame("popModel() must return the top element", m2, ic.popModel());
        assertSame("After one pop, peek should now return the previous element", m1, ic.peekModel());

        // final pop leaves the stack empty
        assertSame("Second pop returns the remaining element", m1, ic.popModel());
        assertTrue("Stack must be empty after popping all elements", ic.isModelStackEmpty());
    }

    @Test(expected = java.util.EmptyStackException.class)
    public void popModelOnEmptyStackThrowsException() {
        SaxEventInterpretationContext ic = newContext();
        ic.popModel(); // should throw EmptyStackException
    }

    @Test
    public void getCopyOfModelStackIsIndependentFromOriginal() {
        SaxEventInterpretationContext ic = newContext();
        Model m = newModel("copyTest");
        ic.pushModel(m);

        Stack<Model> copy = ic.getCopyOfModelStack();

        // The copy must contain the same element but be a different Stack instance
        assertNotSame("Copy must be a different Stack object", ic.getCopyOfModelStack(), copy);
        assertEquals("Copy must have the same size as original", 1, copy.size());
        assertSame("Element inside copy must be the same model instance", m, copy.peek());

        // Modifying the original stack must not affect the copy
        ic.pushModel(newModel("another"));
        assertEquals("Copy size must stay unchanged after original is modified", 1, copy.size());
    }

    /* --------------------------------------------------------------------- */
    /*  3. Property handling                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        assertEquals("getProperty() must return the value stored in the context",
                "myValue", ic.getProperty("myKey"));
        assertNull("Request for an unknown key must return null", ic.getProperty("unknown"));
    }

    @Test
    public void getCopyOfPropertyMapReturnsNullAsImplemented() {
        SaxEventInterpretationContext ic = newContext();
        assertNull("The method is deliberately implemented to return null", ic.getCopyOfPropertyMap());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Variable substitution (subst)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void substReturnsNullWhenInputIsNull() {
        SaxEventInterpretationContext ic = newContext();
        assertNull("subst(null) must return null", ic.subst(null));
    }

    @Test
    public void substReplacesKnownVariableUsingContextProperties() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("host", "localhost");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        String result = ic.subst("http://${host}:8080");
        assertEquals("Variable ${host} must be substituted with the context property",
                "http://localhost:8080", result);
    }

    @Test
    public void substLeavesUnknownVariableUnchanged() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        String input = "value=${unknown}";
        String result = ic.subst(input);
        // OptionHelper leaves the placeholder unchanged when the property is not found
        assertEquals("Unknown variables must be left as‑is", input, result);
    }

    @Test
    public void substHandlesIllegalArgumentExceptionGracefully() {
        // An illegal variable syntax such as an unclosed "${" triggers an IllegalArgumentException
        // inside OptionHelper. The method should catch it, log an error and return the original value.
        SaxEventInterpretationContext ic = newContext();

        String malformed = "prefix${";
        String result = ic.subst(malformed);

        assertEquals("When substitution fails, the original string must be returned",
                malformed, result);
        // No exception should escape the method – the test would fail otherwise.
    }

    /* --------------------------------------------------------------------- */
    /*  5. getSaxEventInterpreter()                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void getSaxEventInterpreterReturnsConstructorArgument() {
        SimpleContext ctx = new SimpleContext();
        // Minimal stub: the constructor of SaxEventInterpreter requires many arguments,
        // but for this test we only need an instance to be stored and returned.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, null, null, null);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertSame("getSaxEventInterpreter() must return the interpreter supplied at construction",
                interpreter, ic.getSaxEventInterpreter());
    }
}
