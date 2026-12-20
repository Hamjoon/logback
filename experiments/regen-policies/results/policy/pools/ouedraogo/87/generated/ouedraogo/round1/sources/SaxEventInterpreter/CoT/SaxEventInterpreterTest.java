package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /*** -----------------------------------------------------------------
     *  Public methods of SaxEventInterpreter (extracted from the source)
     * -----------------------------------------------------------------
     *
     *  public SaxEventInterpreter(Context context,
     *                              RuleStore rs,
     *                              ElementPath initialElementPath,
     *                              List<SaxEvent> saxEvents)
     *
     *  public EventPlayer getEventPlayer()
     *
     *  public ElementPath getCopyOfElementPath()
     *
     *  public SaxEventInterpretationContext getSaxEventInterpretationContext()
     *
     *  public void startDocument()
     *
     *  public void startElement(StartEvent se)
     *
     *  public void characters(BodyEvent be)
     *
     *  public void endElement(EndEvent endEvent)
     *
     *  public Locator getLocator()
     *
     *  public void setDocumentLocator(Locator l)
     *
     *  public void setImplicitActionSupplier(Supplier<Action> actionSupplier)
     *
     *  public RuleStore getRuleStore()
     *
     *  // the following methods are package‑private / private but are exercised
     *  // indirectly by the public API and therefore need tests as well:
     *
     *  String getTagName(String localName, String qName)
     *
     *  Action getApplicableAction(ElementPath elementPath, Attributes attributes)
     *
     *  void callBeginAction(Action applicableAction, String tagName, Attributes atts)
     *
     *  void callBodyAction(Action applicableAction, String body)
     *
     *  void callEndAction(Action applicableAction, String tagName)
     * ----------------------------------------------------------------- ***/

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath rootPath;
    private List<SaxEvent> emptyEventList;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        rootPath = new ElementPath();
        emptyEventList = Collections.emptyList();
        interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, emptyEventList);
    }

    /*** -----------------------------------------------------------------
     *  Helper classes used only by the tests
     * ----------------------------------------------------------------- ***/

    /** Minimal Context implementation – all methods are no‑ops or return defaults. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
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

    /** Simple RuleStore that stores a map from ElementPath string to a Supplier<Action>. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addRule(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // exact string match for simplicity
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Action implementation that records which callbacks have been invoked. */
    private static class TestAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String beginTag = null;
        String bodyContent = null;
        String endTag = null;
        RuntimeException beginException = null;
        RuntimeException bodyException = null;
        RuntimeException endException = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            beginTag = name;
            if (beginException != null) {
                throw beginException;
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            bodyCalled = true;
            bodyContent = body;
            if (bodyException != null) {
                throw bodyException;
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            endTag = name;
            if (endException != null) {
                throw endException;
            }
        }
    }

    /** Very small Locator implementation used in tests. */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;
        SimpleLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /** -----------------------------------------------------------------
     *  1. Basic public‑method tests
     * ----------------------------------------------------------------- */

    @Test
    public void testGetEventPlayerReturnsNonNull() {
        assertNotNull(interpreter.getEventPlayer());
    }

    @Test
    public void testGetCopyOfElementPathIsDuplicate() {
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotSame(rootPath, copy);
        assertEquals(rootPath.toString(), copy.toString());
    }

    @Test
    public void testGetSaxEventInterpretationContextIsNotNull() {
        assertNotNull(interpreter.getSaxEventInterpretationContext());
    }

    @Test
    public void testStartDocumentDoesNotThrow() {
        interpreter.startDocument(); // should be a no‑op and not throw
    }

    @Test
    public void testSetAndGetLocator() {
        SimpleLocator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    /** -----------------------------------------------------------------
     *  2. startElement / getApplicableAction / callBeginAction
     * ----------------------------------------------------------------- */

    @Test
    public void testStartElementWithMatchingRuleInvokesBegin() {
        // arrange – rule for path "root/child"
        TestAction action = new TestAction();
        ruleStore.addRule("root/child", () -> action);
        // push an initial element so that the full path becomes "root/child"
        interpreter.startElement(makeStartEvent("root", null, "root", null));
        // act – start child element
        interpreter.startElement(makeStartEvent("child", null, "child", null));

        // assert – begin must have been called with tag "child"
        assertTrue(action.beginCalled);
        assertEquals("child", action.beginTag);
    }

    @Test
    public void testStartElementWithNoMatchingRuleUsesImplicitAction() {
        // arrange – implicit action that records invocation
        TestAction implicit = new TestAction();
        interpreter.setImplicitActionSupplier(() -> implicit);
        // act – start element that has no rule
        interpreter.startElement(makeStartEvent("orphan", null, "orphan", null));

        // assert – implicit action's begin was called
        assertTrue(implicit.beginCalled);
        assertEquals("orphan", implicit.beginTag);
    }

    @Test
    public void testStartElementWhenLocalNameIsEmptyUsesQName() {
        // rule for "qnameOnly"
        TestAction action = new TestAction();
        ruleStore.addRule("qnameOnly", () -> action);
        // start element with empty localName and qName = "qnameOnly"
        interpreter.startElement(makeStartEvent("", null, "qnameOnly", null));

        assertTrue(action.beginCalled);
        assertEquals("qnameOnly", action.beginTag);
    }

    /** -----------------------------------------------------------------
     *  3. characters / callBodyAction
     * ----------------------------------------------------------------- */

    @Test
    public void testCharactersWithNonEmptyBodyInvokesBody() {
        TestAction action = new TestAction();
        ruleStore.addRule("elem", () -> action);
        interpreter.startElement(makeStartEvent("elem", null, "elem", null));

        BodyEvent be = makeBodyEvent("   some text   ");
        interpreter.characters(be);

        assertTrue(action.bodyCalled);
        assertEquals("some text", action.bodyContent); // trimmed by interpreter
    }

    @Test
    public void testCharactersWithNullOrBlankBodyDoesNotInvokeBody() {
        TestAction action = new TestAction();
        ruleStore.addRule("elem", () -> action);
        interpreter.startElement(makeStartEvent("elem", null, "elem", null));

        // null body
        BodyEvent nullBody = makeBodyEvent(null);
        interpreter.characters(nullBody);
        // blank body
        BodyEvent blankBody = makeBodyEvent("   ");
        interpreter.characters(blankBody);

        assertFalse(action.bodyCalled);
    }

    /** -----------------------------------------------------------------
     *  4. endElement / callEndAction
     * ----------------------------------------------------------------- */

    @Test
    public void testEndElementInvokesEndOnMatchingAction() {
        TestAction action = new TestAction();
        ruleStore.addRule("root/leaf", () -> action);
        interpreter.startElement(makeStartEvent("root", null, "root", null));
        interpreter.startElement(makeStartEvent("leaf", null, "leaf", null));
        // end leaf
        interpreter.endElement(makeEndEvent("leaf"));
        // end root
        interpreter.endElement(makeEndEvent("root"));

        assertTrue(action.endCalled);
        assertEquals("leaf", action.endTag); // end called for leaf first
    }

    @Test
    public void testEndElementWhenActionIsNOPDoesNotCallEnd() {
        // No rule – interpreter will push NOP_ACTION_SINGLETON
        interpreter.startElement(makeStartEvent("unknown", null, "unknown", null));
        // End the element – should not trigger any end on a real action
        interpreter.endElement(makeEndEvent("unknown"));
        // nothing to assert directly; test passes if no exception is thrown
    }

    /** -----------------------------------------------------------------
     *  5. Edge cases – exception handling in actions
     * ----------------------------------------------------------------- */

    @Test
    public void testBeginActionRuntimeExceptionIsCaughtAndSkipIsSet() {
        TestAction badAction = new TestAction();
        badAction.beginException = new RuntimeException("boom");
        ruleStore.addRule("bad", () -> badAction);
        interpreter.startElement(makeStartEvent("bad", null, "bad", null));

        // after the exception the interpreter should have set the skip flag.
        // We cannot access the private field, but we can verify that a subsequent
        // endElement does NOT invoke the end() method of the bad action.
        interpreter.endElement(makeEndEvent("bad"));
        assertFalse(badAction.endCalled);
    }

    @Test
    public void testBodyActionActionExceptionIsCaught() {
        TestAction badAction = new TestAction();
        badAction.bodyException = new ActionException("body failure");
        ruleStore.addRule("elem", () -> badAction);
        interpreter.startElement(makeStartEvent("elem", null, "elem", null));

        BodyEvent be = makeBodyEvent("payload");
        // should not propagate the exception
        interpreter.characters(be);
        // body should have been attempted but exception swallowed
        assertTrue(badAction.bodyCalled);
    }

    @Test
    public void testEndActionActionExceptionIsCaught() {
        TestAction badAction = new TestAction();
        badAction.endException = new ActionException("end failure");
        ruleStore.addRule("elem", () -> badAction);
        interpreter.startElement(makeStartEvent("elem", null, "elem", null));
        // end should swallow the exception
        interpreter.endElement(makeEndEvent("elem"));
        assertTrue(badAction.endCalled);
    }

    /** -----------------------------------------------------------------
     *  6. getRuleStore returns the same instance passed to the constructor
     * ----------------------------------------------------------------- */

    @Test
    public void testGetRuleStoreReturnsConstructorArgument() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    /** -----------------------------------------------------------------
     *  Utility methods to build event objects used in the tests
     * ----------------------------------------------------------------- */

    private StartEvent makeStartEvent(String localName, String namespaceURI, String qName, Attributes attrs) {
        // The concrete StartEvent class does not have a public constructor in the
        // supplied API, but it inherits the public fields from SaxEvent.
        // We can create an anonymous subclass that sets the fields directly.
        return new StartEvent() {{
            this.localName = localName;
            this.namespaceURI = namespaceURI;
            this.qName = qName;
            this.locator = new SimpleLocator(1, 1);
            this.attributes = attrs == null ? new SimpleAttributes() : attrs;
        }};
    }

    private BodyEvent makeBodyEvent(String text) {
        return new BodyEvent() {{
            this.locator = new SimpleLocator(2, 1);
            this.text = text;
        }};
    }

    private EndEvent makeEndEvent(String qName) {
        return new EndEvent() {{
            this.qName = qName;
            this.locator = new SimpleLocator(3, 1);
        }};
    }

    /** Minimal Attributes implementation – all methods return defaults. */
    private static class SimpleAttributes implements Attributes {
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
    }
}
