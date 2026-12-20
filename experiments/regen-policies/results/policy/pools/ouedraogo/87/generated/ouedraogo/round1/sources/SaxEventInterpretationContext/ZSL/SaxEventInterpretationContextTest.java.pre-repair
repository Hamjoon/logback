package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /** Simple in‑memory Context implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        // The remaining Context methods are not needed for the current tests.
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal SaxEventInterpreter – we only need an instance, no behaviour is exercised. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        DummySaxEventInterpreter(Context context) {
            super(context, null, null, Collections.emptyList());
        }
    }

    @Test
    public void testConstructorAndGetter() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertSame("Interpreter should be returned unchanged", interpreter, ic.getSaxEventInterpreter());
        // ContextAwareBase stores the context in a protected field; getContext() is inherited.
        assertSame("Context should be stored correctly", ctx, ic.getContext());
    }

    @Test
    public void testModelStackOperations() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertTrue("Stack should be empty initially", ic.isModelStackEmpty());
        assertNull("peekModel on empty stack returns null", ic.peekModel());

        Model model = new Model();
        ic.pushModel(model);

        assertFalse("Stack should not be empty after push", ic.isModelStackEmpty());
        assertSame("peekModel should return the pushed model", model, ic.peekModel());

        // copy of stack should contain exactly the same element
        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals("Copy stack size", 1, copy.size());
        assertSame("Copy stack element", model, copy.peek());

        Model popped = ic.popModel();
        assertSame("popModel should return the same model", model, popped);
        assertTrue("Stack should be empty after pop", ic.isModelStackEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionPropertyThrows() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);
        ic.addSubstitutionProperty("key", "value");
    }

    @Test
    public void testGetPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");

        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertEquals("Property should be fetched from the underlying context",
                "myValue", ic.getProperty("myKey"));
        assertNull("Unknown property should return null", ic.getProperty("unknown"));
    }

    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);
        assertNull("Method is defined to return null", ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubstHandlesNull() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);
        assertNull("subst(null) must return null", ic.subst(null));
    }

    @Test
    public void testSubstPerformsVariableReplacement() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("name", "Logback");
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        String result = ic.subst("Welcome to ${name}!");
        assertEquals("Variable should be replaced by property value", "Welcome to Logback!", result);
    }

    @Test
    public void testSubstReturnsOriginalWhenSubstitutionFails() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        // malformed variable reference – OptionHelper is expected to throw ScanException
        String malformed = "This is ${unclosed";
        String result = ic.subst(malformed);
        assertEquals("When substitution fails, original string must be returned", malformed, result);
    }

    @Test
    public void testSubstHandlesIllegalArgumentExceptionGracefully() {
        // Force an IllegalArgumentException by passing a value that triggers
        // OptionHelper's internal validation (e.g., a null key inside the placeholder)
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        // The exact string that causes IllegalArgumentException is not part of the public API,
        // but we can simulate the situation by creating a subclass that overrides subst.
        // Since we must test the real method, we rely on the fact that OptionHelper will
        // treat an empty placeholder as an error and throw IllegalArgumentException.
        String problematic = "Value ${} end";
        String result = ic.subst(problematic);
        assertEquals("On IllegalArgumentException the original value should be returned", problematic, result);
    }
}
