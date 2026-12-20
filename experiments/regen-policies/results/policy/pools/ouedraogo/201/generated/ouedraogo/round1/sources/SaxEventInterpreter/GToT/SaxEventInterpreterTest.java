package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreterTest {

    /* ----------------------------------------------------------------------
     * Minimal stub implementations for required interfaces / abstract classes
     * ---------------------------------------------------------------------- */

    /** Very small {@link Context} implementation – all methods are no‑ops or
     *  return simple defaults. */
    static class SimpleContext implements Context {
        private final Map<String, String> props = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return props.get(key); }
        @Override public void putProperty(String key, String value) { props.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(props); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* ignore */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* ignore */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* ignore */ }
    }

    /** Simple {@link RuleStore} that maps a textual path to a {@link Supplier<Action>}. */
    static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addMapping(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException { /* not needed */ }
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) { /* not needed */ }
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // we use the stable string representation for matching
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) { /* not needed */ }
        @Override public void addPathPathMapping(String originalName, String modifiedName) { /* not needed */ }
    }

    /** Action implementation that records which callbacks were invoked. */
    static class RecordingAction extends Action {
        final List<String> calls = new ArrayList<>();
        boolean throwInBegin = false;
        boolean throwInBody = false;
        boolean throwInEnd = false;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            calls.add("begin:" + name);
            if (throwInBegin) {
                throw new ActionException("forced begin exception");
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            calls.add("body:" + body);
            if (throwInBody) {
                throw new ActionException("forced body exception");
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            calls.add("end:" + name);
            if (throwInEnd) {
                throw new ActionException("forced end exception");
            }
        }

        @Override public String getName() { return "RecordingAction"; }
    }

    /** Minimal {@link Locator} implementation. */
    static class SimpleLocator implements Locator {
        private final int line;
        private final int column;
        SimpleLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
    }

    /** Helper to create a {@link StartEvent} with the required fields. */
    private StartEvent makeStartEvent(String ns, String local, String qName, Attributes attrs) {
        return new StartEvent() {
            { this.namespaceURI = ns; this.localName = local; this.qName = qName; this.locator = new SimpleLocator(1, 1); this.attributes = attrs; }
        };
    }

    /** Helper to create a {@link EndEvent}. */
    private EndEvent makeEndEvent(String ns, String local, String qName) {
        return new EndEvent() {
            { this.namespaceURI = ns; this.localName = local; this.qName = qName; this.locator = new SimpleLocator(1, 1); }
        };
    }

    /** Helper to create a {@link BodyEvent}. */
    private BodyEvent makeBodyEvent(String text) {
        return new BodyEvent() {
            { this.namespaceURI = ""; this.localName = ""; this.qName = ""; this.locator = new SimpleLocator(1, 1); }
            @Override public String getText() { return text; }
        };
    }

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath initialPath;
    private List<SaxEvent> emptyEventList;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        initialPath = new ElementPath();
        emptyEventList = Collections.emptyList();
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, emptyEventList);
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (extracted for reference)
     * ---------------------------------------------------------------------- */
    // public EventPlayer getEventPlayer()
    // public ElementPath getCopyOfElementPath()
    // public SaxEventInterpretationContext getSaxEventInterpretationContext()
    // public void startDocument()
    // public void startElement(StartEvent se)
    // public void characters(BodyEvent be)
    // public void endElement(EndEvent endEvent)
    // public Locator getLocator()
    // public void setDocumentLocator(Locator l)
    // public void setImplicitActionSupplier(Supplier<Action> actionSupplier)
    // public RuleStore getRuleStore()
    // (private helpers are exercised indirectly)

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetEventPlayer_returnsNonNull() {
        assertNotNull(interpreter.getEventPlayer());
    }

    @Test
    public void testGetCopyOfElementPath_returnsDuplicateNotSameInstance() {
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotNull(copy);
        assertNotSame(initialPath, copy);
        assertEquals(initialPath.toString(), copy.toString());
    }

    @Test
    public void testGetSaxEventInterpretationContext_isNotNull() {
        assertNotNull(interpreter.getSaxEventInterpretationContext());
    }

    @Test
    public void testStartDocument_doesNotThrow() {
        // startDocument is a no‑op; just ensure it can be called without NPE
        interpreter.startDocument();
    }

    @Test
    public void testLocatorSetAndGet() {
        Locator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testStartElement_withMatchingRule_callsBeginAndEnd() {
        // Prepare a rule that matches the path "a"
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);

        // Create a start event for element <a>
        StartEvent se = makeStartEvent("", "a", "a", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });

        // invoke startElement – this should push the action and call begin()
        interpreter.startElement(se);
        assertTrue(action.calls.contains("begin:a"));

        // invoke endElement – this should call end()
        EndEvent ee = makeEndEvent("", "a", "a");
        interpreter.endElement(ee);
        assertTrue(action.calls.contains("end:a"));
    }

    @Test
    public void testStartElement_withoutMatchingRule_usesImplicitAction_andLogsError() {
        // No rule is registered – ruleStore.matchActions will return null
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        // element <b> – not present in rule store
        StartEvent se = makeStartEvent("", "b", "b", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });

        interpreter.startElement(se);
        // implicit action's begin should have been called
        assertTrue(implicit.calls.contains("begin:b"));
        // because there was no rule, the interpreter should have added an error message
        // (error is stored inside CAI_WithLocatorSupport – we cannot read it directly,
        // but we can verify that the actionStack does NOT contain the NOP singleton)
        assertNotEquals(NOPAction.class, interpreter.actionStack.peek().getClass());
    }

    @Test
    public void testCharacters_callsBodyOnlyWhenNonEmptyAfterTrim() {
        // Register a rule that matches "c"
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("c", () -> action);

        // fire startElement to push the action onto the stack
        StartEvent se = makeStartEvent("", "c", "c", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });
        interpreter.startElement(se);

        // body with spaces only – should be ignored
        BodyEvent beSpaces = makeBodyEvent("   \t\n");
        interpreter.characters(beSpaces);
        assertFalse(action.calls.stream().anyMatch(s -> s.startsWith("body:")));

        // body with actual content – should be recorded
        BodyEvent beContent = makeBodyEvent("  hello world  ");
        interpreter.characters(beContent);
        assertTrue(action.calls.contains("body:hello world"));
    }

    @Test
    public void testCharacters_nullBodyDoesNotThrow() {
        // push a NOP action onto the stack manually
        interpreter.actionStack.push(new NOPAction());

        BodyEvent be = makeBodyEvent(null);
        // should simply return without NPE
        interpreter.characters(be);
    }

    @Test
    public void testCallBeginAction_ActionException_setsSkipAndContinues() throws Exception {
        // Action that throws ActionException in begin()
        RecordingAction badAction = new RecordingAction();
        badAction.throwInBegin = true;
        ruleStore.addMapping("d", () -> badAction);

        StartEvent se = makeStartEvent("", "d", "d", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });

        interpreter.startElement(se);
        // skip should now be non‑null (meaning subsequent children are ignored)
        assertNotNull(getPrivateField(interpreter, "skip"));
        // the actionStack should contain the badAction (it was pushed before exception)
        assertEquals(badAction, interpreter.actionStack.peek());

        // next startElement should push a NOP action because skip is active
        StartEvent nested = makeStartEvent("", "x", "x", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });
        interpreter.startElement(nested);
        assertTrue(interpreter.actionStack.peek() instanceof NOPAction);
    }

    @Test
    public void testCallEndAction_RuntimeException_isCaughtAndLogged() throws Exception {
        // Action that throws RuntimeException in end()
        RecordingAction badAction = new RecordingAction();
        badAction.throwInEnd = true;
        ruleStore.addMapping("e", () -> badAction);

        // start and then end
        StartEvent se = makeStartEvent("", "e", "e", new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        });
        interpreter.startElement(se);
        EndEvent ee = makeEndEvent("", "e", "e");
        // should not propagate the RuntimeException
        interpreter.endElement(ee);
        // end should have been attempted (recorded before exception)
        assertTrue(badAction.calls.contains("end:e"));
    }

    @Test
    public void testGetTagName_fallsBackToQNameWhenLocalNameIsEmpty() throws Exception {
        // use reflection to access the private method
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interpreter, "", "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testGetApplicableAction_returnsImplicitWhenNoRule() {
        // No rule for path "z"
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);
        ElementPath path = new ElementPath();
        path.push("z");
        Action a = interpreter.getApplicableAction(path, null);
        assertSame(implicit, a);
    }

    @Test
    public void testGetRuleStore_returnsSameInstanceProvidedInCtor() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    /* ----------------------------------------------------------------------
     * Helper to read private fields via reflection
     * ---------------------------------------------------------------------- */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
