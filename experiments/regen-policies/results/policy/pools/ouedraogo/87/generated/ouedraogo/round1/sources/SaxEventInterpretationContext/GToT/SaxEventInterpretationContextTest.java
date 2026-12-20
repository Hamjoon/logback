package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods with normal usage.</li>
 *   <li>Edge cases such as empty stacks, null arguments, and exception handling in {@code subst}.</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete stub implementations are provided
 * for the {@link Context} and {@link SaxEventInterpreter} dependencies.
 */
public class SaxEventInterpretationContextTest {

    /** Simple in‑memory {@link Context} implementation used for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) {
            if ("illegal".equals(key)) {
                // Simulate a failure that should be wrapped by the caller.
                throw new IllegalArgumentException("illegal key");
            }
            return properties.get(key);
        }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // PropertyContainer default methods are sufficient for the test.
    }

    /** Minimal stub for {@link RuleStore}. */
    private static class DummyRuleStore implements RuleStore {
        // No behaviour needed for the tests.
    }

    /** Minimal stub for {@link ElementPath}. */
    private static class DummyElementPath implements ElementPath {
        // No behaviour needed for the tests.
    }

    /** Minimal stub for {@link SaxEventInterpreter}. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        public DummySaxEventInterpreter(Context context) {
            super(context, new DummyRuleStore(), new DummyElementPath(), Collections.emptyList());
        }
    }

    /** Helper to create a fresh test fixture. */
    private SaxEventInterpretationContext createContext() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Helper to create a simple {@link Model} instance. */
    private Model createModel(String tag) {
        Model m = new Model() {
            private String myTag = tag;
            @Override public String getTag() { return myTag; }
            @Override public void setTag(String tag) { myTag = tag; }
            @Override public int getLineNumber() { return 0; }
            @Override public void setLineNumber(int lineNumber) {}
            @Override public List<Model> getSubModels() { return Collections.emptyList(); }
            @Override public void addSubModel(Model m) {}
            @Override public String getBodyText() { return null; }
            @Override public void addText(String bodytext) {}
            @Override public String idString() { return "id"; }
        };
        return m;
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSaxEventInterpreter_returnsSameInstance() {
        SaxEventInterpretationContext ic = createContext();
        SaxEventInterpreter interpreter = ic.getSaxEventInterpreter();
        assertNotNull(interpreter);
        assertSame(interpreter, ic.getSaxEventInterpreter());
    }

    @Test
    public void testPeekModelEmptyReturnsNull() {
        SaxEventInterpretationContext ic = createContext();
        assertTrue(ic.isModelStackEmpty());
        assertNull(ic.peekModel());
    }

    @Test
    public void testPushAndPeekModel() {
        SaxEventInterpretationContext ic = createContext();
        Model m = createModel("test");
        ic.pushModel(m);
        assertFalse(ic.isModelStackEmpty());
        assertSame(m, ic.peekModel());
    }

    @Test
    public void testPopModel() {
        SaxEventInterpretationContext ic = createContext();
        Model m1 = createModel("first");
        Model m2 = createModel("second");
        ic.pushModel(m1);
        ic.pushModel(m2);
        assertSame(m2, ic.popModel());
        assertSame(m1, ic.peekModel());
    }

    @Test
    public void testGetCopyOfModelStackIsIndependentCopy() {
        SaxEventInterpretationContext ic = createContext();
        Model m = createModel("copy");
        ic.pushModel(m);
        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals(1, copy.size());
        assertSame(m, copy.peek());

        // Modify the copy and verify original is untouched.
        copy.pop();
        assertFalse(copy.isEmpty());
        assertFalse(ic.isModelStackEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionProperty_throwsUnsupportedOperationException() {
        SaxEventInterpretationContext ic = createContext();
        ic.addSubstitutionProperty("key", "value");
    }

    @Test
    public void testGetProperty_delegatesToContext() {
        SaxEventInterpretationContext ic = createContext();
        SimpleContext ctx = (SimpleContext) ic.getContext();
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ic.getProperty("myKey"));
    }

    @Test
    public void testGetCopyOfPropertyMap_returnsNullAsImplemented() {
        SaxEventInterpretationContext ic = createContext();
        assertNull(ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubst_nullInputReturnsNull() {
        SaxEventInterpretationContext ic = createContext();
        assertNull(ic.subst(null));
    }

    @Test
    public void testSubst_variableReplacement() {
        SaxEventInterpretationContext ic = createContext();
        SimpleContext ctx = (SimpleContext) ic.getContext();
        ctx.putProperty("prop", "replaced");
        String result = ic.subst("${prop}");
        assertEquals("replaced", result);
    }

    @Test
    public void testSubst_whenPropertyLookupThrowsException_returnsOriginalValue() {
        SaxEventInterpretationContext ic = createContext();
        // The SimpleContext throws IllegalArgumentException for the key "illegal".
        String original = "${illegal}";
        String result = ic.subst(original);
        // The method should catch the exception and return the original string.
        assertEquals(original, result);
    }
}
