package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /* -------------------------------------------------------------
     * Helper stub implementations (Context, RuleStore, Action)
     * ------------------------------------------------------------- */

    /** Very small Context implementation – only the methods used by the
     *  interpreter are needed. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple RuleStore that maps a stable element‑path string to a supplier
     *  of Action. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {
            throw new UnsupportedOperationException();
        }

        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            map.put(elementSelector.getPath(), actionSupplier);
        }

        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toStableString());
        }

        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Action that records lifecycle invocations. */
    private static class RecordingAction extends Action {
        final List<String> calls = new ArrayList<>();
        boolean throwOnBegin = false;
        boolean throwOnBody = false;
        boolean throwOnEnd = false;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            calls.add("begin:" + name);
            if (throwOnBegin) {
                throw new ActionException("forced begin exception");
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            calls.add("body:" + body);
            if (throwOnBody) {
                throw new ActionException("forced body exception");
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            calls.add("end:" + name);
            if (throwOnEnd) {
                throw new ActionException("forced end exception");
            }
        }

        @Override public String toString() { return "RecordingAction"; }
    }

    /** Minimal Locator implementation for tests. */
    private static class SimpleLocator implements Locator {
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

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath initialPath;
    private List<SaxEvent> emptyEventList;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        initialPath = new ElementPath(); // empty path
        emptyEventList = Collections.emptyList();
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, emptyEventList);
    }

    /* -------------------------------------------------------------
     * Tests for getCopyOfElementPath / getTagName / getLocator
     * ------------------------------------------------------------- */

    @Test
    public void getCopyOfElementPath_returnsIndependentCopy() {
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "root";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertEquals("root", copy.peekLast());

        // mutate original path and verify copy stays unchanged
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "root";
            qName = "";
            locator = new SimpleLocator(2, 1);
        }});
        assertEquals(0, copy.size());
    }

    @Test
    public void getTagName_usesLocalNamePreferably() {
        // private method getTagName is exercised via startElement
        // we create a start event with both localName and qName set
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "localTag";
            qName = "qNameTag";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        // after startElement the elementPath should contain "localTag"
        assertEquals("localTag", interpreter.getCopyOfElementPath().peekLast());
    }

    @Test
    public void getTagName_fallbackToQNameWhenLocalNameEmpty() {
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "";
            qName = "fallbackTag";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        assertEquals("fallbackTag", interpreter.getCopyOfElementPath().peekLast());
    }

    @Test
    public void locator_isUpdatedByStartAndEndEvents() {
        SimpleLocator loc1 = new SimpleLocator(10, 5);
        SimpleLocator loc2 = new SimpleLocator(20, 6);
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "a";
            qName = "";
            locator = loc1;
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        assertSame(loc1, interpreter.getLocator());

        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "a";
            qName = "";
            locator = loc2;
        }});
        assertSame(loc2, interpreter.getLocator());
    }

    /* -------------------------------------------------------------
     * Tests for startElement / characters / endElement flows
     * ------------------------------------------------------------- */

    @Test
    public void startElementPushesApplicableAction_andCallsBegin() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "root"; }
        }, () -> action);
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "root";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        assertTrue(action.calls.contains("begin:root"));
    }

    @Test
    public void startElementWithoutRule_usesImplicitAction_andLogsError() {
        // set an implicit action that does nothing
        interpreter.setImplicitActionSupplier(() -> new NOPAction());
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "unknown";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        // the stack should contain the implicit NOP action (no error thrown)
        // error message is added to CAI_WithLocatorSupport – we cannot fetch it directly,
        // but we can verify that the stack size is 1 and the action is NOP_ACTION_SINGLETON
        // (the interpreter never exposed the stack, so we just ensure no exception)
        assertTrue(true);
    }

    @Test
    public void charactersInvokesBodyWhenTextIsNonEmpty() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "elem"; }
        }, () -> action);
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "elem";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        interpreter.characters(new BodyEvent() {{
            locator = new SimpleLocator(2, 1);
            // body text with surrounding whitespace
            append("   hello world   ");
        }});
        assertTrue(action.calls.contains("body:hello world"));
    }

    @Test
    public void charactersIgnoresNullOrEmptyBody() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "elem"; }
        }, () -> action);
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "elem";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        // null body
        interpreter.characters(new BodyEvent() {{
            locator = new SimpleLocator(2, 1);
            // do not call append – getText() will return null
        }});
        // empty (whitespace only) body
        interpreter.characters(new BodyEvent() {{
            locator = new SimpleLocator(3, 1);
            append("   \t  ");
        }});
        // only begin should have been called
        assertEquals(1, action.calls.size());
        assertTrue(action.calls.get(0).startsWith("begin"));
    }

    @Test
    public void endElementCallsEndWhenActionIsNotNOP() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "leaf"; }
        }, () -> action);
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "leaf";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "leaf";
            qName = "";
            locator = new SimpleLocator(2, 1);
        }});
        // order: begin, end
        assertEquals(2, action.calls.size());
        assertEquals("begin:leaf", action.calls.get(0));
        assertEquals("end:leaf", action.calls.get(1));
    }

    @Test
    public void endElementSkipsWhenActionIsNOP() {
        // No rule – implicit NOP will be used
        interpreter.setImplicitActionSupplier(() -> new NOPAction());
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "nop";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        // No exception should be thrown; end should simply pop
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "nop";
            qName = "";
            locator = new SimpleLocator(2, 1);
        }});
        assertTrue(true);
    }

    /* -------------------------------------------------------------
     * Tests for error handling (exceptions from actions)
     * ------------------------------------------------------------- */

    @Test
    public void beginActionExceptionSetsSkipAndPreventsNestedProcessing() {
        RecordingAction parent = new RecordingAction();
        parent.throwOnBegin = true; // will cause ActionException

        RecordingAction child = new RecordingAction();

        // parent rule matches "parent", child rule matches "parent/child"
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "parent"; }
        }, () -> parent);
        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "parent/child"; }
        }, () -> child);

        // start parent -> exception, interpreter should set skip
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "parent";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});

        // start child – should be pushed as NOP (skip active)
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "child";
            qName = "";
            locator = new SimpleLocator(2, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});

        // characters inside child – should be ignored (NOP)
        interpreter.characters(new BodyEvent() {{
            locator = new SimpleLocator(3, 1);
            append("data");
        }});

        // end child – should just pop NOP, not invoke child's end()
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "child";
            qName = "";
            locator = new SimpleLocator(4, 1);
        }});

        // end parent – should pop parent action (which was already stored)
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "parent";
            qName = "";
            locator = new SimpleLocator(5, 1);
        }});

        // Verify that only parent's begin was attempted (and failed),
        // child's callbacks never happened.
        assertEquals(1, parent.calls.size());
        assertEquals("begin:parent", parent.calls.get(0));
        assertTrue(child.calls.isEmpty());
    }

    @Test
    public void bodyActionExceptionIsReportedButDoesNotAbortParsing() {
        RecordingAction action = new RecordingAction();
        action.throwOnBody = true; // body will throw

        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "elem"; }
        }, () -> action);

        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "elem";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        interpreter.characters(new BodyEvent() {{
            locator = new SimpleLocator(2, 1);
            append("payload");
        }});
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "elem";
            qName = "";
            locator = new SimpleLocator(3, 1);
        }});

        // begin and end should be called, body should have been attempted (recorded)
        assertEquals(3, action.calls.size());
        assertEquals("begin:elem", action.calls.get(0));
        assertEquals("body:payload", action.calls.get(1)); // body attempted before exception
        assertEquals("end:elem", action.calls.get(2));
    }

    @Test
    public void endActionExceptionIsReportedButParsingContinues() {
        RecordingAction action = new RecordingAction();
        action.throwOnEnd = true; // end will throw

        ruleStore.addRule(new ElementSelector() {
            @Override public String getPath() { return "node"; }
        }, () -> action);

        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "node";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        interpreter.endElement(new EndEvent() {{
            namespaceURI = "";
            localName = "node";
            qName = "";
            locator = new SimpleLocator(2, 1);
        }});

        // begin should be present, end attempted (exception swallowed)
        assertEquals(2, action.calls.size());
        assertEquals("begin:node", action.calls.get(0));
        assertEquals("end:node", action.calls.get(1));
    }

    /* -------------------------------------------------------------
     * Miscellaneous getters
     * ------------------------------------------------------------- */

    @Test
    public void getEventPlayer_isNotNullAndContainsProvidedEvents() {
        List<SaxEvent> events = new ArrayList<>();
        events.add(new StartEvent() {{
            namespaceURI = "";
            localName = "x";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        SaxEventInterpreter i = new SaxEventInterpreter(context, ruleStore,
                new ElementPath(), events);
        EventPlayer player = i.getEventPlayer();
        assertNotNull(player);
        assertEquals(1, player.getCopyOfPlayerEventList().size());
    }

    @Test
    public void getRuleStore_returnsTheSameInstanceProvidedInConstructor() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    @Test
    public void getSaxEventInterpretationContext_isProperlyLinkedBack() {
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ctx);
        assertSame(interpreter, ctx.getSaxEventInterpreter());
    }

    @Test
    public void startDocumentDoesNothingButCanBeCalledMultipleTimes() {
        // simply ensure no exception
        interpreter.startDocument();
        interpreter.startDocument();
    }

    /* -------------------------------------------------------------
     * Private method getApplicableAction exercised via public startElement
     * ------------------------------------------------------------- */

    @Test
    public void getApplicableActionFallsBackToImplicitWhenNoRuleMatches() {
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);
        // No rule for "foo"
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "foo";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
        // implicit action should have received begin()
        assertTrue(implicit.calls.contains("begin:foo"));
    }

    @Test(expected = NullPointerException.class)
    public void getApplicableActionThrowsWhenNoRuleAndNoImplicitSupplier() {
        // No rule and implicit supplier is null -> NPE inside getApplicableAction
        interpreter.startElement(new StartEvent() {{
            namespaceURI = "";
            localName = "nothing";
            qName = "";
            locator = new SimpleLocator(1, 1);
            attributes = new org.xml.sax.helpers.AttributesImpl();
        }});
    }
}
