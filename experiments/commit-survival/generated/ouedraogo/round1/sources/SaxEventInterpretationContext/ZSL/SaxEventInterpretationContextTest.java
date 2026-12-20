package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /** Simple in‑memory Context implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        // --- the remaining Context methods are not needed for the current test suite.
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal stub for SaxEventInterpreter – the class under test never calls any method on it. */
    private static class DummyInterpreter extends SaxEventInterpreter {
        public DummyInterpreter() {
            super(null, null, null, Collections.emptyList());
        }
    }

    /** Subclass that deliberately throws an IllegalArgumentException from getProperty()
     *  to exercise the error handling path inside {@link SaxEventInterpretationContext#subst(String)}. */
    private static class FaultyPropertyContext extends SaxEventInterpretationContext {
        public FaultyPropertyContext(Context ctx, SaxEventInterpreter sei) {
            super(ctx, sei);
        }

        @Override
        public String getProperty(String key) {
            throw new IllegalArgumentException("forced failure");
        }
    }

    @Test
    public void testConstructorAndGetter() {
        SimpleContext ctx = new SimpleContext();
        DummyInterpreter interpreter = new DummyInterpreter();

        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        // the interpreter we passed should be returned unchanged
        assertSame(interpreter, ic.getSaxEventInterpreter());

        // the ContextAwareBase part should hold the same context instance
        assertSame(ctx, ic.getContext());
    }

    @Test
    public void testModelStackOperations() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        // initially empty
        assertTrue(ic.isModelStackEmpty());
        assertNull(ic.peekModel());

        Model m1 = new Model();
        Model m2 = new Model();

        ic.pushModel(m1);
        assertFalse(ic.isModelStackEmpty());
        assertSame(m1, ic.peekModel());

        ic.pushModel(m2);
        assertSame(m2, ic.peekModel());

        // verify copy of stack preserves order (bottom -> top)
        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals(2, copy.size());
        assertSame(m1, copy.get(0));
        assertSame(m2, copy.get(1));

        // pop should return the top element
        Model popped = ic.popModel();
        assertSame(m2, popped);
        assertSame(m1, ic.peekModel());

        // after popping the last element the stack becomes empty
        ic.popModel();
        assertTrue(ic.isModelStackEmpty());
        assertNull(ic.peekModel());
    }

    @Test
    public void testPropertyDelegation() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");

        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertEquals("myValue", ic.getProperty("myKey"));
        // unknown key should return null (delegated to the context)
        assertNull(ic.getProperty("unknown"));
    }

    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull(ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubstWithNullInput() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull(ic.subst(null));
    }

    @Test
    public void testSubstSuccessfulVariableReplacement() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("name", "World");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        String input = "Hello ${name}!";
        String result = ic.subst(input);

        assertEquals("Hello World!", result);
    }

    @Test
    public void testSubstHandlesExceptionFromPropertyLookup() {
        SimpleContext ctx = new SimpleContext();
        FaultyPropertyContext ic = new FaultyPropertyContext(ctx, null);

        String input = "value ${bad}";
        // Because the overridden getProperty throws IllegalArgumentException,
        // the method should catch it and simply return the original string.
        String result = ic.subst(input);
        assertEquals(input, result);
    }

    @Test
    public void testSubstHandlesScanException() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        // An unclosed variable reference triggers a ScanException inside OptionHelper
        String malformed = "Hello ${unclosed";
        String result = ic.subst(malformed);
        // The method should return the original value when a ScanException occurs
        assertEquals(malformed, result);
    }
}
