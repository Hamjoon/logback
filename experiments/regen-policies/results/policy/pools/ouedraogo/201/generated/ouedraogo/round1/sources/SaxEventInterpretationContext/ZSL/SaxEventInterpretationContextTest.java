package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /**
     * A very small {@link Context} implementation that only supports the
     * property‑related methods required by the tests.
     */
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

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests – they are
        // implemented with minimal stubs so that the class can be instantiated.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return null; }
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
        @Override public void addSubstitutionProperty(String key, String value) { putProperty(key, value); }
    }

    /**
     * Subclass of {@link SaxEventInterpretationContext} that captures calls to
     * {@code addError}. This avoids the need for a real {@link StatusManager}
     * implementation while still allowing us to verify that the error handling
     * path is exercised.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {
        String lastErrorMessage;
        Throwable lastErrorThrowable;

        TestInterpretationContext(Context context) {
            super(context, null);
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = ex;
        }
    }

    // -----------------------------------------------------------------
    //  Constructor / getSaxEventInterpreter()
    // -----------------------------------------------------------------
    @Test
    public void testConstructorAndGetter() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull("Interpreter should be null when constructed with null", ic.getSaxEventInterpreter());
        assertSame("Context stored in the base class must be the one supplied",
                ctx, ic.getContext());
    }

    // -----------------------------------------------------------------
    //  Model stack handling
    // -----------------------------------------------------------------
    @Test
    public void testModelStackOperations() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        // initially empty
        assertTrue("Stack must be empty initially", ic.isModelStackEmpty());
        assertNull("peekModel on empty stack must return null", ic.peekModel());

        // push a model
        Model model = new Model();
        ic.pushModel(model);
        assertFalse("Stack must not be empty after push", ic.isModelStackEmpty());
        assertSame("peekModel must return the model that was pushed", model, ic.peekModel());

        // copy of stack must be a different object but contain the same element
        Stack<Model> copy = ic.getCopyOfModelStack();
        assertNotSame("Copy must be a different Stack instance", ic.getCopyOfModelStack(), copy);
        assertEquals("Copy must contain exactly one element", 1, copy.size());
        assertSame("Element in the copy must be the same model instance", model, copy.peek());

        // pop and verify
        Model popped = ic.popModel();
        assertSame("popModel must return the same model that was pushed", model, popped);
        assertTrue("Stack must be empty after pop", ic.isModelStackEmpty());
    }

    // -----------------------------------------------------------------
    //  addSubstitutionProperty – unsupported operation
    // -----------------------------------------------------------------
    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionPropertyThrows() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        ic.addSubstitutionProperty("key", "value");
    }

    // -----------------------------------------------------------------
    //  getProperty – delegation to Context
    // -----------------------------------------------------------------
    @Test
    public void testGetPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertEquals("Property must be fetched from the underlying Context",
                "myValue", ic.getProperty("myKey"));
    }

    // -----------------------------------------------------------------
    //  getCopyOfPropertyMap – returns null as per implementation
    // -----------------------------------------------------------------
    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull("Method is specified to return null", ic.getCopyOfPropertyMap());
    }

    // -----------------------------------------------------------------
    //  subst – happy path (variable substitution)
    // -----------------------------------------------------------------
    @Test
    public void testSubstReplacesVariables() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("name", "Logback");
        TestInterpretationContext ic = new TestInterpretationContext(ctx);

        String input = "Welcome to ${name}!";
        String expected = "Welcome to Logback!";

        String result = ic.subst(input);
        assertEquals("Variable substitution must be performed", expected, result);
        assertNull("No error should be recorded for a successful substitution", ic.lastErrorMessage);
    }

    // -----------------------------------------------------------------
    //  subst – null input returns null
    // -----------------------------------------------------------------
    @Test
    public void testSubstWithNullInput() {
        SimpleContext ctx = new SimpleContext();
        TestInterpretationContext ic = new TestInterpretationContext(ctx);
        assertNull("subst(null) must return null", ic.subst(null));
    }

    // -----------------------------------------------------------------
    //  subst – error handling (OptionHelper throws ScanException)
    // -----------------------------------------------------------------
    @Test
    public void testSubstHandlesScanException() {
        SimpleContext ctx = new SimpleContext();
        TestInterpretationContext ic = new TestInterpretationContext(ctx);

        // An unterminated variable reference triggers a ScanException in OptionHelper
        String malformed = "Value is ${unclosed";
        String result = ic.subst(malformed);

        // The original value must be returned unchanged
        assertEquals("When substitution fails, original string must be returned", malformed, result);
        // And an error message must have been captured via addError
        assertNotNull("addError should have been called", ic.lastErrorMessage);
        assertTrue("Error message should contain the problematic string",
                ic.lastErrorMessage.contains(malformed));
        assertNotNull("The recorded throwable must be a ScanException or IllegalArgumentException",
                ic.lastErrorThrowable);
        assertTrue("Throwable must be of type ScanException or IllegalArgumentException",
                ic.lastErrorThrowable instanceof ScanException ||
                ic.lastErrorThrowable instanceof IllegalArgumentException);
    }
}
