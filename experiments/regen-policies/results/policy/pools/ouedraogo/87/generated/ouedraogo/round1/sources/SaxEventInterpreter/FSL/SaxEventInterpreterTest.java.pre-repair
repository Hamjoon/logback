package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     *  -------------------------------------------------------------------- */

    /** A very small {@link Context} implementation – all methods either return
     *  null or a harmless default value. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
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

    /** Simple {@link RuleStore} that keeps a map from pattern string to a
     *  {@link Supplier<Action>}. Only the methods used by the interpreter are
     *  implemented. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addRule(String pattern, Supplier<Action> supplier) {
            map.put(pattern, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // ElementPath#toString returns a slash‑separated path (e.g. "a/b")
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** Simple {@link Locator} implementation used to verify that the interpreter
     *  stores the locator correctly. */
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
    }

    /** Test {@link Action} that records whether its lifecycle methods have been
     *  invoked. */
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String receivedTag = null;
        String receivedBody = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            beginCalled = true;
            receivedTag = name;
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
    }

    /** Action that deliberately throws exceptions to test the interpreter's
     *  error handling. */
    private static class ExceptionalAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            throw new ActionException("forced begin failure");
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            throw new ActionException("forced body failure");
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            throw new RuntimeException("forced end failure");
        }
    }

    /** --------------------------------------------------------------------
     *  Helper methods to create an interpreter with a given rule store.
     *  -------------------------------------------------------------------- */

    private SaxEventInterpreter createInterpreter(SimpleRuleStore ruleStore,
                                                  Supplier<Action> implicitSupplier) {
        Context ctx = new DummyContext();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> emptyEventList = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore,
                initialPath, emptyEventList);
        if (implicitSupplier != null) {
            interpreter.setImplicitActionSupplier(implicitSupplier);
        }
        return interpreter;
    }

    /** --------------------------------------------------------------------
     *  Tests for the public / package‑private API
     *  -------------------------------------------------------------------- */

    @Test
    public void testGetTagName_LocalNamePreferred() throws Exception {
        SaxEventInterpreter i = createInterpreter(new SimpleRuleStore(), null);
        String tag = i.getTagName("local", "qName");
        assertEquals("local", tag);
    }

    @Test
    public void testGetTagName_FallbackToQName() throws Exception {
        SaxEventInterpreter i = createInterpreter(new SimpleRuleStore(), null);
        String tag = i.getTagName("", "fallback");
        assertEquals("fallback", tag);
    }

    @Test
    public void testStartElementWithMatchingRuleCallsBeginAndPushesAction() throws Exception {
        SimpleRuleStore store = new SimpleRuleStore();
        RecordingAction action = new RecordingAction();
        store.addRule("a", () -> action);

        SaxEventInterpreter i = createInterpreter(store, null);

        // invoke the private startElement(String,…) method via reflection
        java.lang.reflect.Method m = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(i, "", "a", "a", new AttributesImpl());

        // after the call the elementPath should contain "a"
        assertEquals("a", i.getCopyOfElementPath().peekLast());

        // the action should have been pushed onto the stack and its begin() called
        assertFalse(i.actionStack.isEmpty());
        assertSame(action, i.actionStack.peek());
        assertTrue(action.beginCalled);
        assertEquals("a", action.receivedTag);
    }

    @Test
    public void testStartElementWithNoMatchingRuleUsesImplicitAction() throws Exception {
        SimpleRuleStore store = new SimpleRuleStore(); // empty – no match
        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter i = createInterpreter(store, () -> implicit);

        java.lang.reflect.Method m = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(i, "", "b", "b", new AttributesImpl());

        // elementPath should now contain "b"
        assertEquals("b", i.getCopyOfElementPath().peekLast());

        // implicit action should be on the stack and its begin() called
        assertFalse(i.actionStack.isEmpty());
        assertSame(implicit, i.actionStack.peek());
        assertTrue(implicit.beginCalled);
        assertEquals("b", implicit.receivedTag);
    }

    @Test
    public void testStartElementWhenActionThrowsExceptionSetsSkip() throws Exception {
        SimpleRuleStore store = new SimpleRuleStore();
        ExceptionalAction badAction = new ExceptionalAction();
        store.addRule("bad", () -> badAction);

        SaxEventInterpreter i = createInterpreter(store, null);

        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "bad", "bad", new AttributesImpl());

        // The action should have been pushed (even though begin threw)
        assertFalse(i.actionStack.isEmpty());
        assertSame(badAction, i.actionStack.peek());

        // Because begin threw, interpreter should have set the skip flag
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        ElementPath skipPath = (ElementPath) skipField.get(i);
        assertNotNull(skipPath);
        assertEquals("bad", skipPath.peekLast());

        // The next startElement must push a NOP action (skip mode)
        java.lang.reflect.Method nextStart = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        nextStart.setAccessible(true);
        nextStart.invoke(i, "", "inner", "inner", new AttributesImpl());

        assertEquals(NOPAction.class, i.actionStack.peek().getClass());
    }

    @Test
    public void testCharactersCallsBodyWhenNonEmpty() throws Exception {
        RecordingAction action = new RecordingAction();
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("c", () -> action);
        SaxEventInterpreter i = createInterpreter(store, null);

        // push a start element so that the action is on the stack
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "c", "c", new AttributesImpl());

        // create a BodyEvent with whitespace trimmed text
        BodyEvent be = new BodyEvent() {
            final String text = "   hello world   ";
            @Override public String getText() { return text; }
            @Override public Locator getLocator() { return null; }
        };

        i.characters(be);
        assertTrue(action.bodyCalled);
        assertEquals("hello world", action.receivedBody);
    }

    @Test
    public void testCharactersIgnoresEmptyOrWhitespace() throws Exception {
        RecordingAction action = new RecordingAction();
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("d", () -> action);
        SaxEventInterpreter i = createInterpreter(store, null);

        // push a start element so that the action is on the stack
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "d", "d", new AttributesImpl());

        // BodyEvent with only whitespace
        BodyEvent be = new BodyEvent() {
            final String text = "   \t\n  ";
            @Override public String getText() { return text; }
            @Override public Locator getLocator() { return null; }
        };

        i.characters(be);
        assertFalse(action.bodyCalled);
    }

    @Test
    public void testEndElementCallsEndWhenActionNotNOP() throws Exception {
        RecordingAction action = new RecordingAction();
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("e", () -> action);
        SaxEventInterpreter i = createInterpreter(store, null);

        // start element "e"
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "e", "e", new AttributesImpl());

        // end element "e"
        java.lang.reflect.Method endM = SaxEventInterpreter.class
                .getDeclaredMethod("endElement", String.class, String.class, String.class);
        endM.setAccessible(true);
        endM.invoke(i, "", "e", "e");

        // after end, the action should have been popped and its end() called
        assertTrue(action.endCalled);
        assertTrue(i.actionStack.isEmpty());
        // elementPath should be empty again
        assertEquals(0, i.getCopyOfElementPath().size());
    }

    @Test
    public void testEndElementClearsSkipWhenPatternMatches() throws Exception throws Exception {
        // Setup a rule that throws on begin – this will set skip
        SimpleRuleStore store = new SimpleRuleStore();
        ExceptionalAction badAction = new ExceptionalAction();
        store.addRule("skipMe", () -> badAction);
        SaxEventInterpreter i = createInterpreter(store, null);

        // start element that triggers skip
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "skipMe", "skipMe", new AttributesImpl());

        // verify skip is set
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        assertNotNull(skipField.get(i));

        // now end the same element – this should clear the skip flag
        java.lang.reflect.Method endM = SaxEventInterpreter.class
                .getDeclaredMethod("endElement", String.class, String.class, String.class);
        endM.setAccessible(true);
        endM.invoke(i, "", "skipMe", "skipMe");

        // skip must be null again
        assertNull(skipField.get(i));
    }

    @Test
    public void testLocatorSetAndGet() {
        SaxEventInterpreter i = createInterpreter(new SimpleRuleStore(), null);
        SimpleLocator loc = new SimpleLocator(12, 34);
        i.setDocumentLocator(loc);
        assertSame(loc, i.getLocator());
    }

    @Test
    public void testGetCopyOfElementPathIsIndependent() {
        SaxEventInterpreter i = createInterpreter(new SimpleRuleStore(), null);
        // push a couple of elements via reflection
        try {
            java.lang.reflect.Method startM = SaxEventInterpreter.class
                    .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
            startM.setAccessible(true);
            startM.invoke(i, "", "first", "first", new AttributesImpl());
            startM.invoke(i, "", "second", "second", new AttributesImpl());
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }

        ElementPath copy = i.getCopyOfElementPath();
        assertEquals(2, copy.size());
        assertEquals("second", copy.peekLast());

        // mutate original path and ensure copy stays unchanged
        i.elementPath.pop();
        assertEquals(1, i.elementPath.size());
        assertEquals(2, copy.size());
    }

    @Test
    public void testCallBeginActionHandlesRuntimeException() throws Exception {
        // Action that throws a RuntimeException from begin()
        Action runtimeBad = new Action() {
            @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                throw new RuntimeException("boom");
            }
            @Override public void end(SaxEventInterpretationContext intercon, String name) {}
        };
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("x", () -> runtimeBad);
        SaxEventInterpreter i = createInterpreter(store, null);

        // invoke startElement – the RuntimeException should be caught and skip set
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "x", "x", new AttributesImpl());

        // verify skip flag is set
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        assertNotNull(skipField.get(i));
    }

    @Test
    public void testCallBodyActionHandlesActionException() throws Exception {
        Action bodyBad = new Action() {
            @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {}
            @Override public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
                throw new ActionException("body failure");
            }
            @Override public void end(SaxEventInterpretationContext intercon, String name) {}
        };
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("y", () -> bodyBad);
        SaxEventInterpreter i = createInterpreter(store, null);

        // push the action onto the stack via a start element
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "y", "y", new AttributesImpl());

        // create a BodyEvent with non‑empty text
        BodyEvent be = new BodyEvent() {
            @Override public String getText() { return "some text"; }
            @Override public Locator getLocator() { return null; }
        };

        // characters should swallow the ActionException without bubbling up
        i.characters(be);
        // No assertion needed – the test passes if no exception propagates
    }

    @Test
    public void testCallEndActionHandlesRuntimeException() throws Exception {
        Action endBad = new Action() {
            @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {}
            @Override public void end(SaxEventInterpretationContext intercon, String name) {
                throw new RuntimeException("end failure");
            }
        };
        SimpleRuleStore store = new SimpleRuleStore();
        store.addRule("z", () -> endBad);
        SaxEventInterpreter i = createInterpreter(store, null);

        // start element "z"
        java.lang.reflect.Method startM = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startM.setAccessible(true);
        startM.invoke(i, "", "z", "z", new AttributesImpl());

        // end element "z" – RuntimeException must be caught internally
        java.lang.reflect.Method endM = SaxEventInterpreter.class
                .getDeclaredMethod("endElement", String.class, String.class, String.class);
        endM.setAccessible(true);
        endM.invoke(i, "", "z", "z");

        // test succeeds if no exception propagates
    }
}
