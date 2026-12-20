package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /* --------------------------------------------------------------------- *
     *  Helper / stub implementations                                         *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods used by the
     *  interpreter are needed. */
    private static class StubContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link RuleStore} that stores a map from {@link ElementPath}
     *  to a {@link Supplier}&lt;Action&gt;. */
    private static class StubRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {
            throw new UnsupportedOperationException("Not needed for the test");
        }

        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            map.put(elementSelector.getPathPattern(), actionSupplier);
        }

        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }

        @Override public void addTransparentPathPart(String pathPart) {
            // no‑op for tests
        }
    }

    /** Minimal {@link Locator} implementation. */
    private static class StubLocator implements Locator {
        private final int line;
        private final int column;
        StubLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /** Test {@link Action} that records calls to its lifecycle methods. */
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String receivedTag = null;
        String receivedBody = null;
        Attributes receivedAttributes = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            beginCalled = true;
            receivedTag = name;
            receivedAttributes = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) {
            bodyCalled = true;
            receivedBody = body;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            endCalled = true;
        }

        @Override public String getName() { return "recording"; }
    }

    /** Action that throws {@link ActionException} from {@code begin}. */
    private static class ThrowingBeginAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            throw new ActionException("forced");
        }
        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {}
        @Override public String getName() { return "throwingBegin"; }
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods to invoke private members                              *
     * --------------------------------------------------------------------- */

    private static void invokePrivateStartElement(SaxEventInterpreter interpreter,
                                                  String namespaceURI,
                                                  String localName,
                                                  String qName,
                                                  Attributes atts) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(interpreter, namespaceURI, localName, qName, atts);
    }

    private static void invokePrivateEndElement(SaxEventInterpreter interpreter,
                                                String namespaceURI,
                                                String localName,
                                                String qName) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "endElement", String.class, String.class, String.class);
        m.setAccessible(true);
        m.invoke(interpreter, namespaceURI, localName, qName);
    }

    private static Object getPrivateField(Object target, String name) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------- *
     *  Actual test cases                                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetTagNamePrefersLocalName() throws Exception {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                new StubRuleStore(),
                new ElementPath(),
                Collections.emptyList());

        // localName non‑null → returned unchanged
        String tag1 = interpreter.getTagName("local", "qName");
        assertEquals("local", tag1);

        // localName null → fallback to qName
        String tag2 = interpreter.getTagName(null, "qNameOnly");
        assertEquals("qNameOnly", tag2);
    }

    @Test
    public void testStartElementUsesApplicableAction() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("root"), () -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        // invoke the private startElement directly
        invokePrivateStartElement(interpreter, "", "root", "root", new org.xml.sax.helpers.AttributesImpl());

        // verify that the action was pushed and its begin() was called
        Stack<Action> stack = (Stack<Action>) getPrivateField(interpreter, "actionStack");
        assertEquals(1, stack.size());
        assertTrue(action.beginCalled);
        assertEquals("root", action.receivedTag);
    }

    @Test
    public void testImplicitActionIsUsedWhenNoRuleMatches() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore(); // empty → no match
        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        interpreter.setImplicitActionSupplier(() -> implicit);

        // element "unknown" is not in the rule store
        invokePrivateStartElement(interpreter, "", "unknown", "unknown", new org.xml.sax.helpers.AttributesImpl());

        // implicit action should have been used
        Stack<Action> stack = (Stack<Action>) getPrivateField(interpreter, "actionStack");
        assertEquals(1, stack.size());
        assertTrue(implicit.beginCalled);
        assertEquals("unknown", implicit.receivedTag);
    }

    @Test
    public void testBeginActionExceptionSetsSkipFlag() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore();
        ruleStore.addRule(new ElementSelector("bad"), ThrowingBeginAction::new);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        // start element that triggers an exception in begin()
        invokePrivateStartElement(interpreter, "", "bad", "bad", new org.xml.sax.helpers.AttributesImpl());

        // after the exception the interpreter should have a non‑null skip
        Object skip = getPrivateField(interpreter, "skip");
        assertNotNull(skip);
        // the skip element path should equal the current element path
        ElementPath currentPath = (ElementPath) getPrivateField(interpreter, "elementPath");
        assertEquals(skip, currentPath);
    }

    @Test
    public void testCharactersInvokesBodyOnlyWhenNonEmpty() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("elem"), () -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        // push the start element so that the action is on the stack
        invokePrivateStartElement(interpreter, "", "elem", "elem", new org.xml.sax.helpers.AttributesImpl());

        // body with only whitespace → body() must NOT be called
        BodyEvent whitespaceEvent = new BodyEvent();
        whitespaceEvent.append("   \t\n");
        interpreter.characters(whitespaceEvent);
        assertFalse(action.bodyCalled);

        // body with real text → body() must be called with trimmed text
        BodyEvent realEvent = new BodyEvent();
        realEvent.append("  hello world  ");
        interpreter.characters(realEvent);
        assertTrue(action.bodyCalled);
        assertEquals("hello world", action.receivedBody);
    }

    @Test
    public void testEndElementCallsEndWhenActionIsNotNOP() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("leaf"), () -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        // start → pushes the action
        invokePrivateStartElement(interpreter, "", "leaf", "leaf", new org.xml.sax.helpers.AttributesImpl());
        // end → should invoke end()
        invokePrivateEndElement(interpreter, "", "leaf", "leaf");

        assertTrue(action.endCalled);
    }

    @Test
    public void testEndElementSkipsWhenSkipIsSet() throws Exception {
        StubRuleStore ruleStore = new StubRuleStore();
        ThrowingBeginAction bad = new ThrowingBeginAction();
        ruleStore.addRule(new ElementSelector("bad"), () -> bad);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        // start triggers exception → skip is set
        invokePrivateStartElement(interpreter, "", "bad", "bad", new org.xml.sax.helpers.AttributesImpl());

        // verify skip is active
        assertNotNull(getPrivateField(interpreter, "skip"));

        // end element – should NOT call end() on the action (because it is NOP now)
        invokePrivateEndElement(interpreter, "", "bad", "bad");

        // Since the original action threw in begin, its end() was never called.
        // The stack still contained the original action, but because skip was active,
        // SaxEventInterpreter discards the call.
        // No exception should be thrown and skip should be cleared after this end.
        assertNull(getPrivateField(interpreter, "skip"));
    }

    @Test
    public void testGetCopyOfElementPathReturnsDuplicate() {
        ElementPath original = new ElementPath();
        original.push("a");
        original.push("b");

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                new StubRuleStore(),
                original,
                Collections.emptyList());

        ElementPath copy = interpreter.getCopyOfElementPath();
        assertEquals(original.toString(), copy.toString());

        // mutate the copy – original must stay unchanged
        copy.push("c");
        assertEquals(2, original.size());
        assertEquals(3, copy.size());
    }

    @Test
    public void testLocatorManagement() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                new StubRuleStore(),
                new ElementPath(),
                Collections.emptyList());

        assertNull(interpreter.getLocator());

        StubLocator loc = new StubLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        // characters() also sets the locator
        BodyEvent be = new BodyEvent();
        be.append("text");
        be.locator = new StubLocator(30, 40); // using reflection to set final field
        interpreter.characters(be);
        assertEquals(30, interpreter.getLocator().getLineNumber());
        assertEquals(40, interpreter.getLocator().getColumnNumber());
    }

    @Test
    public void testEventPlayerIsReturned() {
        List<SaxEvent> emptyList = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                new StubRuleStore(),
                new ElementPath(),
                emptyList);

        EventPlayer player = interpreter.getEventPlayer();
        assertNotNull(player);
        // the player should hold the same list reference (or an equal copy)
        assertEquals(emptyList, player.getCopyOfPlayerEventList());
    }

    @Test
    public void testGetRuleStoreReturnsSameInstance() {
        StubRuleStore ruleStore = new StubRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new StubContext(),
                ruleStore,
                new ElementPath(),
                Collections.emptyList());

        assertSame(ruleStore, interpreter.getRuleStore());
    }
}
