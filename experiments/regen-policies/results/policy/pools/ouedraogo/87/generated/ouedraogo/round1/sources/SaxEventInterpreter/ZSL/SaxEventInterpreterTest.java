package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementations for the Logback interfaces that the
     *  interpreter depends on.  They are deliberately tiny – only the
     *  methods required for the tests are implemented.
     *  ----------------------------------------------------------------- */
    static class SimpleStatusManager implements StatusManager {
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) { errors.add(status.getMessage()); }
        // the rest of the interface methods are not used in the tests
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public boolean isErrorFree() { return errors.isEmpty(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
    }

    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple RuleStore that lets tests register a Supplier<Action> for a
     *  concrete ElementPath string. */
    static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            map.put(elementSelector.getElementPath().toString(), actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }

        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Very small Action implementation that records which callbacks were
     *  invoked. */
    static class RecordingAction extends Action {
        final List<String> calls = new ArrayList<>();
        final String nameToThrowOnBegin; // if non‑null, begin throws ActionException

        RecordingAction() { this(null); }

        RecordingAction(String nameToThrowOnBegin) {
            this.nameToThrowOnBegin = nameToThrowOnBegin;
        }

        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            if (nameToThrowOnBegin != null && nameToThrowOnBegin.equals(name)) {
                throw new ActionException("forced exception in begin");
            }
            calls.add("begin:" + name);
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            calls.add("body:" + body);
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            calls.add("end:" + name);
        }
    }

    /** Helper to create a dummy {@link Locator}. Only line/column numbers are
     *  needed for the tests. */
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
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
    }

    /** -----------------------------------------------------------------
     *  Test getTagName – when localName is empty it should fall back to qName.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetTagNameFallback() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new SimpleContext(),
                new SimpleRuleStore(),
                new ElementPath(),
                Collections.emptyList());

        // use reflection to invoke the private method
        try {
            java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
            m.setAccessible(true);
            assertEquals("qNameOnly", m.invoke(interpreter, "", "qNameOnly"));
            assertEquals("local", m.invoke(interpreter, "local", "qName"));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** -----------------------------------------------------------------
     *  Verify that when a rule matches, the corresponding action's begin
     *  and end are called and the action is stored on the stack.
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartAndEndElementWithMatchingAction() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        RecordingAction ra = new RecordingAction();

        // register rule for path "root"
        rs.addRule(new ElementSelector(new ElementPath("root")), () -> ra);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        // create a StartEvent for <root>
        StartEvent start = new StartEvent();
        // use reflection to set fields (they are final in real class, but for test we can use a subclass)
        java.lang.reflect.Field ns = SaxEvent.class.getDeclaredField("namespaceURI");
        java.lang.reflect.Field ln = SaxEvent.class.getDeclaredField("localName");
        java.lang.reflect.Field qn = SaxEvent.class.getDeclaredField("qName");
        java.lang.reflect.Field loc = SaxEvent.class.getDeclaredField("locator");
        ns.setAccessible(true);
        ln.setAccessible(true);
        qn.setAccessible(true);
        loc.setAccessible(true);
        ns.set(start, "");
        ln.set(start, "root");
        qn.set(start, "root");
        loc.set(start, new SimpleLocator(1, 1));

        // set attributes (empty implementation)
        java.lang.reflect.Field atts = StartEvent.class.getDeclaredField("attributes");
        atts.setAccessible(true);
        atts.set(start, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });

        // invoke startElement
        interpreter.startElement(start);

        // inspect private actionStack via reflection
        java.lang.reflect.Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> stack = (Stack<Action>) stackField.get(interpreter);
        assertEquals(1, stack.size());
        assertSame(ra, stack.peek());

        // invoke endElement
        EndEvent end = new EndEvent();
        ns.set(end, "");
        ln.set(end, "root");
        qn.set(end, "root");
        loc.set(end, new SimpleLocator(2, 1));
        interpreter.endElement(end);

        // After popping, stack should be empty
        assertTrue(stack.isEmpty());

        // Verify that the RecordingAction recorded both callbacks
        assertTrue(ra.calls.contains("begin:root"));
        assertTrue(ra.calls.contains("end:root"));
    }

    /** -----------------------------------------------------------------
     *  When no rule matches, the interpreter should push the NOP action and
     *  report an error (the error is stored in the context's status manager).
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartElementWithNoMatchingRule() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // empty – no rules

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        // Prepare a start event for <unknown>
        StartEvent start = new StartEvent();
        java.lang.reflect.Field ns = SaxEvent.class.getDeclaredField("namespaceURI");
        java.lang.reflect.Field ln = SaxEvent.class.getDeclaredField("localName");
        java.lang.reflect.Field qn = SaxEvent.class.getDeclaredField("qName");
        java.lang.reflect.Field loc = SaxEvent.class.getDeclaredField("locator");
        ns.setAccessible(true);
        ln.setAccessible(true);
        qn.setAccessible(true);
        loc.setAccessible(true);
        ns.set(start, "");
        ln.set(start, "unknown");
        qn.set(start, "unknown");
        loc.set(start, new SimpleLocator(10, 5));

        java.lang.reflect.Field atts = StartEvent.class.getDeclaredField("attributes");
        atts.setAccessible(true);
        atts.set(start, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });

        interpreter.startElement(start);

        // The top of the stack must be the NOP singleton
        java.lang.reflect.Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> stack = (Stack<Action>) stackField.get(interpreter);
        assertEquals(1, stack.size());
        assertSame(NOPAction.NOP_ACTION_SINGLETON, stack.peek());

        // Verify that an error message has been recorded
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertFalse(sm.errors.isEmpty());
        assertTrue(sm.errors.get(0).contains("no applicable action for [unknown]"));
    }

    /** -----------------------------------------------------------------
     *  Verify that an implicit action supplier is used when the rule store
     *  does not match a path.
     *  ----------------------------------------------------------------- */
    @Test
    public void testImplicitActionSupplierIsUsed() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // no rules

        RecordingAction implicit = new RecordingAction();
        Supplier<Action> implicitSupplier = () -> implicit;

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        interpreter.setImplicitActionSupplier(implicitSupplier);

        // start <foo>
        StartEvent start = new StartEvent();
        java.lang.reflect.Field ns = SaxEvent.class.getDeclaredField("namespaceURI");
        java.lang.reflect.Field ln = SaxEvent.class.getDeclaredField("localName");
        java.lang.reflect.Field qn = SaxEvent.class.getDeclaredField("qName");
        java.lang.reflect.Field loc = SaxEvent.class.getDeclaredField("locator");
        ns.setAccessible(true);
        ln.setAccessible(true);
        qn.setAccessible(true);
        loc.setAccessible(true);
        ns.set(start, "");
        ln.set(start, "foo");
        qn.set(start, "foo");
        loc.set(start, new SimpleLocator(1, 1));

        java.lang.reflect.Field atts = StartEvent.class.getDeclaredField("attributes");
        atts.setAccessible(true);
        atts.set(start, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });

        interpreter.startElement(start);

        // Ensure the implicit action is on the stack
        java.lang.reflect.Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> stack = (Stack<Action>) stackField.get(interpreter);
        assertEquals(1, stack.size());
        assertSame(implicit, stack.peek());

        // End element should trigger the implicit action's end()
        EndEvent end = new EndEvent();
        ns.set(end, "");
        ln.set(end, "foo");
        qn.set(end, "foo");
        loc.set(end, new SimpleLocator(2, 1));
        interpreter.endElement(end);

        // Verify calls
        assertTrue(implicit.calls.contains("begin:foo"));
        assertTrue(implicit.calls.contains("end:foo"));
    }

    /** -----------------------------------------------------------------
     *  Verify that character data is trimmed and passed to the body's method.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCharactersBodyInvocation() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        RecordingAction ra = new RecordingAction();
        rs.addRule(new ElementSelector(new ElementPath("msg")), () -> ra);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        // Start <msg>
        StartEvent start = new StartEvent();
        java.lang.reflect.Field ns = SaxEvent.class.getDeclaredField("namespaceURI");
        java.lang.reflect.Field ln = SaxEvent.class.getDeclaredField("localName");
        java.lang.reflect.Field qn = SaxEvent.class.getDeclaredField("qName");
        java.lang.reflect.Field loc = SaxEvent.class.getDeclaredField("locator");
        ns.setAccessible(true);
        ln.setAccessible(true);
        qn.setAccessible(true);
        loc.setAccessible(true);
        ns.set(start, "");
        ln.set(start, "msg");
        qn.set(start, "msg");
        loc.set(start, new SimpleLocator(1, 1));

        java.lang.reflect.Field atts = StartEvent.class.getDeclaredField("attributes");
        atts.setAccessible(true);
        atts.set(start, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });

        interpreter.startElement(start);

        // Body event with surrounding whitespace
        BodyEvent body = new BodyEvent();
        java.lang.reflect.Field bodyLoc = SaxEvent.class.getDeclaredField("locator");
        bodyLoc.setAccessible(true);
        bodyLoc.set(body, new SimpleLocator(2, 5));

        java.lang.reflect.Method setText = BodyEvent.class.getDeclaredMethod("append", String.class);
        setText.setAccessible(true);
        // Append text (the real BodyEvent stores text internally; we use reflection to set the private field directly)
        java.lang.reflect.Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);
        textField.set(body, "   hello world   ");

        interpreter.characters(body);

        // End element
        EndEvent end = new EndEvent();
        ns.set(end, "");
        ln.set(end, "msg");
        qn.set(end, "msg");
        loc.set(end, new SimpleLocator(3, 1));
        interpreter.endElement(end);

        // Verify that the body method received trimmed text
        assertTrue(ra.calls.contains("body:hello world"));
    }

    /** -----------------------------------------------------------------
     *  Ensure that an ActionException thrown from begin() causes the interpreter
     *  to set the skip flag and that subsequent children are ignored.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBeginActionExceptionLeadsToSkip() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        // Action that throws on begin for element "parent"
        RecordingAction throwing = new RecordingAction("parent");
        rs.addRule(new ElementSelector(new ElementPath("parent")), () -> throwing);

        // Child action (should be ignored because of skip)
        RecordingAction child = new RecordingAction();
        rs.addRule(new ElementSelector(new ElementPath("parent/child")), () -> child);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        // ---------- start <parent> (will throw) ----------
        StartEvent startParent = new StartEvent();
        java.lang.reflect.Field ns = SaxEvent.class.getDeclaredField("namespaceURI");
        java.lang.reflect.Field ln = SaxEvent.class.getDeclaredField("localName");
        java.lang.reflect.Field qn = SaxEvent.class.getDeclaredField("qName");
        java.lang.reflect.Field loc = SaxEvent.class.getDeclaredField("locator");
        ns.setAccessible(true);
        ln.setAccessible(true);
        qn.setAccessible(true);
        loc.setAccessible(true);
        ns.set(startParent, "");
        ln.set(startParent, "parent");
        qn.set(startParent, "parent");
        loc.set(startParent, new SimpleLocator(1, 1));

        java.lang.reflect.Field atts = StartEvent.class.getDeclaredField("attributes");
        atts.setAccessible(true);
        atts.set(startParent, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });

        interpreter.startElement(startParent);

        // ---------- start <child> (should be ignored, NOP pushed) ----------
        StartEvent startChild = new StartEvent();
        ns.set(startChild, "");
        ln.set(startChild, "child");
        qn.set(startChild, "child");
        loc.set(startChild, new SimpleLocator(2, 1));
        atts.set(startChild, new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public String getQName(int index) { return null; }
            @Override public String getType(int index) { return null; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        });
        interpreter.startElement(startChild);

        // Verify that the child action was NOT used (action stack top should be NOP)
        java.lang.reflect.Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> stack = (Stack<Action>) stackField.get(interpreter);
        assertEquals(NOPAction.NOP_ACTION_SINGLETON, stack.peek());

        // ---------- end <child> ----------
        EndEvent endChild = new EndEvent();
        ns.set(endChild, "");
        ln.set(endChild, "child");
        qn.set(endChild, "child");
        loc.set(endChild, new SimpleLocator(3, 1));
        interpreter.endElement(endChild);

        // ---------- end <parent> ----------
        EndEvent endParent = new EndEvent();
        ns.set(endParent, "");
        ln.set(endParent, "parent");
        qn.set(endParent, "parent");
        loc.set(endParent, new SimpleLocator(4, 1));
        interpreter.endElement(endParent);

        // After processing, skip should be cleared and stack empty
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        assertNull(skipField.get(interpreter));
        assertTrue(stack.isEmpty());

        // The throwing action should have recorded only begin (exception suppressed)
        assertTrue(throwing.calls.contains("begin:parent"));
        // child action must have no calls
        assertTrue(child.calls.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  Simple sanity check for the getters (getEventPlayer, getRuleStore, etc.).
     *  ----------------------------------------------------------------- */
    @Test
    public void testSimpleGetters() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        List<SaxEvent> events = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                events);

        assertSame(ctx, interpreter.context);
        assertSame(rs, interpreter.getRuleStore());
        assertSame(events, interpreter.getEventPlayer().getCopyOfPlayerEventList());
        assertNotNull(interpreter.getSaxEventInterpretationContext());
        assertNotNull(interpreter.getCopyOfElementPath());
    }
}
