package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter}.
 *
 * The tests deliberately avoid any external mocking frameworks – they
 * construct tiny concrete implementations of the required interfaces
 * (Context, RuleStore, Action, etc.) so that the behaviour of
 * {@code SaxEventInterpreter} can be observed directly.
 *
 * The suite covers:
 * <ul>
 *   <li>normal start‑element handling (action lookup, begin call)</li>
 *   <li>fallback to an implicit action when no rule matches</li>
 *   <li>character handling (body call, trimming, empty‑string guard)</li>
 *   <li>end‑element handling (end call, stack management)</li>
 *   <li>utility methods such as {@code getTagName}</li>
 *   <li>exception handling in begin/end actions (skip flag & error logging)</li>
 * </ul>
 */
public class SaxEventInterpreterTest {

    /** Very small {@link Context} implementation – only what the interpreter needs. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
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

    /** Simple {@link RuleStore} that stores a map from {@link ElementPath} to a {@link Supplier<Action>}. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {
            throw new UnsupportedOperationException();
        }

        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            map.put(elementSelector.getPathPart(), actionSupplier);
        }

        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // The key is the stable string representation of the path.
            return map.get(elementPath.toString());
        }

        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** A test {@link Action} that records the lifecycle callbacks. */
    private static class RecordingAction extends Action {
        final List<String> calls = new ArrayList<>();
        boolean throwOnBegin = false;
        boolean throwOnBody = false;
        boolean throwOnEnd = false;

        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            calls.add("begin:" + name);
            if (throwOnBegin) {
                throw new ActionException("forced begin exception");
            }
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            calls.add("body:" + body);
            if (throwOnBody) {
                throw new ActionException("forced body exception");
            }
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            calls.add("end:" + name);
            if (throwOnEnd) {
                throw new ActionException("forced end exception");
            }
        }

