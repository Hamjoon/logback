package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter} and its
 * inner class {@link CAI_WithLocatorSupport}.  The tests cover:
 * <ul>
 *   <li>All public methods of {@code SaxEventInterpreter}</li>
 *   <li>Normal execution paths</li>
 *   <li>Edge cases (null locator, empty bodies, etc.)</li>
 *   <li>Exception handling (ActionException, RuntimeException)</li>
 *   <li>The {@code getOrigin()} implementation of {@code CAI_WithLocatorSupport}</li>
 * </ul>
 *
 * No external mocking frameworks are used – only tiny concrete stub
 * implementations that satisfy the required interfaces.
 */
public class CAI_WithLocatorSupportTest {

    /* -------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation – all methods are no‑ops. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link Locator} implementation that returns fixed line/column numbers. */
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
        @Override public int getCharacterOffset() { return -1; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int characterOffset) {}
    }

    /** A very small {@link ElementPath} stub that records pushes/pops. */
    private static class DummyElementPath implements ElementPath {
        private final List<String> elements = new ArrayList<>();

        @Override public void push(String element) { elements.add(element); }
        @Override public void pop() { if (!elements.isEmpty()) elements.remove(elements.size() - 1); }
        @Override public ElementPath duplicate() {
            DummyElementPath copy = new DummyElementPath();
            copy.elements.addAll(this.elements);
            return copy;
        }
        @Override public String toString() { return String.join("/", elements); }
        // The real interface also has a few more methods (e.g. size), but they are not needed here.
    }

    /** Minimal {@link RuleStore} with a configurable Supplier<Action>. */
    private static class DummyRuleStore implements RuleStore {
        private Supplier<Action> supplier;

        void setSupplier(Supplier<Action> supplier) {
            this.supplier = supplier;
        }

        /** Called by {@code SaxEventInterpreter#getApplicableAction}. */
        Supplier<Action> matchActions(ElementPath elementPath) {
            return supplier;
        }
    }

    /** Test {@link Action} that records the calls to its lifecycle methods. */
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String receivedTag = null;
        String receivedBody = null;
        Exception exceptionToThrowInBegin = null;
        Exception exceptionToThrowInBody = null;
        Exception exceptionToThrowInEnd = null;

        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            receivedTag = name;
            if (exceptionToThrowInBegin != null) {
                if (exceptionToThrowInBegin instanceof ActionException) {
                    throw (ActionException) exceptionToThrowInBegin;
                } else if (exceptionToThrowInBegin instanceof RuntimeException) {
                    throw (RuntimeException) exceptionToThrowInBegin;
                }
            }
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            bodyCalled = true;
            receivedBody = body;
            if (exceptionToThrowInBody != null) {
                if (exceptionToThrowInBody instanceof ActionException) {
                    throw (ActionException) exceptionToThrowInBody;
                } else if (exceptionToThrowInBody instanceof RuntimeException) {
                    throw (RuntimeException) exceptionToThrowInBody;
                }
            }
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            endCalled = true;
            receivedTag = name;
            if (exceptionToThrowInEnd != null) {
                if (exceptionToThrowInEnd instanceof ActionException) {
                    throw (ActionException) exceptionToThrowInEnd;
                } else if (exceptionToThrowInEnd instanceof RuntimeException) {
                    throw (RuntimeException) exceptionToThrowInEnd;
                }
            }
        }
    }

    /* -------------------------------------------------------------
     *  Helper methods to invoke private members via reflection
     * ------------------------------------------------------------- */

    private static void invokeStartElement(SaxEventInterpreter interpreter,
                                           String ns, String local, String qName,
                                           Attributes atts) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName, atts);
    }

    private static void invokeEndElement(SaxEventInterpreter interpreter,
                                          String ns, String local, String qName) throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class
                .getDeclaredMethod("endElement", String.class, String.class, String.class);
        m.setAccessible(true);
        m.invoke(interpreter, ns, local, qName);
    }

    private static Object invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        java.lang.reflect.Method m = CAI_WithLocatorSupport.class
                .getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        return m.invoke(cai);
    }

    private static CAI_WithLocatorSupport getCaiFromInterpreter(SaxEventInterpreter interpreter) throws Exception {
        java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("cai");
        f.setAccessible(true);
        return (CAI_WithLocatorSupport) f.get(interpreter);
    }

    /* -------------------------------------------------------------
     *  Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testGetOrigin_WithLocator() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // set a locator on the interpreter
        SimpleLocator locator = new SimpleLocator(12, 34);
        sei.setDocumentLocator(locator);

        CAI_WithLocatorSupport cai = getCaiFromInterpreter(sei);
        String origin = (String) invokeGetOrigin(cai);
        assertTrue(origin.contains("SaxEventInterpreter@12:34"));
    }

    @Test
    public void testGetOrigin_WithoutLocator() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // do NOT set a locator
        CAI_WithLocatorSupport cai = getCaiFromInterpreter(sei);
        String origin = (String) invokeGetOrigin(cai);
        assertTrue(origin.endsWith("@NA:NA"));
    }

    @Test
    public void testStartElement_WithApplicableAction() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction action = new RecordingAction();
        rs.setSupplier(() -> action);   // ruleStore will return this action

        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        Attributes attrs = new AttributesImpl(); // empty attributes
        invokeStartElement(sei, "", "testTag", "testTag", attrs);

        assertTrue("begin() should have been called", action.beginCalled);
        assertEquals("testTag", action.receivedTag);
    }

    @Test
    public void testStartElement_NoApplicableAction_UsesImplicit() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore(); // returns null => implicit path

        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());
        sei.setImplicitActionSupplier(() -> implicit);

        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "implicitTag", "implicitTag", attrs);

        assertTrue("Implicit action's begin() should have been called", implicit.beginCalled);
        assertEquals("implicitTag", implicit.receivedTag);
    }

    @Test
    public void testStartElement_WhenActionThrowsActionException_SetsSkip() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction badAction = new RecordingAction();
        badAction.exceptionToThrowInBegin = new ActionException("boom");
        rs.setSupplier(() -> badAction);

        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // first startElement – will cause skip to be set
        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "badTag", "badTag", attrs);
        assertTrue(badAction.beginCalled);

        // second startElement – because skip is active, the interpreter should push a NOP action
        // and must NOT invoke begin() on any real action.
        RecordingAction another = new RecordingAction();
        rs.setSupplier(() -> another); // change supplier to a different action
        invokeStartElement(sei, "", "nextTag", "nextTag", attrs);
        assertFalse("begin() should NOT be called on the second action when skipping", another.beginCalled);
    }

    @Test
    public void testCharacters_NonEmptyBody_InvokesBody() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction action = new RecordingAction();
        rs.setSupplier(() -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // push the action onto the stack via startElement
        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "myTag", "myTag", attrs);
        assertTrue(action.beginCalled);

        // now invoke characters with a body containing surrounding spaces
        BodyEvent be = new BodyEvent();
        java.lang.reflect.Field txtField = BodyEvent.class.getDeclaredField("text");
        txtField.setAccessible(true);
        txtField.set(be, "  hello world  "); // simulate body text

        // set a dummy locator (not relevant for this test)
        java.lang.reflect.Field locField = BodyEvent.class.getDeclaredField("locator");
        locField.setAccessible(true);
        locField.set(be, new SimpleLocator(1, 1));

        sei.characters(be);
        assertTrue(action.bodyCalled);
        assertEquals("hello world", action.receivedBody); // trimmed
    }

    @Test
    public void testCharacters_EmptyOrWhitespaceBody_DoesNotInvokeBody() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction action = new RecordingAction();
        rs.setSupplier(() -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // push action onto stack
        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "tag", "tag", attrs);
        assertTrue(action.beginCalled);

        // body = null
        BodyEvent beNull = new BodyEvent();
        java.lang.reflect.Field txtField = BodyEvent.class.getDeclaredField("text");
        txtField.setAccessible(true);
        txtField.set(beNull, null);
        sei.characters(beNull);
        assertFalse("body() must not be called when text is null", action.bodyCalled);

        // body = whitespace only
        action.bodyCalled = false; // reset flag
        BodyEvent beWs = new BodyEvent();
        txtField.set(beWs, "   \t\n  ");
        sei.characters(beWs);
        assertFalse("body() must not be called when text is only whitespace", action.bodyCalled);
    }

    @Test
    public void testEndElement_CallsEndWhenNotSkipping() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction action = new RecordingAction();
        rs.setSupplier(() -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // start element – pushes our action
        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "myTag", "myTag", attrs);
        assertTrue(action.beginCalled);

        // end element – should invoke end()
        invokeEndElement(sei, "", "myTag", "myTag");
        assertTrue(action.endCalled);
        assertEquals("myTag", action.receivedTag);
    }

    @Test
    public void testEndElement_WhenSkipping_DoesNotCallEnd() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();

        RecordingAction badAction = new RecordingAction();
        badAction.exceptionToThrowInBegin = new RuntimeException("boom");
        rs.setSupplier(() -> badAction);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // start element – throws RuntimeException, causing skip
        Attributes attrs = new AttributesImpl();
        invokeStartElement(sei, "", "badTag", "badTag", attrs);
        assertTrue(badAction.beginCalled);

        // Provide a different action that would normally record end()
        RecordingAction another = new RecordingAction();
        rs.setSupplier(() -> another);

        // end element – because we are skipping, end() must NOT be called
        invokeEndElement(sei, "", "badTag", "badTag");
        assertFalse("end() must not be called on the second action while skipping", another.endCalled);
    }

    @Test
    public void testGetCopyOfElementPath_ReturnsDuplicateNotSameInstance() {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();
        DummyElementPath original = new DummyElementPath();
        original.push("a");
        original.push("b");

        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, original, new ArrayList<>());

        ElementPath copy = sei.getCopyOfElementPath();
        assertNotSame("The copy must be a different instance", original, copy);
        assertEquals("Copy must have same string representation", original.toString(), copy.toString());
    }

    @Test
    public void testSetImplicitActionSupplier_NullSupplier_ThrowsNPEWhenUsed() {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore(); // will return null
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // deliberately set a null supplier – the interpreter will call .get() on it
        sei.setImplicitActionSupplier(null);

        Attributes attrs = new AttributesImpl();
        try {
            invokeStartElement(sei, "", "someTag", "someTag", attrs);
            fail("Expected NullPointerException because implicit supplier is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetDocumentLocator_AllowsNull() {
        DummyContext ctx = new DummyContext();
        DummyRuleStore rs = new DummyRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new DummyElementPath(), new ArrayList<>());

        // setting null should simply replace the previous locator
        sei.setDocumentLocator(null);
        assertNull(sei.getLocator());
    }
}
