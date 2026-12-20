package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.ActionException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter}.
 *
 * The test class contains:
 * <ul>
 *   <li>A list of all public methods of SaxEventInterpreter.</li>
 *   <li>Basic tests that verify normal behaviour.</li>
 *   <li>Edge‑case / exception tests for each public entry point.</li>
 * </ul>
 *
 * All required collaborators (Context, RuleStore, Action, etc.) are provided as
 * lightweight concrete implementations defined as static inner classes – no
 * external mocking frameworks are used, complying with the problem statement.
 */
public class SaxEventInterpreterTest {

    /* --------------------------------------------------- */
    /*  1.  Public API of SaxEventInterpreter (extracted) */
    /* --------------------------------------------------- */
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

    /* --------------------------------------------------- */
    /*  2.  Minimal stub implementations for collaborators  */
    /* --------------------------------------------------- */

    /** Very small {@link Context} implementation that records errors. */
    static class SimpleContext implements Context {
        private final List<Status> errors = new ArrayList<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        /** Helper to expose recorded errors for assertions. */
        List<Status> getRecordedErrors() {
            return errors;
        }

        /** Simple {@link StatusManager} that just stores statuses. */
        private class SimpleStatusManager implements StatusManager {
            @Override public void add(Status status) { errors.add(status); }
            @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(errors); }
            // other methods are not needed for the tests
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void add(Status status) {}
            @Override public void addInfo(Status status) {}
            @Override public void addWarn(Status status) {}
            @Override public void addError(Status status) {}
        }
    }

    /** Simple {@link RuleStore} that maps a string representation of an {@link ElementPath}
     *  to a supplier of {@link Action}. */
    static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addRule(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Action that records which callbacks have been invoked. */
    static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String receivedTag = null;
        String receivedBody = null;
        Attributes receivedAttributes = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            receivedTag = name;
            receivedAttributes = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            bodyCalled = true;
            receivedBody = body;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            receivedTag = name;
        }
    }

    /** Action that deliberately throws an {@link ActionException} on a specific callback. */
    static class ExceptionThrowingAction extends Action {
        enum When { BEGIN, BODY, END }
        final When when;
        ExceptionThrowingAction(When when) { this.when = when; }

        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            if (when == When.BEGIN) throw new ActionException("begin exception");
        }
        @Override public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            if (when == When.BODY) throw new ActionException("body exception");
        }
        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            if (when == When.END) throw new ActionException("end exception");
        }
    }

    /** Simple {@link Locator} implementation for testing. */
    static class SimpleLocator implements Locator {
        private final int line;
        private final int column;
        SimpleLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /* --------------------------------------------------- */
    /*  3.  Helper methods for building events             */
    /* --------------------------------------------------- */

    private StartEvent makeStartEvent(String localName, String qName, Attributes attrs) {
        // The constructor of StartEvent is not public in the supplied API,
        // but we can subclass it for testing purposes.
        return new StartEvent() {
            {
                this.localName = null; // will be overridden by getTagName logic
                this.qName = qName;
                this.namespaceURI = "";
                this.locator = null;
                this.attributes = attrs;
                this.elementPath = new ElementPath();
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
    }

    private BodyEvent makeBodyEvent(String text, Locator locator) {
        return new BodyEvent() {
            {
                this.localName = "";
                this.qName = "";
                this.namespaceURI = "";
                this.locator = locator;
                this.text = text;
            }
            @Override public String getText() { return text; }
        };
    }

    private EndEvent makeEndEvent(String localName, String qName, Locator locator) {
        return new EndEvent() {
            {
                this.localName = localName;
                this.qName = qName;
                this.namespaceURI = "";
                this.locator = locator;
            }
        };
    }

    /* --------------------------------------------------- */
    /*  4.  Basic functional tests                         */
    /* --------------------------------------------------- */

    @Test
    public void testGettersAndBasicLifecycle() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        assertNotNull(interpreter.getEventPlayer());
        assertNotNull(interpreter.getCopyOfElementPath());
        assertNotNull(interpreter.getSaxEventInterpretationContext());
        assertNull(interpreter.getLocator());

        interpreter.startDocument(); // no‑op, just ensure no exception
    }

    @Test
    public void testStartElementWithMatchingRule() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        RecordingAction action = new RecordingAction();
        rs.addRule("root", () -> action); // elementPath will become "root"

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // Build a StartEvent for element <root>
        Attributes attrs = new Attributes() {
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
        };
        StartEvent se = makeStartEvent("root", "root", attrs);
        interpreter.startElement(se);

        assertTrue("begin should have been called", action.beginCalled);
        assertEquals("root", action.receivedTag);
        assertSame(attrs, action.receivedAttributes);
    }

    @Test
    public void testStartElementFallsBackToImplicitAction() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // no rule added

        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        interpreter.setImplicitActionSupplier(() -> implicit);

        // element name "foo" has no explicit rule, so implicit will be used
        StartEvent se = makeStartEvent("foo", "foo", null);
        interpreter.startElement(se);

        assertTrue("implicit begin should have been called", implicit.beginCalled);
        assertEquals("foo", implicit.receivedTag);
    }

    @Test(expected = NullPointerException.class)
    public void testStartElementWithoutImplicitSupplierThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // no rule
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // No implicit supplier set – getApplicableAction will invoke
        // implicitActionSupplier.get() -> NPE
        StartEvent se = makeStartEvent("bar", "bar", null);
        interpreter.startElement(se);
    }

    @Test
    public void testCharactersCallsBodyOnlyWhenNonEmpty() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        RecordingAction action = new RecordingAction();
        rs.addRule("elem", () -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // First, start element to push the action onto the stack
        StartEvent se = makeStartEvent("elem", "elem", null);
        interpreter.startElement(se);

        // Body with only whitespace – should be ignored
        BodyEvent be1 = makeBodyEvent("   \n\t  ", new SimpleLocator(1, 1));
        interpreter.characters(be1);
        assertFalse("body should not be called for whitespace-only text", action.bodyCalled);

        // Body with actual content – should be delivered
        BodyEvent be2 = makeBodyEvent("  meaningful text  ", new SimpleLocator(2, 5));
        interpreter.characters(be2);
        assertTrue("body should be called for non‑empty trimmed text", action.bodyCalled);
        assertEquals("meaningful text", action.receivedBody);
    }

    @Test
    public void testEndElementInvokesEndAndHandlesExceptions() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        // Action that throws RuntimeException on end()
        ExceptionThrowingAction exceptionAction = new ExceptionThrowingAction(ExceptionThrowingAction.When.END);
        rs.addRule("trouble", () -> exceptionAction);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // start element to push the action
        StartEvent se = makeStartEvent("trouble", "trouble", null);
        interpreter.startElement(se);

        // end element – should swallow RuntimeException and record an error
        EndEvent ee = makeEndEvent("trouble", "trouble", new SimpleLocator(3, 10));
        interpreter.endElement(ee);

        // No exception should escape; verify that an error status was recorded
        List<Status> errors = ctx.getRecordedErrors();
        assertFalse("There should be at least one error recorded", errors.isEmpty());
    }

    @Test
    public void testLocatorSetAndGet() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        Locator loc = new SimpleLocator(7, 13);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    @Test
    public void testGetTagNameEdgeCasesUsingReflection() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // Access the package‑private method via reflection
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);

        // Case 1: localName null, qName non‑null
        assertEquals("qNameOnly", m.invoke(interpreter, null, "qNameOnly"));

        // Case 2: localName empty, qName non‑null
        assertEquals("stillQ", m.invoke(interpreter, "", "stillQ"));

        // Case 3: both non‑null, should prefer localName
        assertEquals("local", m.invoke(interpreter, "local", "qName"));
    }

    @Test
    public void testGetApplicableActionFallsBackToImplicitWhenNoRule() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // empty store

        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        interpreter.setImplicitActionSupplier(() -> implicit);

        // Directly invoke the private method via reflection
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getApplicableAction",
                ElementPath.class, Attributes.class);
        m.setAccessible(true);
        Action result = (Action) m.invoke(interpreter, new ElementPath(), null);
        assertSame("Should return the implicit action", implicit, result);
    }

    @Test
    public void testCallBeginActionHandlesActionExceptionAndSetsSkip() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        // Action that throws ActionException on begin()
        ExceptionThrowingAction throwing = new ExceptionThrowingAction(ExceptionThrowingAction.When.BEGIN);
        rs.addRule("bad", () -> throwing);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // Start element to trigger begin()
        StartEvent se = makeStartEvent("bad", "bad", null);
        interpreter.startElement(se);

        // After exception, interpreter should have recorded an error and set skip
        List<Status> errors = ctx.getRecordedErrors();
        assertFalse("Error should have been recorded", errors.isEmpty());

        // Verify that skip is set (indirectly by ensuring subsequent startElements do not call real actions)
        // Push a new start element; it should result in a NOP action (no begin on our throwing action)
        StartEvent se2 = makeStartEvent("another", "another", null);
        interpreter.startElement(se2);
        // No additional error should be added because the previous skip prevented processing
        assertEquals("Only one error expected", 1, errors.size());
    }

    @Test
    public void testCallBodyActionHandlesActionExceptionGracefully() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        // Action that throws ActionException on body()
        ExceptionThrowingAction throwing = new ExceptionThrowingAction(ExceptionThrowingAction.When.BODY);
        rs.addRule("elem", () -> throwing);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // Start element to push the action
        StartEvent se = makeStartEvent("elem", "elem", null);
        interpreter.startElement(se);

        // Body event – should not propagate exception
        BodyEvent be = makeBodyEvent("some text", new SimpleLocator(1, 1));
        interpreter.characters(be);

        // Verify an error was recorded
        List<Status> errors = ctx.getRecordedErrors();
        assertFalse("Error should have been recorded for body exception", errors.isEmpty());
    }

    @Test
    public void testGetRuleStoreReturnsSuppliedInstance() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        assertSame("getRuleStore should return the same instance passed to constructor", rs, interpreter.getRuleStore());
    }
}
