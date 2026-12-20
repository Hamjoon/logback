package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /*** Simple stub implementations ***/

    /** Minimal Context implementation that records error messages via a stub StatusManager. */
    static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Stub StatusManager that simply collects the messages of added Status objects. */
    static class StubStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        public List<String> getMessages() {
            return messages;
        }

        // The real StatusManager has many methods; we only implement the ones that are
        // used by ContextAwareImpl (add(Status)).  The other methods are no‑ops.
        @Override public void add(Status status) {
            messages.add(status.getMessage());
        }

        // No‑op stubs for the rest of the interface
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(String s) { return Collections.emptyList(); }
        @Override public boolean isErrorFree() { return true; }
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addInfo(String msg, int i, int j) {}
        @Override public void addWarn(String msg, int i, int j) {}
        @Override public void addError(String msg, int i, int j) {}
    }

    /** Simple RuleStore implementation that can be pre‑programmed with a mapping. */
    static class StubRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        /** Registers a supplier for a given element path (as a stable string). */
        void register(String elementPathString, Supplier<Action> supplier) {
            map.put(elementPathString, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // match based on the stable string representation of the element path
            return map.get(elementPath.toStableString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Action that records calls and can be instructed to throw exceptions. */
    static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        RuntimeException beginException = null;
        RuntimeException bodyException = null;
        RuntimeException endException = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            beginCalled = true;
            if (beginException != null) {
                throw beginException;
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) {
            bodyCalled = true;
            if (bodyException != null) {
                throw bodyException;
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            endCalled = true;
            if (endException != null) {
                throw endException;
            }
        }
    }

    /** Minimal Locator implementation used in tests. */
    static class TestLocator implements Locator {
        private final int line;
        private final int column;

        TestLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /** BodyEvent subclass that returns a predefined text and locator. */
    static class SimpleBodyEvent extends BodyEvent {
        private final String text;
        private final Locator locator;

        SimpleBodyEvent(String text, Locator locator) {
            this.text = text;
            this.locator = locator;
        }

        @Override public String getText() { return text; }
        @Override public Locator getLocator() { return locator; }
    }

    private StubContext context;
    private StubRuleStore ruleStore;
    private ElementPath initialPath;
    private List<SaxEvent> emptyEvents;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new StubContext();
        ruleStore = new StubRuleStore();
        initialPath = new ElementPath(); // empty path
        emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, emptyEvents);
    }

    /** Helper to invoke the private startElement(String, String, String, Attributes) method. */
    private void invokeStartElement(String ns, String local, String qName, Attributes atts) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName, atts);
    }

    /** Helper to invoke the private endElement(String, String, String) method. */
    private void invokeEndElement(String ns, String local, String qName) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "endElement", String.class, String.class, String.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName);
    }

    @Test
    public void testGetTagNameUsesLocalName() {
        assertEquals("local", interpreter.getTagName("local", "qName"));
    }

    @Test
    public void testGetTagNameFallsBackToQName() {
        assertEquals("qName", interpreter.getTagName("", "qName"));
        assertEquals("qName", interpreter.getTagName(null, "qName"));
    }

    @Test
    public void testStartElementWithApplicableActionCallsBegin() throws Exception {
        RecordingAction action = new RecordingAction();
        // register rule for path "root"
        ruleStore.register("root", () -> action);
        // set an implicit supplier just in case (won't be used)
        interpreter.setImplicitActionSupplier(() -> new NOPAction());

        // invoke startElement for element <root>
        invokeStartElement("", "root", "root", null);

        assertTrue("begin should have been called", action.beginCalled);
        // after start, the action should be on the stack
        assertEquals(1, interpreter.actionStack.size());
        assertSame(action, interpreter.actionStack.peek());
    }

    @Test
    public void testStartElementWithNoApplicableActionPushesNOPAndRecordsError() throws Exception {
        // No rule in ruleStore and implicit supplier returns null -> will trigger else path
        interpreter.setImplicitActionSupplier(() -> null);
        // invoke startElement for element <unknown>
        invokeStartElement("", "unknown", "unknown", null);

        // top of stack must be the NOP singleton
        assertEquals(NOPAction.class, interpreter.actionStack.peek().getClass());

        // error should have been recorded in the StubStatusManager
        List<String> msgs = ((StubStatusManager) context.getStatusManager()).getMessages();
        assertFalse("an error should have been recorded", msgs.isEmpty());
        assertTrue(msgs.get(0).contains("no applicable action for [unknown]"));
    }

    @Test
    public void testCharactersCallsBodyWhenNonEmptyTrimmed() {
        RecordingAction action = new RecordingAction();
        // push the action onto the stack manually (as if startElement succeeded)
        interpreter.actionStack.push(action);
        // elementPath must have a matching element so that endElement works later
        interpreter.elementPath.push("elem");

        SimpleBodyEvent bodyEvent = new SimpleBodyEvent("  some text  ", new TestLocator(1, 1));
        interpreter.characters(bodyEvent);

        assertTrue("body should have been called", action.bodyCalled);
    }

    @Test
    public void testCharactersIgnoresEmptyOrWhitespaceBody() {
        RecordingAction action = new RecordingAction();
        interpreter.actionStack.push(action);
        interpreter.elementPath.push("elem");

        SimpleBodyEvent emptyBody = new SimpleBodyEvent("   ", new TestLocator(1, 1));
        interpreter.characters(emptyBody);
        assertFalse("body should NOT have been called for whitespace only", action.bodyCalled);
    }

    @Test
    public void testEndElementCallsEndWhenActionIsNotNOP() throws Exception {
        RecordingAction action = new RecordingAction();
        // simulate a previous startElement that pushed the action
        interpreter.actionStack.push(action);
        interpreter.elementPath.push("myTag");

        invokeEndElement("", "myTag", "myTag");
        assertTrue("end should have been called", action.endCalled);
        // after end, the elementPath should be empty again
        assertEquals(0, interpreter.elementPath.size());
    }

    @Test
    public void testEndElementSkipsWhenSkipIsSet() throws Exception {
        RecordingAction action = new RecordingAction();
        interpreter.actionStack.push(action);
        interpreter.elementPath.push("skipMe");

        // Manually set skip to current elementPath copy to simulate a previous exception
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        skipField.set(interpreter, interpreter.elementPath.duplicate());

        invokeEndElement("", "skipMe", "skipMe");

        // end should NOT have been called because we were skipping
        assertFalse("end must not be called while skipping", action.endCalled);

        // after processing, skip should be cleared
        assertNull("skip should be cleared after matching end element", skipField.get(interpreter));
        // elementPath should be popped
        assertEquals(0, interpreter.elementPath.size());
    }

    @Test
    public void testGetApplicableActionUsesRuleStoreSupplier() {
        RecordingAction action = new RecordingAction();
        ruleStore.register("path", () -> action);
        interpreter.setImplicitActionSupplier(() -> new NOPAction());

        // Build an ElementPath that corresponds to "path"
        ElementPath ep = new ElementPath();
        ep.push("path");

        Action result = interpreter.getApplicableAction(ep, null);
        assertSame("Should obtain the action supplied by RuleStore", action, result);
    }

    @Test
    public void testGetApplicableActionUsesImplicitSupplierWhenNoRule() {
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        // No rule registered for this path
        ElementPath ep = new ElementPath();
        ep.push("nothing");

        Action result = interpreter.getApplicableAction(ep, null);
        assertSame("Should obtain the implicit action", implicit, result);
    }

    @Test
    public void testCallBeginActionHandlesRuntimeExceptionAndSetsSkip() throws Exception {
        RecordingAction badAction = new RecordingAction();
        badAction.beginException = new RuntimeException("boom");
        // push a dummy element path onto interpreter to make skip observable
        interpreter.elementPath.push("badTag");

        // invoke private callBeginAction via reflection
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "callBeginAction", Action.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(interpreter, badAction, "badTag", null);

        // after exception, skip must be non‑null and equal to current elementPath copy
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        ElementPath skipPath = (ElementPath) skipField.get(interpreter);
        assertNotNull("skip must have been set after exception", skipPath);
        assertEquals(interpreter.elementPath, skipPath);
    }

    @Test
    public void testCallEndActionHandlesRuntimeExceptionWithoutThrowing() throws Exception {
        RecordingAction badAction = new RecordingAction();
        badAction.endException = new RuntimeException("endBoom");
        // push a dummy element path (not needed for this test)
        interpreter.elementPath.push("any");

        // invoke private callEndAction via reflection
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "callEndAction", Action.class, String.class);
        m.setAccessible(true);
        // should not propagate the exception
        m.invoke(interpreter, badAction, "any");
        // No assertions beyond "no exception thrown" – the test will fail if an exception propagates.
    }

    @Test
    public void testGetCopyOfElementPathReturnsDuplicate() {
        interpreter.elementPath.push("a");
        interpreter.elementPath.push("b");
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertEquals("a/b", copy.toString());
        // modifying the copy must not affect the original
        copy.push("c");
        assertEquals(2, interpreter.elementPath.size());
        assertEquals(3, copy.size());
    }

    @Test
    public void testGetEventPlayerReturnsNonNull() {
        EventPlayer player = interpreter.getEventPlayer();
        assertNotNull("EventPlayer should not be null", player);
    }

    @Test
    public void testGetRuleStoreReturnsProvidedInstance() {
        assertSame("RuleStore reference must be the one supplied at construction",
                ruleStore, interpreter.getRuleStore());
    }
}
