package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementations for the library interfaces that are needed in
     *  the tests.  They purposefully implement only the methods that the test
     *  code exercises.
     * ----------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that only records error messages. */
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
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} that only records the messages passed to it. */
    static class SimpleStatusManager implements StatusManager {
        final List<String> errorMessages = new ArrayList<>();

        @Override public void add(Status status) {
            // The real Status class has a getMessage() method – we mimic it
            errorMessages.add(status.toString());
        }

        // The rest of the API is irrelevant for our tests – provide no‑op stubs
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex.getMessage()); }
        @Override public void add(Status status) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void addError(Status status) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void reset() { errorMessages.clear(); }
    }

    /** Simple {@link RuleStore} implementation based on a map keyed by the
     *  {@link ElementPath#toString()} value. */
    static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addRule(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {
            throw new UnsupportedOperationException("Not needed for tests");
        }

        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            // Not used – we populate the map directly via addRule(String,…)
        }

        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }

        @Override public void addTransparentPathPart(String pathPart) { /* no‑op */ }
    }

    /** Very small {@link Locator} implementation. */
    static class DummyLocator implements Locator {
        private final int line;
        private final int column;

        DummyLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /** Action that records calls to its lifecycle methods. */
    static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String beginTag;
        Attributes beginAttributes;
        String bodyText;
        String endTag;

        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            beginTag = name;
            beginAttributes = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            bodyCalled = true;
            bodyText = body;
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            endCalled = true;
            endTag = name;
        }

        @Override public String toString() { return "RecordingAction"; }
    }

    /** Action that throws a supplied exception from the requested lifecycle method. */
    static class ExceptionThrowingAction extends Action {
        final RuntimeException runtimeExceptionToThrow;
        final ActionException actionExceptionToThrow;
        final Phase phase; // which method should throw

        enum Phase { BEGIN, BODY, END }

        ExceptionThrowingAction(Phase phase, ActionException ae, RuntimeException re) {
            this.phase = phase;
            this.actionExceptionToThrow = ae;
            this.runtimeExceptionToThrow = re;
        }

        @Override public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            if (phase == Phase.BEGIN) {
                if (actionExceptionToThrow != null) throw actionExceptionToThrow;
                if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            }
        }

        @Override public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            if (phase == Phase.BODY) {
                if (actionExceptionToThrow != null) throw actionExceptionToThrow;
                if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            }
        }

        @Override public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            if (phase == Phase.END) {
                if (actionExceptionToThrow != null) throw actionExceptionToThrow;
                if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            }
        }

        @Override public String toString() { return "ExceptionThrowingAction[" + phase + "]"; }
    }

    /* -----------------------------------------------------------------------
     *  Test fixtures
     * ----------------------------------------------------------------------- */

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private SaxEventInterpreter interpreter;
    private ElementPath initialPath;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        initialPath = new ElementPath();               // empty path
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath,
                Collections.emptyList());
    }

    /* -----------------------------------------------------------------------
     *  Helper methods to build SAX events used throughout the tests
     * ----------------------------------------------------------------------- */

    private StartEvent makeStartEvent(String localName, String qName, Attributes attrs) {
        // The concrete StartEvent class lives in the library – we can instantiate it
        // via its public constructor (inherited from SaxEvent). The constructor of
        // SaxEvent is not public, but the library provides a public constructor for
        // StartEvent that takes the same fields as its superclass.
        // For the purpose of this test we use an anonymous subclass to set the fields.
        return new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = localName;
                this.qName = qName;
                this.locator = new DummyLocator(1, 1);
                this.attributes = attrs;
                this.elementPath = null; // not used by interpreter
            }
        };
    }

    private BodyEvent makeBodyEvent(String text) {
        return new BodyEvent() {
            {
                this.namespaceURI = "";
                this.localName = "";
                this.qName = "";
                this.locator = new DummyLocator(2, 5);
            }

            @Override public String getText() { return text; }
        };
    }

    private EndEvent makeEndEvent(String localName, String qName) {
        return new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = localName;
                this.qName = qName;
                this.locator = new DummyLocator(3, 1);
            }
        };
    }

    /* -----------------------------------------------------------------------
     *  Actual test cases
     * ----------------------------------------------------------------------- */

    @Test
    public void testStartElementWithRegisteredRuleCallsBegin() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule("a", () -> action);

        Attributes attrs = new AttributesImpl(); // empty attributes
        StartEvent se = makeStartEvent("a", "a", attrs);
        interpreter.startElement(se);

        // The action should be on top of the stack and its begin method must have been called
        assertTrue(action.beginCalled);
        assertEquals("a", action.beginTag);
        assertSame(attrs, action.beginAttributes);

        // ElementPath must now contain the pushed element
        assertEquals(1, interpreter.getCopyOfElementPath().size());
        assertEquals("a", interpreter.getCopyOfElementPath().peekLast());
    }

    @Test
    public void testStartElementUsesImplicitActionWhenNoRule() {
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        Attributes attrs = new AttributesImpl();
        StartEvent se = makeStartEvent("b", "b", attrs);
        interpreter.startElement(se);

        // Implicit action should have been retrieved and begin called
        assertTrue(implicit.beginCalled);
        assertEquals("b", implicit.beginTag);
    }

    @Test
    public void testCharactersInvokesBodyOnCurrentAction() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule("a", () -> action);

        Attributes attrs = new AttributesImpl();
        interpreter.startElement(makeStartEvent("a", "a", attrs));

        BodyEvent be = makeBodyEvent("   hello world   ");
        interpreter.characters(be);

        assertTrue(action.bodyCalled);
        assertEquals("hello world", action.bodyText);
    }

    @Test
    public void testEndElementInvokesEndOnCurrentAction() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule("a", () -> action);

        interpreter.startElement(makeStartEvent("a", "a", new AttributesImpl()));
        interpreter.endElement(makeEndEvent("a", "a"));

        assertTrue(action.endCalled);
        assertEquals("a", action.endTag);
        // after end, the element path must be empty again
        assertEquals(0, interpreter.getCopyOfElementPath().size());
    }

    @Test
    public void testBeginActionExceptionSetsSkipAndLogsError() {
        ActionException ae = new ActionException("boom");
        ExceptionThrowingAction action = new ExceptionThrowingAction(ExceptionThrowingAction.Phase.BEGIN, ae, null);
        ruleStore.addRule("a", () -> action);

        interpreter.startElement(makeStartEvent("a", "a", new AttributesImpl()));

        // skip should be set (i.e., not null) because begin threw
        assertNotNull(getPrivateField(interpreter, "skip"));
        // The error message should have been recorded by the SimpleStatusManager
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertFalse(sm.errorMessages.isEmpty());
        assertTrue(sm.errorMessages.get(0).contains("ActionException in Action for tag [a]"));
    }

    @Test
    public void testBodyActionExceptionLogsErrorButDoesNotSkip() {
        ActionException ae = new ActionException("body error");
        ExceptionThrowingAction action = new ExceptionThrowingAction(ExceptionThrowingAction.Phase.BODY, ae, null);
        ruleStore.addRule("a", () -> action);

        interpreter.startElement(makeStartEvent("a", "a", new AttributesImpl()));
        interpreter.characters(makeBodyEvent("some text"));

        // skip must remain null – body errors do NOT affect the skip flag
        assertNull(getPrivateField(interpreter, "skip"));
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertFalse(sm.errorMessages.isEmpty());
        assertTrue(sm.errorMessages.get(0).contains("Exception in body() method"));
    }

    @Test
    public void testEndActionExceptionLogsError() {
        ActionException ae = new ActionException("end error");
        ExceptionThrowingAction action = new ExceptionThrowingAction(ExceptionThrowingAction.Phase.END, ae, null);
        ruleStore.addRule("a", () -> action);

        interpreter.startElement(makeStartEvent("a", "a", new AttributesImpl()));
        interpreter.endElement(makeEndEvent("a", "a"));

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertFalse(sm.errorMessages.isEmpty());
        assertTrue(sm.errorMessages.get(0).contains("ActionException in Action for tag [a]"));
    }

    @Test
    public void testGetTagNameFallbackToQName() {
        // localName empty → fallback to qName
        String tag = interpreter.getTagName("", "fallback");
        assertEquals("fallback", tag);

        // non‑empty localName wins
        String tag2 = interpreter.getTagName("local", "ignored");
        assertEquals("local", tag2);
    }

    @Test
    public void testSetAndGetLocator() {
        DummyLocator loc = new DummyLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    @Test
    public void testCopyOfElementPathIsIndependent() {
        interpreter.startElement(makeStartEvent("a", "a", new AttributesImpl()));
        ElementPath copy = interpreter.getCopyOfElementPath();

        // The copy should be equal but not the same instance
        assertEquals(interpreter.getCopyOfElementPath().toString(),
                copy.toString());
        assertNotSame(interpreter.getCopyOfElementPath(), copy);
    }

    @Test
    public void testGetEventPlayerReturnsSameInstance() {
        EventPlayer ep = interpreter.getEventPlayer();
        assertNotNull(ep);
        assertSame(ep, interpreter.getEventPlayer());
    }

    @Test
    public void testGetRuleStoreReturnsProvidedInstance() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    /* -----------------------------------------------------------------------
     *  Utility: reflection helper to read private fields (used for skip verification)
     * ----------------------------------------------------------------------- */
    private Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
