package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter}.
 *
 * The tests are written without any external mocking framework – all collaborators
 * are simple concrete implementations created inside the test class.
 */
public class SaxEventInterpreterTest {

    /** Simple {@link Context} implementation that only records added error messages. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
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

        /** Returns the list of error messages that were added via {@link #addError(String)}. */
        List<String> getErrorMessages() { return statusManager.errors; }
    }

    /** Very small {@link StatusManager} that only stores error messages for verification. */
    private static class SimpleStatusManager implements StatusManager {
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) { /* ignore */ }
        @Override public void addInfo(String msg) { /* ignore */ }
        @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
        @Override public void addWarn(String msg) { /* ignore */ }
        @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getClass().getSimpleName()); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return errors.size(); }
        @Override public void add(StatusListener listener) { /* ignore */ }
        @Override public void remove(StatusListener listener) { /* ignore */ }
    }

    /** Minimal {@link RuleStore} that can be pre‑populated with a mapping from a stringified {@link ElementPath}
     * to a {@link Supplier<Action>}. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addMapping(String elementPathString, Supplier<Action> supplier) {
            map.put(elementPathString, supplier);
        }

        @Override public void addRule(ch.qos.logback.core.joran.spi.ElementSelector elementSelector, String actionClassStr) { /* not used */ }
        @Override public void addRule(ch.qos.logback.core.joran.spi.ElementSelector elementSelector, Supplier<Action> actionSupplier) { /* not used */ }
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) { /* not used */ }
    }

    /** Simple {@link Locator} implementation used to verify that the interpreter stores the locator correctly. */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public void setPublicId(String publicId) { }
        @Override public void setSystemId(String systemId) { }
        @Override public void setLineNumber(int lineNumber) { }
        @Override public void setColumnNumber(int columnNumber) { }
    }

    /** Action that records the callbacks it receives. */
    private static class RecordingAction extends Action {
        final List<String> calls = new ArrayList<>();
        @Override public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
            calls.add("begin:" + name);
        }
        @Override public void body(SaxEventInterpretationContext ec, String body) {
            calls.add("body:" + body);
        }
        @Override public void end(SaxEventInterpretationContext ec, String name) {
            calls.add("end:" + name);
        }
    }

    /** Action that always throws the supplied exception from the requested callback. */
    private static class ThrowingAction extends Action {
        final RuntimeException toThrow;
        ThrowingAction(RuntimeException toThrow) { this.toThrow = toThrow; }

        @Override public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) { throw toThrow; }
        @Override public void body(SaxEventInterpretationContext ec, String body) { throw toThrow; }
        @Override public void end(SaxEventInterpretationContext ec, String name) { throw toThrow; }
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

    /* --------------------------------------------------------------------- */
    /*  getTagName                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetTagNameUsesLocalNameWhenPresent() {
        String tag = interpreter.getTagName("local", "qName");
        assertEquals("local", tag);
    }

    @Test
    public void testGetTagNameFallsBackToQNameWhenLocalNameIsEmpty() {
        String tag = interpreter.getTagName("", "fallback");
        assertEquals("fallback", tag);
    }

    @Test
    public void testGetTagNameFallsBackToQNameWhenLocalNameIsNull() {
        String tag = interpreter.getTagName(null, "fallback");
        assertEquals("fallback", tag);
    }

    /* --------------------------------------------------------------------- */
    /*  startElement / getApplicableAction / callBeginAction                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartElementPushesPathAndCallsBeginOnApplicableAction() {
        // prepare a RecordingAction and register it for path "root"
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("[root]", () -> action); // ElementPath.toString() yields "[root]" for a single element

        // build a StartEvent that represents <root>
        Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "root";
        start.qName = "root";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = attrs;

        interpreter.startElement(start);
        assertTrue("Action should have been called", action.calls.contains("begin:root"));
        assertEquals("[root]", interpreter.getCopyOfElementPath().toString());
    }

    @Test
    public void testStartElementWhenNoApplicableActionPushesNOPAndLogsError() {
        // No rule is added – interpreter must fall back to implicit action.
        // We provide an implicit action that simply records that it was called.
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        // Event for an unknown element "unknown"
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "unknown";
        start.qName = "unknown";
        start.locator = new SimpleLocator(2, 5);
        start.attributes = new org.xml.sax.helpers.AttributesImpl();

        interpreter.startElement(start);

        // Because there is no rule, the implicit action is used, not NOP.
        // However the interpreter also logs an error about "no applicable action".
        assertTrue(implicit.calls.contains("begin:unknown"));
        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("no applicable action for [unknown]"));
    }

    @Test
    public void testGetApplicableActionUsesRuleStoreWhenMatch() {
        RecordingAction ruleAction = new RecordingAction();
        ruleStore.addMapping("[a/b]", () -> ruleAction);
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");

        Action result = interpreter.getApplicableAction(path, new org.xml.sax.helpers.AttributesImpl());
        assertSame(ruleAction, result);
    }

    @Test
    public void testGetApplicableActionUsesImplicitWhenNoMatch() {
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);
        ElementPath path = new ElementPath();
        path.push("nonexistent");

        Action result = interpreter.getApplicableAction(path, new org.xml.sax.helpers.AttributesImpl());
        assertSame(implicit, result);
    }

    /* --------------------------------------------------------------------- */
    /*  characters                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCharactersCallsBodyWhenNonEmptyAndTrimmed() {
        RecordingAction action = new RecordingAction();
        interpreter.actionStack.push(action); // simulate that begin already pushed this action

        BodyEvent body = new BodyEvent();
        body.locator = new SimpleLocator(3, 10);
        body.append("   some text   "); // body text with surrounding whitespace

        interpreter.characters(body);
        assertTrue(action.calls.contains("body:some text"));
    }

    @Test
    public void testCharactersIgnoresEmptyOrWhitespaceOnlyBody() {
        RecordingAction action = new RecordingAction();
        interpreter.actionStack.push(action);

        BodyEvent body = new BodyEvent();
        body.locator = new SimpleLocator(4, 1);
        body.append("   \t  "); // only whitespace

        interpreter.characters(body);
        // No body call should be recorded
        assertFalse(action.calls.stream().anyMatch(c -> c.startsWith("body:")));
    }

    /* --------------------------------------------------------------------- */
    /*  endElement / callEndAction                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEndElementCallsEndAndPopsPath() {
        RecordingAction action = new RecordingAction();
        interpreter.actionStack.push(action);
        interpreter.elementPath.push("parent");

        // simulate end of <parent>
        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "parent";
        end.qName = "parent";
        end.locator = new SimpleLocator(5, 2);

        interpreter.endElement(end);

        assertTrue(action.calls.contains("end:parent"));
        // elementPath should be empty again
        assertEquals(0, interpreter.getCopyOfElementPath().size());
    }

    @Test
    public void testEndElementWithNOPDoesNotCallEnd() {
        // push the singleton NOP action (the interpreter would have done this internally)
        interpreter.actionStack.push(SaxEventInterpreter.NOP_ACTION_SINGLETON);
        interpreter.elementPath.push("nopTag");

        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "nopTag";
        end.qName = "nopTag";
        end.locator = new SimpleLocator(6, 1);

        interpreter.endElement(end);
        // No exception and nothing recorded – just ensure the path is popped
        assertEquals(0, interpreter.getCopyOfElementPath().size());
    }

    /* --------------------------------------------------------------------- */
    /*  callBeginAction exception handling                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCallBeginActionHandlesActionExceptionAndSetsSkip() {
        Action throwing = new ThrowingAction(new ActionException("boom"));
        // Use reflection to invoke the private method (or call via startElement)
        // We'll use startElement path that forces the interpreter to call begin.
        ruleStore.addMapping("[bad]", () -> throwing);
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "bad";
        start.qName = "bad";
        start.locator = new SimpleLocator(7, 1);
        start.attributes = new org.xml.sax.helpers.AttributesImpl();

        interpreter.startElement(start);

        // After exception skip should be set to a duplicate of elementPath
        assertNotNull(interpreter.skip);
        assertEquals("[bad]", interpreter.skip.toString());

        // The error message should have been recorded
        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("ActionException in Action for tag [bad]"));
    }

    @Test
    public void testCallBeginActionHandlesRuntimeExceptionAndSetsSkip() {
        Action throwing = new ThrowingAction(new RuntimeException("runtime"));
        ruleStore.addMapping("[runtime]", () -> throwing);
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "runtime";
        start.qName = "runtime";
        start.locator = new SimpleLocator(8, 1);
        start.attributes = new org.xml.sax.helpers.AttributesImpl();

        interpreter.startElement(start);

        assertNotNull(interpreter.skip);
        assertEquals("[runtime]", interpreter.skip.toString());
        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("RuntimeException in Action for tag [runtime]"));
    }

    /* --------------------------------------------------------------------- */
    /*  callBodyAction exception handling                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCallBodyActionHandlesActionExceptionLogsError() {
        Action throwing = new ThrowingAction(new ActionException("body error"));
        interpreter.actionStack.push(throwing);
        BodyEvent body = new BodyEvent();
        body.locator = new SimpleLocator(9, 1);
        body.append("text");

        interpreter.characters(body);

        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("Exception in body() method for action"));
    }

    /* --------------------------------------------------------------------- */
    /*  callEndAction exception handling                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCallEndActionHandlesActionExceptionLogsError() {
        Action throwing = new ThrowingAction(new ActionException("end error"));
        interpreter.actionStack.push(throwing);
        interpreter.elementPath.push("elem");

        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "elem";
        end.qName = "elem";
        end.locator = new SimpleLocator(10, 1);

        interpreter.endElement(end);

        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("ActionException in Action for tag [elem]"));
    }

    @Test
    public void testCallEndActionHandlesRuntimeExceptionLogsError() {
        Action throwing = new ThrowingAction(new RuntimeException("runtime end"));
        interpreter.actionStack.push(throwing);
        interpreter.elementPath.push("elemRt");

        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "elemRt";
        end.qName = "elemRt";
        end.locator = new SimpleLocator(11, 1);

        interpreter.endElement(end);

        assertEquals(1, context.getErrorMessages().size());
        assertTrue(context.getErrorMessages().get(0).contains("RuntimeException in Action for tag [elemRt]"));
    }

    /* --------------------------------------------------------------------- */
    /*  Locator handling                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetDocumentLocatorUpdatesInterpreterLocator() {
        SimpleLocator loc = new SimpleLocator(12, 34);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    /* --------------------------------------------------------------------- */
    /*  EventPlayer getter                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEventPlayerReturnsNonNullInstance() {
        assertNotNull(interpreter.getEventPlayer());
    }

    /* --------------------------------------------------------------------- */
    /*  RuleStore getter                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRuleStoreReturnsProvidedInstance() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }
}
