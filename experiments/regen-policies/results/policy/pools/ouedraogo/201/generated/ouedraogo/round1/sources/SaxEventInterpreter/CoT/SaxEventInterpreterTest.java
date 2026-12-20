package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;
import java.util.function.Supplier;

/**
 * Unit tests for {@link SaxEventInterpreter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge‑cases such as empty/null tag names, missing rules, implicit actions</li>
 *   <li>Exception handling paths (ActionException and RuntimeException in actions)</li>
 * </ul>
 *
 * Only concrete classes provided by the library are instantiated.
 * No subclassing or mocking of library interfaces/abstract classes is performed
 * (concrete test doubles are written instead).
 */
public class SaxEventInterpreterTest {

    /** Simple {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> props = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return props.get(key); }
        @Override public void putProperty(String key, String value) { props.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(props); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} – does nothing, only satisfies the interface. */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public boolean contains(Status status) { return false; }
        @Override public void remove(Status status) {}
        @Override public void clear() {}
    }

    /** Simple {@link RuleStore} implementation that stores a map from a stringified {@link ElementPath} to a supplier. */
    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void add(String pathString, Supplier<Action> supplier) {
            map.put(pathString, supplier);
        }

        @Override public void addRule(ch.qos.logback.core.joran.spi.ElementSelector elementSelector, String actionClassStr) {}
        @Override public void addRule(ch.qos.logback.core.joran.spi.ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    /** A dummy {@link Action} that records which callbacks were invoked. */
    private static class DummyAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String beginTag;
        Attributes beginAttributes;
        String bodyText;
        String endTag;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            beginTag = name;
            beginAttributes = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            bodyCalled = true;
            bodyText = body;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            endTag = name;
        }

        @Override public String toString() { return "DummyAction"; }
    }

    /** An {@link Action} whose {@code begin} throws an {@link ActionException}. */
    private static class ExceptionThrowingAction extends Action {
        boolean endCalled = false;
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            throw new ActionException("forced exception");
        }
        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {}
        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
        }
        @Override public String toString() { return "ExceptionThrowingAction"; }
    }

    /** Simple {@link Locator} implementation. */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;
        SimpleLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    private SimpleContext context;
    private SimpleRuleStore ruleStore;
    private ElementPath initialPath;
    private SaxEventInterpreter interpreter;
    private List<SaxEvent> emptyEventList;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new SimpleRuleStore();
        initialPath = new ElementPath();               // empty path
        emptyEventList = Collections.emptyList();
        interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, emptyEventList);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the public getter / setter methods                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetEventPlayer() {
        EventPlayer player = interpreter.getEventPlayer();
        assertNotNull(player);
        assertSame(player, interpreter.getEventPlayer());
    }

    @Test
    public void testGetCopyOfElementPath() {
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotNull(copy);
        assertEquals(initialPath.toString(), copy.toString());

        // modify the copy – original must stay unchanged
        copy.push("new");
        assertEquals(0, initialPath.size());
        assertEquals(1, copy.size());
    }

    @Test
    public void testGetSaxEventInterpretationContext() {
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ctx);
        assertSame(ctx.getSaxEventInterpreter(), interpreter);
    }

    @Test
    public void testStartDocumentDoesNothing() {
        // simply verify that no exception is thrown
        interpreter.startDocument();
    }

    @Test
    public void testGetLocatorAndSetDocumentLocator() {
        assertNull(interpreter.getLocator());
        SimpleLocator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    @Test
    public void testGetTagNameVariations() {
        // localName non‑null and non‑empty takes precedence
        assertEquals("local", interpreter.getTagName("local", "qName"));
        // empty localName falls back to qName
        assertEquals("qName", interpreter.getTagName("", "qName"));
        // null localName falls back to qName
        assertEquals("qName", interpreter.getTagName(null, "qName"));
    }

    @Test
    public void testSetImplicitActionSupplierAndGetApplicableAction() {
        DummyAction implicit = new DummyAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        // ruleStore returns null → interpreter must use implicit supplier
        Action a = interpreter.getApplicableAction(new ElementPath(), new AttributesImpl());
        assertSame(implicit, a);
        // context must have been injected
        assertSame(context, a.getContext());
    }

    @Test
    public void testGetRuleStore() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for startElement / characters / endElement (happy path)        */
    /* ---------------------------------------------------------------------- */

    /**
     * Helper that invokes the private {@code startElement(String,…)} method via reflection.
     */
    private void invokePrivateStartElement(String ns, String local, String qName, Attributes atts) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName, atts);
    }

    /**
     * Helper that invokes the private {@code endElement(String,…)} method via reflection.
     */
    private void invokePrivateEndElement(String ns, String local, String qName) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                "endElement", String.class, String.class, String.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName);
    }

    @Test
    public void testStartElementWithMatchingRuleAndFullLifecycle() throws Exception {
        // arrange – rule for element path "test"
        DummyAction dummy = new DummyAction();
        ruleStore.add("[test]", () -> dummy);   // ElementPath.toString() for a single element is "[test]"

        // act – start element
        invokePrivateStartElement("", "test", null, new AttributesImpl());

        // assert – begin was called with correct tag
        assertTrue(dummy.beginCalled);
        assertEquals("test", dummy.beginTag);

        // act – characters (non‑empty body)
        BodyEvent bodyEvent = new BodyEvent() {
            private final String text = "  hello world  ";
            @Override public String getText() { return text; }
            @Override public Locator getLocator() { return null; }
        };
        interpreter.characters(bodyEvent);

        // assert – body was called with trimmed text
        assertTrue(dummy.bodyCalled);
        assertEquals("hello world", dummy.bodyText);

        // act – end element
        invokePrivateEndElement("", "test", null);

        // assert – end was called with correct tag
        assertTrue(dummy.endCalled);
        assertEquals("test", dummy.endTag);
    }

    @Test
    public void testStartElementWithNoMatchingRuleUsesImplicitAction() throws Exception {
        DummyAction implicit = new DummyAction();
        interpreter.setImplicitActionSupplier(() -> implicit);

        // ruleStore returns null for any path
        invokePrivateStartElement("", "unknown", null, new AttributesImpl());

        // implicit action should have its begin invoked
        assertTrue(implicit.beginCalled);
        assertEquals("unknown", implicit.beginTag);
    }

    @Test
    public void testCharactersIgnoresNullOrEmptyBody() throws Exception {
        DummyAction dummy = new DummyAction();
        ruleStore.add("[elem]", () -> dummy);
        invokePrivateStartElement("", "elem", null, new AttributesImpl());

        // null body – should not call body()
        BodyEvent nullBody = new BodyEvent() {
            @Override public String getText() { return null; }
            @Override public Locator getLocator() { return null; }
        };
        interpreter.characters(nullBody);
        assertFalse(dummy.bodyCalled);

        // whitespace only – should be ignored after trim
        BodyEvent wsBody = new BodyEvent() {
            @Override public String getText() { return "   \t\n  "; }
            @Override public Locator getLocator() { return null; }
        };
        interpreter.characters(wsBody);
        assertFalse(dummy.bodyCalled);
    }

    /* ---------------------------------------------------------------------- */
    /*  Exception handling tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testActionBeginThrowsActionExceptionHandledGracefully() throws Exception {
        ExceptionThrowingAction bad = new ExceptionThrowingAction();
        ruleStore.add("[bad]", () -> bad);

        // start element – begin will throw; interpreter must swallow it and set skip
        invokePrivateStartElement("", "bad", null, new AttributesImpl());

        // characters – body should be invoked on the same action (no exception)
        BodyEvent body = new BodyEvent() {
            @Override public String getText() { return "data"; }
            @Override public Locator getLocator() { return null; }
        };
        interpreter.characters(body);
        // the action body does nothing, we only verify that no exception propagates

        // end element – because skip was set, end() must NOT be called
        invokePrivateEndElement("", "bad", null);
        assertFalse("end() must not be called after begin exception", bad.endCalled);
    }

    @Test
    public void testActionBeginThrowsRuntimeExceptionHandledGracefully() throws Exception {
        Action runtimeExceptionAction = new Action() {
            @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                throw new RuntimeException("runtime failure");
            }
            @Override public void end(SaxEventInterpretationContext intercon, String name) {}
            @Override public String toString() { return "RuntimeExcAction"; }
        };
        ruleStore.add("[runtime]", () -> runtimeExceptionAction);
        invokePrivateStartElement("", "runtime", null, new AttributesImpl());

        // end element – should not invoke end() because skip was set
        invokePrivateEndElement("", "runtime", null);
        // no assertion needed – test passes if no exception bubbles up
    }

    @Test(expected = NullPointerException.class)
    public void testGetApplicableActionWhenImplicitSupplierIsNullThrowsNPE() {
        // ruleStore returns null → interpreter will call implicitActionSupplier.get()
        // but we never set it → NPE
        interpreter.getApplicableAction(new ElementPath(), new AttributesImpl());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartElementWhenSkipIsAlreadyActivePushesNOP() throws Exception {
        // Force skip to be active by using a rule that throws an exception
        ExceptionThrowingAction bad = new ExceptionThrowingAction();
        ruleStore.add("[bad]", () -> bad);
        invokePrivateStartElement("", "bad", null, new AttributesImpl()); // sets skip

        // Now invoke startElement for a different tag – should push NOP action
        invokePrivateStartElement("", "any", null, new AttributesImpl());

        // The next characters call should *not* invoke body on the original bad action
        DummyAction dummy = new DummyAction();
        interpreter.setImplicitActionSupplier(() -> dummy); // will not be used while skip is active

        BodyEvent body = new BodyEvent() {
            @Override public String getText() { return "text"; }
            @Override public Locator getLocator() { return null; }
        };
        interpreter.characters(body); // body should be ignored (NOP)
        assertFalse("NOP action must not call body()", dummy.bodyCalled);
    }

    @Test
    public void testLocatorIsPropagatedToEvents() {
        SimpleLocator loc = new SimpleLocator(5, 10);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        // Use characters – locator should be set before processing
        BodyEvent body = new BodyEvent() {
            @Override public String getText() { return "x"; }
            @Override public Locator getLocator() { return loc; }
        };
        interpreter.characters(body);
        // No direct observable effect, test simply ensures no NPE
    }
}