        @Override public String toString() { return "RecordingAction"; }
    }

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath initialPath;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        initialPath = new ElementPath(); // empty root path
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, Collections.emptyList());
    }

    /** Helper to build a {@link StartEvent} with the supplied tag name. */
    private StartEvent makeStartEvent(String localName, String qName, Attributes attrs) {
        StartEvent se = new StartEvent() {
            @Override public String getLocalName() { return localName; }
            @Override public String getQName() { return qName; }
            @Override public String getNamespaceURI() { return ""; }
            @Override public Locator getLocator() { return null; }
            @Override public Attributes getAttributes() { return attrs; }
            @Override public String toString() { return "StartEvent[" + qName + "]"; }
        };
        // Populate the public final fields via reflection (they are final in real class,
        // but for the purpose of the test we can subclass and expose them)
        // The test only needs the getters; the interpreter uses the getters, not the fields.
        return se;
    }

    /** Helper to build a {@link BodyEvent}. */
    private BodyEvent makeBodyEvent(String text) {
        BodyEvent be = new BodyEvent() {
            @Override public String getText() { return text; }
            @Override public Locator getLocator() { return null; }
            @Override public String getLocalName() { return ""; }
            @Override public String getNamespaceURI() { return ""; }
            @Override public String getQName() { return ""; }
            @Override public String toString() { return "BodyEvent[" + text + "]"; }
        };
        return be;
    }

    /** Helper to build an {@link EndEvent}. */
    private EndEvent makeEndEvent(String localName, String qName) {
        EndEvent ee = new EndEvent() {
            @Override public String getLocalName() { return localName; }
            @Override public String getQName() { return qName; }
            @Override public String getNamespaceURI() { return ""; }
            @Override public Locator getLocator() { return null; }
            @Override public String toString() { return "EndEvent[" + qName + "]"; }
        };
        return ee;
    }

    @Test
    public void testStartElementWithApplicableAction() {
        // arrange – rule for path "root"
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("root"), () -> action);

        // act – simulate <root>
        StartEvent se = makeStartEvent("root", "root", new Attributes() {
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

        // assert – the action was pushed and begin was invoked
        assertEquals(1, action.calls.size());
        assertEquals("begin:root", action.calls.get(0));
        // the actionStack should contain our action (top)
        assertSame(action, interpreter.actionStack.peek());
    }

    @Test
    public void testStartElementFallbackToImplicitAction() {
        // no rule added – we provide an implicit supplier
        RecordingAction implicit = new RecordingAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        StartEvent se = makeStartEvent("foo", "foo", new Attributes() {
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

        // implicit action should have been used
        assertEquals(1, implicit.calls.size());
        assertEquals("begin:foo", implicit.calls.get(0));
        assertSame(implicit, interpreter.actionStack.peek());
    }

    @Test
    public void testCharactersCallsBodyWhenNonEmpty() {
        // rule → RecordingAction
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("msg"), () -> action);
        StartEvent se = makeStartEvent("msg", "msg", new Attributes() {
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

        // body event with whitespace that should be trimmed away
        BodyEvent be = makeBodyEvent("   hello world   ");
        interpreter.characters(be);

        // body should be called with trimmed text
        assertEquals(2, action.calls.size());
        assertEquals("begin:msg", action.calls.get(0));
        assertEquals("body:hello world", action.calls.get(1));
    }

    @Test
    public void testCharactersIgnoresEmptyOrWhitespaceOnly() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("empty"), () -> action);
        interpreter.startElement(makeStartEvent("empty", "empty", new Attributes() {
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
        }));

        // whitespace only – should be ignored
        interpreter.characters(makeBodyEvent("   \n\t"));
        assertEquals(1, action.calls.size()); // only begin
        assertEquals("begin:empty", action.calls.get(0));
    }

    @Test
    public void testEndElementCallsEndAndPopsStack() {
        RecordingAction action = new RecordingAction();
        ruleStore.addRule(new ElementSelector("leaf"), () -> action);
        interpreter.startElement(makeStartEvent("leaf", "leaf", new Attributes() {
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
        }));

        interpreter.endElement(makeEndEvent("leaf", "leaf"));

        // end should have been invoked
        assertEquals(2, action.calls.size());
        assertEquals("begin:leaf", action.calls.get(0));
        assertEquals("end:leaf", action.calls.get(1));

        // after pop the stack must be empty again
        assertTrue(interpreter.actionStack.isEmpty());
    }

    @Test
    public void testGetTagNameFallsBackToQName() {
        // localName empty → should return qName
        String tag = interpreter.getTagName("", "fallback");
        assertEquals("fallback", tag);
    }

    @Test
    public void testCallBeginActionHandlesActionExceptionAndSetsSkip() throws Exception {
        // Action that will throw on begin
        RecordingAction bad = new RecordingAction();
        bad.throwOnBegin = true;
        // we need a rule that matches the path "bad"
        ruleStore.addRule(new ElementSelector("bad"), () -> bad);

        // start element that will trigger the exception
        interpreter.startElement(makeStartEvent("bad", "bad", new Attributes() {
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
        }));

        // The begin call should have been attempted, then caught.
        // The actionStack still contains the action (it was added before the exception)
        assertEquals(1, interpreter.actionStack.size());
        assertSame(bad, interpreter.actionStack.peek());

        // The interpreter should have set 'skip' to the current elementPath.
        // skip is private – use reflection.
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        Object skipValue = skipField.get(interpreter);
        assertNotNull("skip should be set after ActionException", skipValue);
        assertEquals(interpreter.elementPath, skipValue);
    }

    @Test
    public void testCallEndActionHandlesRuntimeException() throws Exception {
        // Action that throws a RuntimeException in end()
        RecordingAction bad = new RecordingAction();
        bad.throwOnEnd = true;
        ruleStore.addRule(new ElementSelector("boom"), () -> bad);

        // normal start
        interpreter.startElement(makeStartEvent("boom", "boom", new Attributes() {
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
        }));

        // end element – should catch RuntimeException and not propagate
        interpreter.endElement(makeEndEvent("boom", "boom"));

        // The action's begin should have been called; end should have been attempted (and logged)
        assertEquals(2, bad.calls.size());
        assertEquals("begin:boom", bad.calls.get(0));
        assertEquals("end:boom", bad.calls.get(1));

        // The stack must be empty after the pop
        assertTrue(interpreter.actionStack.isEmpty());
    }

    @Test
    public void testPushEmptyActionOntoActionStackWhenSkipping() throws Exception {
        // Force skip to a non‑null value
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        skipField.set(interpreter, interpreter.elementPath.duplicate()); // any non‑null

        // start a new element – interpreter should push NOP_ACTION_SINGLETON
        interpreter.startElement(makeStartEvent("any", "any", new Attributes() {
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
        }));

        // top of stack must be the singleton instance
        Action top = interpreter.actionStack.peek();
        assertSame(SaxEventInterpreter.NOP_ACTION_SINGLETON, top);
    }

    @Test
    public void testGetCopyOfElementPathReturnsDuplicate() {
        interpreter.elementPath.push("a");
        interpreter.elementPath.push("b");
        ElementPath copy = interpreter.getCopyOfElementPath();

        // The copy must be equal but not the same instance
        assertEquals(interpreter.elementPath.toString(), copy.toString());
        assertNotSame(interpreter.elementPath, copy);
    }
}
