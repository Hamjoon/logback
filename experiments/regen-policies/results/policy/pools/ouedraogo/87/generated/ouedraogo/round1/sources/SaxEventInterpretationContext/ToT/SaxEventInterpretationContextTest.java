package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpretationContext}.
 *
 * The tests are written without any external mocking framework – real
 * implementations (or very small test‑doubles) are created for the
 * {@link Context}, {@link SaxEventInterpreter}, {@link RuleStore},
 * {@link ElementPath} and {@link SaxEvent} types that are required only for
 * object construction.
 *
 * The suite covers:
 * <ul>
 *   <li>stack handling (push / pop / peek / empty checks)</li>
 *   <li>copying of the model stack</li>
 *   <li>property delegation to the {@link Context}</li>
 *   <li>variable substitution (happy path, ScanException and IllegalArgumentException)</li>
 *   <li>accessor methods (interpreter getter, copy of property map)</li>
 * </ul>
 */
public class SaxEventInterpretationContextTest {

    /* --------------------------------------------------------------------- *
     *  Minimal test‑doubles required to instantiate the class under test.   *
     * --------------------------------------------------------------------- */

    /** Simple in‑memory {@link Context} implementation. */
    private static class SimpleContext implements Context {

        private final Map<String, String> props = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return props.get(key); }
        @Override public void putProperty(String key, String value) { props.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(props);
        }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // PropertyContainer default method addSubstitutionProperties is fine.
    }

    /** Empty stub for {@link RuleStore}. */
    private static class StubRuleStore extends RuleStore {
        public StubRuleStore() { super(); }
    }

    /** Empty stub for {@link ElementPath}. */
    private static class StubElementPath extends ElementPath {
        public StubElementPath() { super(); }
    }

    /** Empty stub for {@link SaxEvent}. */
    private static class StubSaxEvent extends SaxEvent {
        public StubSaxEvent() { super(); }
    }

    /** Minimal {@link SaxEventInterpreter} that does nothing but hold the context. */
    private static class StubSaxEventInterpreter extends SaxEventInterpreter {
        public StubSaxEventInterpreter(Context context) {
            super(context, new StubRuleStore(), new StubElementPath(),
                  Collections.emptyList());
        }
        @Override public EventPlayer getEventPlayer() { return null; }
        @Override public ElementPath getCopyOfElementPath() { return null; }
        @Override public SaxEventInterpretationContext getSaxEventInterpretationContext() { return null; }
        @Override public void startDocument() {}
        @Override public void startElement(StartEvent se) {}
        @Override public void characters(BodyEvent be) {}
        @Override public void endElement(EndEvent endEvent) {}
        @Override public Locator getLocator() { return null; }
        @Override public void setDocumentLocator(Locator l) {}
        @Override public void setImplicitActionSupplier(Supplier<Action> actionSupplier) {}
        @Override public RuleStore getRuleStore() { return null; }
    }

    /**
     * Subclass of {@link SaxEventInterpretationContext} that captures calls to
     * {@link #addError(String, Throwable)} so that we can assert that error
     * handling works.
     */
    private static class TestableInterpretationContext extends SaxEventInterpretationContext {
        private final List<String> errorMessages = new ArrayList<>();
        private final List<Throwable> errorCauses = new ArrayList<>();

        public TestableInterpretationContext(Context ctx, SaxEventInterpreter interpreter) {
            super(ctx, interpreter);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
            errorCauses.add(ex);
        }

        public List<String> getErrorMessages() { return errorMessages; }
        public List<Throwable> getErrorCauses()   { return errorCauses; }
    }

    /* --------------------------------------------------------------------- *
     *                         Helper factory methods                        *
     * --------------------------------------------------------------------- */

    private static TestableInterpretationContext createContext() {
        SimpleContext ctx = new SimpleContext();
        StubSaxEventInterpreter interpreter = new StubSaxEventInterpreter(ctx);
        return new TestableInterpretationContext(ctx, interpreter);
    }

    /* --------------------------------------------------------------------- *
     *                              Test cases                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testModelStackOperations_andCopy() {
        TestableInterpretationContext ic = createContext();

        // initially empty
        assertTrue("stack should be empty initially", ic.isModelStackEmpty());
        assertNull("peek on empty stack must return null", ic.peekModel());

        // push a model
        Model m1 = new Model();
        ic.pushModel(m1);
        assertFalse("stack not empty after push", ic.isModelStackEmpty());
        assertSame("peek should return the pushed model", m1, ic.peekModel());

        // push another model
        Model m2 = new Model();
        ic.pushModel(m2);
        assertSame("peek should now return the second model", m2, ic.peekModel());

        // pop returns LIFO order
        Model popped = ic.popModel();
        assertSame("pop should return the last pushed model", m2, popped);
        assertSame("peek after pop should return the first model", m1, ic.peekModel());

        // copy of stack should be independent
        Stack<Model> copy = ic.getCopyOfModelStack();
        assertThat("copy must contain exactly one element", copy, hasSize(1));
        assertSame("copy's element should be the original model", m1, copy.peek());

        // modify original stack and ensure copy is unchanged
        ic.popModel(); // now empty
        assertTrue("original stack should be empty after popping all", ic.isModelStackEmpty());
        assertFalse("copy should still contain the element", copy.isEmpty());
    }

    @Test
    public void testGetSaxEventInterpreter_returnsSameInstance() {
        TestableInterpretationContext ic = createContext();
        SaxEventInterpreter interpreter = ic.getSaxEventInterpreter();
        assertNotNull("interpreter must not be null", interpreter);
        assertSame("getter must return the interpreter passed to the constructor",
                interpreter, ic.getSaxEventInterpreter());
    }

    @Test
    public void testGetProperty_delegatesToContext() {
        TestableInterpretationContext ic = createContext();
        SimpleContext ctx = (SimpleContext) ic.getContext();

        ctx.putProperty("myKey", "myValue");
        assertEquals("property should be fetched from the context",
                "myValue", ic.getProperty("myKey"));
        assertNull("unknown key must return null", ic.getProperty("unknown"));
    }

    @Test
    public void testGetCopyOfPropertyMap_returnsNullAsImplemented() {
        TestableInterpretationContext ic = createContext();
        assertNull("method is deliberately unimplemented and returns null",
                ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubst_happyPath_usesContextProperties() {
        TestableInterpretationContext ic = createContext();
        SimpleContext ctx = (SimpleContext) ic.getContext();

        ctx.putProperty("host", "localhost");
        String input = "http://${host}:8080/app";
        String expected = "http://localhost:8080/app";

        assertEquals("variables must be substituted from the context",
                expected, ic.subst(input));
    }

    @Test
    public void testSubst_nullInput_returnsNull() {
        TestableInterpretationContext ic = createContext();
        assertNull("null input must be returned as null", ic.subst(null));
    }

    @Test
    public void testSubst_whenOptionHelperThrowsScanException_returnsOriginalAndLogsError() {
        TestableInterpretationContext ic = createContext();
        // The malformed variable triggers a ScanException inside OptionHelper
        String malformed = "value=${unclosed";
        String result = ic.subst(malformed);

        assertEquals("original value must be returned when substitution fails",
                malformed, result);

        List<String> errors = ic.getErrorMessages();
        assertThat("an error must have been recorded", errors, hasSize(1));
        assertThat(errors.get(0), containsString(malformed));
        assertThat(ic.getErrorCauses().get(0), instanceOf(ScanException.class));
    }

    @Test
    public void testSubst_whenPropertyLookupThrowsIllegalArgumentException() {
        // Context that deliberately throws IllegalArgumentException for a specific key
        Context badContext = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) {
                if ("bad".equals(key)) {
                    throw new IllegalArgumentException("bad key");
                }
                return null;
            }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return "badContext"; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        StubSaxEventInterpreter interpreter = new StubSaxEventInterpreter(badContext);
        TestableInterpretationContext ic = new TestableInterpretationContext(badContext, interpreter);

        String input = "value=${bad}";
        String result = ic.subst(input);

        // substitution fails, original string is returned
        assertEquals("original value must be returned when IllegalArgumentException occurs",
                input, result);

        // error logging must have captured the exception
        assertThat("exactly one error should be recorded", ic.getErrorMessages(), hasSize(1));
        assertThat(ic.getErrorMessages().get(0), containsString(input));
        assertThat(ic.getErrorCauses().get(0), instanceOf(IllegalArgumentException.class));
    }
}
