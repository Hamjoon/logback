package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /* ----------------------------------------------------------------------
     *  Helper / Stub implementations
     * ---------------------------------------------------------------------- */

    /** Minimal Context implementation that records error messages. */
    static class SimpleContext implements Context {
        final List<String> errorMessages = new ArrayList<>();

        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + ":" + ex.getClass().getSimpleName()); }
        // ---- the rest of the Context contract (no‑op / dummy) ----------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        // PropertyContainer methods (no‑op)
        @Override public void setProperty(String key, String value) {}
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
    }

    /** Simple RuleStore that can be pre‑programmed with a map of path → Supplier<Action>. */
    static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addMapping(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // the string representation of ElementPath is its slash‑separated path
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
    }

    /** Simple Action that records which callbacks have been invoked and can be instructed to throw. */
    static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;

        boolean throwOnBegin = false;
        boolean throwOnBody = false;
        boolean throwOnEnd = false;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            if (throwOnBegin) {
                throw new ActionException("forced begin exception");
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            bodyCalled = true;
            if (throwOnBody) {
                throw new ActionException("forced body exception");
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            if (throwOnEnd) {
                throw new ActionException("forced end exception");
            }
        }

        @Override public String toString() { return "RecordingAction"; }
    }

    /** Minimal Locator implementation. */
    static class SimpleLocator implements Locator {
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
    }

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath rootPath;
    private List<SaxEvent> emptyEventList;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        rootPath = new ElementPath(); // empty path
        emptyEventList = Collections.emptyList();
    }

    /* ----------------------------------------------------------------------
     *  1.  Public method list (extracted for documentation)
     * ---------------------------------------------------------------------- */
    // Constructor: SaxEventInterpreter(Context, RuleStore, ElementPath, List<SaxEvent>)
    // EventPlayer getEventPlayer()
    // ElementPath getCopyOfElementPath()
    // SaxEventInterpretationContext getSaxEventInterpretationContext()
    // void startDocument()
    // void startElement(StartEvent)
    // void characters(BodyEvent)
    // void endElement(EndEvent)
    // Locator getLocator()
    // void setDocumentLocator(Locator)
    // void setImplicitActionSupplier(Supplier<Action>)
    // RuleStore getRuleStore()

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfElementPathReturnsDuplicate() {
        // initialise interpreter with a non‑empty path
        ElementPath initPath = new ElementPath(Arrays.asList("root", "child"));
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, initPath, emptyEventList);

        ElementPath copy = interpreter.getCopyOfElementPath();

        // the copy must be equal but not the same instance
        assertEquals(initPath.toString(), copy.toString());
        assertNotSame(initPath, copy);
    }

    @Test
    public void testStartElementCallsBeginAction() {
        // Arrange: ruleStore maps "a" -> RecordingAction
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // Build a StartEvent for element <a>
        Attributes attrs = new AttributesImpl();
        StartEvent start = new StartEvent();
        // manually set fields (they are public in SaxEvent)
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = attrs;

        // Act
        interpreter.startElement(start);

        // Assert: begin should have been called
        assertTrue("begin() should be invoked", action.beginCalled);
    }

    @Test
    public void testCharactersCallsBodyWhenNonEmpty() {
        // Arrange
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // fire startElement to push the action onto the stack
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(2, 5);
        start.attributes = new AttributesImpl();
        interpreter.startElement(start);

        // Act: body event with whitespace trimmed to non‑empty
        BodyEvent body = new BodyEvent();
        body.locator = new SimpleLocator(3, 1);
        body.text = "   hello world   "; // public field in BodyEvent (via inheritance)
        interpreter.characters(body);

        // Assert
        assertTrue("body() should be invoked for non‑empty trimmed text", action.bodyCalled);
    }

    @Test
    public void testCharactersIgnoresEmptyOrNullBody() {
        // Arrange
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start element to push action
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();
        interpreter.startElement(start);

        // Act: body with only whitespace
        BodyEvent whitespaceBody = new BodyEvent();
        whitespaceBody.locator = new SimpleLocator(2, 1);
        whitespaceBody.text = "   \t\n  ";
        interpreter.characters(whitespaceBody);

        // Act: body with null text
        BodyEvent nullBody = new BodyEvent();
        nullBody.locator = new SimpleLocator(3, 1);
        nullBody.text = null;
        interpreter.characters(nullBody);

        // Assert: body() must never have been called
        assertFalse("body() must not be called for empty/null text", action.bodyCalled);
    }

    @Test
    public void testEndElementCallsEndAction() {
        // Arrange
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start element
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();
        interpreter.startElement(start);

        // end element
        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "a";
        end.qName = "a";
        end.locator = new SimpleLocator(5, 1);

        // Act
        interpreter.endElement(end);

        // Assert
        assertTrue("end() should be invoked", action.endCalled);
    }

    @Test
    public void testSetAndGetLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);
        SimpleLocator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame("Locator returned must be the one set", loc, interpreter.getLocator());
    }

    @Test
    public void testImplicitActionSupplierIsUsedWhenNoRuleMatch() {
        // No rule added -> matchActions returns null
        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);
        interpreter.setImplicitActionSupplier(() -> implicit);

        // start element <b> (no rule for "b")
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "b";
        start.qName = "b";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();

        interpreter.startElement(start);
        // implicit action's begin should have been called
        assertTrue("Implicit action's begin() should be called", implicit.beginCalled);
    }

    @Test
    public void testGetEventPlayerReturnsSameInstance() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);
        EventPlayer player1 = interpreter.getEventPlayer();
        EventPlayer player2 = interpreter.getEventPlayer();
        assertSame("getEventPlayer() must return the same instance", player1, player2);
    }

    @Test
    public void testGetRuleStoreReturnsProvidedInstance() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);
        assertSame("getRuleStore() must return the RuleStore passed to ctor", ruleStore, interpreter.getRuleStore());
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testBeginActionThrowsActionExceptionSetsSkipAndLogsError() {
        // Arrange: Action that throws on begin
        RecordingAction faulty = new RecordingAction();
        faulty.throwOnBegin = true;
        ruleStore.addMapping("a", () -> faulty);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start element <a>
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();

        // Act
        interpreter.startElement(start);

        // Assert: skip should be set (i.e., subsequent child start should use NOP)
        assertTrue("skip flag should be set after ActionException", interpreter.skip != null);

        // The error message should have been recorded in the Context
        assertFalse("Context should have recorded at least one error", context.errorMessages.isEmpty());
        assertTrue("Error message must mention ActionException", context.errorMessages.get(0).contains("ActionException"));
    }

    @Test
    public void testBeginActionThrowsRuntimeExceptionSetsSkipAndLogsError() {
        // Arrange: Action that throws RuntimeException on begin
        RecordingAction faulty = new RecordingAction() {
            @Override
            public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                beginCalled = true;
                throw new IllegalStateException("forced runtime");
            }
        };
        ruleStore.addMapping("a", () -> faulty);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start element <a>
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();

        // Act
        interpreter.startElement(start);

        // Assert skip set and error logged
        assertNotNull("skip should be set after RuntimeException", interpreter.skip);
        assertFalse("Context should have error messages", context.errorMessages.isEmpty());
        assertTrue("Error message must mention RuntimeException", context.errorMessages.get(0).contains("RuntimeException"));
    }

    @Test
    public void testBodyActionThrowsActionExceptionLogsError() {
        // Arrange: Action that throws on body
        RecordingAction faulty = new RecordingAction();
        faulty.throwOnBody = true;
        ruleStore.addMapping("a", () -> faulty);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // fire start to push action
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();
        interpreter.startElement(start);

        // Act: body event
        BodyEvent body = new BodyEvent();
        body.locator = new SimpleLocator(2, 1);
        body.text = "content";
        interpreter.characters(body);

        // Assert: body was attempted (bodyCalled true) and error logged
        assertTrue("body() should have been invoked before exception", faulty.bodyCalled);
        assertFalse("Error should be logged for ActionException in body()", context.errorMessages.isEmpty());
        assertTrue(context.errorMessages.get(0).contains("Exception in body()"));
    }

    @Test
    public void testEndActionThrowsActionExceptionLogsError() {
        // Arrange: Action that throws on end
        RecordingAction faulty = new RecordingAction();
        faulty.throwOnEnd = true;
        ruleStore.addMapping("a", () -> faulty);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start element
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "a";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();
        interpreter.startElement(start);

        // end element
        EndEvent end = new EndEvent();
        end.namespaceURI = "";
        end.localName = "a";
        end.qName = "a";
        end.locator = new SimpleLocator(3, 1);

        // Act
        interpreter.endElement(end);

        // Assert: end was attempted and error logged
        assertTrue("end() should have been invoked before exception", faulty.endCalled);
        assertFalse("Error should be logged for ActionException in end()", context.errorMessages.isEmpty());
        assertTrue(context.errorMessages.get(0).contains("ActionException in Action for tag"));
    }

    @Test
    public void testTagNameResolutionFallsBackToQNameWhenLocalNameIsEmpty() {
        // Arrange: rule for path "a" (using qName)
        RecordingAction action = new RecordingAction();
        ruleStore.addMapping("a", () -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // localName empty, qName = "a"
        StartEvent start = new StartEvent();
        start.namespaceURI = "";
        start.localName = "";
        start.qName = "a";
        start.locator = new SimpleLocator(1, 1);
        start.attributes = new AttributesImpl();

        // Act
        interpreter.startElement(start);

        // Assert: action's begin called – proves that tagName resolved to qName
        assertTrue(action.beginCalled);
    }

    @Test
    public void testSkipIsClearedAfterCorrespondingEndElement() {
        // Arrange: Action that throws on begin to set skip
        RecordingAction faulty = new RecordingAction();
        faulty.throwOnBegin = true;
        ruleStore.addMapping("a", () -> faulty);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start outer element <a>
        StartEvent startOuter = new StartEvent();
        startOuter.namespaceURI = "";
        startOuter.localName = "a";
        startOuter.qName = "a";
        startOuter.locator = new SimpleLocator(1, 1);
        startOuter.attributes = new AttributesImpl();
        interpreter.startElement(startOuter);
        assertNotNull("skip should be set after exception", interpreter.skip);

        // end outer element <a>
        EndEvent endOuter = new EndEvent();
        endOuter.namespaceURI = "";
        endOuter.localName = "a";
        endOuter.qName = "a";
        endOuter.locator = new SimpleLocator(5, 1);
        interpreter.endElement(endOuter);

        // After processing the end, skip must be cleared
        assertNull("skip must be cleared after matching end element", interpreter.skip);
    }

    @Test
    public void testNestedElementsWhenParentIsSkippedUseNOPAction() {
        // Arrange: parent action throws -> skip set
        RecordingAction parentFaulty = new RecordingAction();
        parentFaulty.throwOnBegin = true;
        ruleStore.addMapping("parent", () -> parentFaulty);
        // child action that would set a flag if called
        RecordingAction child = new RecordingAction();
        ruleStore.addMapping("parent/child", () -> child);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);

        // start parent
        StartEvent parentStart = new StartEvent();
        parentStart.namespaceURI = "";
        parentStart.localName = "parent";
        parentStart.qName = "parent";
        parentStart.locator = new SimpleLocator(1, 1);
        parentStart.attributes = new AttributesImpl();
        interpreter.startElement(parentStart);
        assertNotNull(interpreter.skip); // skip active

        // start child while skip is active
        StartEvent childStart = new StartEvent();
        childStart.namespaceURI = "";
        childStart.localName = "child";
        childStart.qName = "child";
        childStart.locator = new SimpleLocator(2, 3);
        childStart.attributes = new AttributesImpl();
        interpreter.startElement(childStart);

        // child action's begin should NOT be called because NOP is pushed
        assertFalse("Child action's begin must NOT be called while parent is skipped", child.beginCalled);
    }

    /* ----------------------------------------------------------------------
     *  4.  Helper method to create a simple StartEvent (since constructors are
     *      not publicly exposed, we set the public fields directly)
     * ---------------------------------------------------------------------- */
    private StartEvent createStartEvent(String localName, String qName) {
        StartEvent ev = new StartEvent();
        ev.namespaceURI = "";
        ev.localName = localName;
        ev.qName = qName;
        ev.locator = new SimpleLocator(1, 1);
        ev.attributes = new AttributesImpl();
        return ev;
    }

    /* ----------------------------------------------------------------------
     *  5.  Helper method to create a simple EndEvent
     * ---------------------------------------------------------------------- */
    private EndEvent createEndEvent(String localName, String qName) {
        EndEvent ev = new EndEvent();
        ev.namespaceURI = "";
        ev.localName = localName;
        ev.qName = qName;
        ev.locator = new SimpleLocator(2, 1);
        return ev;
    }

    /* ----------------------------------------------------------------------
     *  6.  Helper method to create a simple BodyEvent
     * ---------------------------------------------------------------------- */
    private BodyEvent createBodyEvent(String text) {
        BodyEvent ev = new BodyEvent();
        ev.locator = new SimpleLocator(3, 1);
        ev.text = text;
        return ev;
    }
}
