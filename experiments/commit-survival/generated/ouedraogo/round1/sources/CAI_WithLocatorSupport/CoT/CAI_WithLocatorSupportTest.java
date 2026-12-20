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
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter} and the
 * inner {@link CAI_WithLocatorSupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (constructor, getters)</li>
 *   <li>Normal flow of start/character/end events</li>
 *   <li>Fallback to implicit actions</li>
 *   <li>Edge cases (null/empty tag names, null locator)</li>
 *   <li>Exception handling in begin, body and end callbacks</li>
 * </ul>
 */
public class CAI_WithLocatorSupportTest {

    /* --------------------------------------------------------------------- */
    /* Helper / stub implementations                                          */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation – only the methods used by the interpreter are needed. */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link Attributes} implementation – returns empty / zero values. */
    private static class StubAttributes implements Attributes {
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

    /** Minimal {@link Locator} implementation. */
    private static class StubLocator implements Locator {
        private final int line;
        private final int column;

        StubLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /** Very small {@link ElementPath} implementation – just a list of tag names. */
    private static class StubElementPath implements ElementPath {
        private final List<String> parts = new ArrayList<>();

        @Override public void push(String tagName) { parts.add(tagName); }
        @Override public void pop() { if (!parts.isEmpty()) parts.remove(parts.size() - 1); }
        @Override public ElementPath duplicate() {
            StubElementPath copy = new StubElementPath();
            copy.parts.addAll(this.parts);
            return copy;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StubElementPath)) return false;
            StubElementPath that = (StubElementPath) o;
            return parts.equals(that.parts);
        }
        @Override public int hashCode() { return parts.hashCode(); }
        @Override public String toString() { return String.join("/", parts); }
    }

    /** {@link RuleStore} stub – can be configured to return a specific {@link Supplier<Action>}. */
    private static class StubRuleStore implements RuleStore {
        private Supplier<Action> supplierToReturn;

        void setSupplier(Supplier<Action> supplier) { this.supplierToReturn = supplier; }

        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return supplierToReturn;
        }
    }

    /** Test {@link Action} that records which callbacks were invoked and can be instructed to throw. */
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;

        boolean throwInBegin = false;
        boolean throwInBody = false;
        boolean throwInEnd = false;

        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            beginCalled = true;
            if (throwInBegin) {
                throw new ActionException("begin exception");
            }
        }

        @Override public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            bodyCalled = true;
            if (throwInBody) {
                throw new ActionException("body exception");
            }
        }

        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            if (throwInEnd) {
                throw new ActionException("end exception");
            }
        }

        @Override public String toString() { return "RecordingAction"; }
    }

    /* --------------------------------------------------------------------- */
    /* Utility methods to create SAX events via reflection (the library does
     * not expose public constructors).                                     */
    /* --------------------------------------------------------------------- */

    private static StartEvent createStartEvent(String namespaceURI,
                                               String localName,
                                               String qName,
                                               Attributes attributes,
                                               Locator locator,
                                               ElementPath elementPath) throws Exception {
        // Find a constructor that matches the typical signature used by Logback.
        // If the concrete class does not have a public constructor we fall back to
        // using the no‑arg constructor and set the final fields via reflection.
        try {
            java.lang.reflect.Constructor<StartEvent> ctor =
                    StartEvent.class.getDeclaredConstructor(String.class, String.class, String.class,
                            Attributes.class, Locator.class, ElementPath.class);
            ctor.setAccessible(true);
            return ctor.newInstance(namespaceURI, localName, qName, attributes, locator, elementPath);
        } catch (NoSuchMethodException e) {
            // fallback – use the default constructor and set fields manually
            java.lang.reflect.Constructor<StartEvent> ctor = StartEvent.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            StartEvent se = ctor.newInstance();

            setFinalField(se, "namespaceURI", namespaceURI);
            setFinalField(se, "localName", localName);
            setFinalField(se, "qName", qName);
            setFinalField(se, "attributes", attributes);
            setFinalField(se, "locator", locator);
            // elementPath is declared in StartEvent (public final ElementPath elementPath)
            setFinalField(se, "elementPath", elementPath);
            return se;
        }
    }

    private static EndEvent createEndEvent(String namespaceURI,
                                           String localName,
                                           String qName,
                                           Locator locator) throws Exception {
        try {
            java.lang.reflect.Constructor<EndEvent> ctor =
                    EndEvent.class.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(namespaceURI, localName, qName, locator);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Constructor<EndEvent> ctor = EndEvent.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            EndEvent ee = ctor.newInstance();
            setFinalField(ee, "namespaceURI", namespaceURI);
            setFinalField(ee, "localName", localName);
            setFinalField(ee, "qName", qName);
            setFinalField(ee, "locator", locator);
            return ee;
        }
    }

    private static BodyEvent createBodyEvent(String text, Locator locator) throws Exception {
        try {
            java.lang.reflect.Constructor<BodyEvent> ctor =
                    BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
            ctor.setAccessible(true);
            BodyEvent be = ctor.newInstance(text, locator);
            return be;
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            BodyEvent be = ctor.newInstance();
            setFinalField(be, "locator", locator);
            // BodyEvent stores the text in a private StringBuilder; we can use the public append method.
            be.append(text);
            return be;
        }
    }

    /** Helper to set a final field via reflection. */
    private static void setFinalField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndBasicGetters() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath elementPath = new StubElementPath();
        List<SaxEvent> events = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, events);

        assertNotNull(interpreter.getEventPlayer());
        assertSame(ruleStore, interpreter.getRuleStore());

        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotSame(elementPath, copy);
        assertEquals(elementPath.toString(), copy.toString());
    }

    @Test
    public void testGetTagNameFallsBackToQName() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        // implicit action supplier that returns a harmless NOPAction
        ruleStore.setSupplier(null);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());
        interpreter.setImplicitActionSupplier(() -> new NOPAction());

        // localName is null, qName is "myTag"
        StartEvent se = createStartEvent("", null, "myTag", new StubAttributes(),
                new StubLocator(1, 1), path);
        interpreter.startElement(se); // should not throw
        // No explicit assertion – the test passes if no exception occurs.
    }

    @Test
    public void testStartElementWithApplicableAction() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        ruleStore.setSupplier(() -> action); // match will return this action

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(2, 5), path);
        interpreter.startElement(se);

        assertTrue("begin() should have been called", action.beginCalled);
    }

    @Test
    public void testCharactersInvokesBodyWhenNonEmpty() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // push the action via startElement
        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(3, 7), path);
        interpreter.startElement(se);

        // body with surrounding whitespace – should be trimmed and then passed
        BodyEvent be = createBodyEvent("   hello world   ", null);
        interpreter.characters(be);

        assertTrue("body() should have been called", action.bodyCalled);
    }

    @Test
    public void testCharactersIgnoresEmptyOrNullBody() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // push the action via startElement
        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(4, 1), path);
        interpreter.startElement(se);

        // body consisting only of spaces
        BodyEvent beSpaces = createBodyEvent("    ", null);
        interpreter.characters(beSpaces);
        assertFalse("body() must NOT be called for whitespace only", action.bodyCalled);

        // reset flag
        action.bodyCalled = false;

        // body is null (simulate by creating a BodyEvent with empty string and then setting its internal text to null via reflection)
        BodyEvent beNull = createBodyEvent("", null);
        setFinalField(beNull, "text", null); // force internal text to null (implementation dependent)
        interpreter.characters(beNull);
        assertFalse("body() must NOT be called for null text", action.bodyCalled);
    }

    @Test
    public void testEndElementInvokesEnd() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // push the action via startElement
        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(5, 2), path);
        interpreter.startElement(se);

        // now finish the element
        EndEvent ee = createEndEvent("", "elem", "elem", new StubLocator(5, 10));
        interpreter.endElement(ee);

        assertTrue("end() should have been called", action.endCalled);
    }

    @Test
    public void testBeginActionExceptionIsHandledGracefully() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        action.throwInBegin = true; // make begin throw
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        StartEvent se = createStartEvent("", "bad", "bad", new StubAttributes(),
                new StubLocator(6, 3), path);
        // No exception should propagate out of startElement
        interpreter.startElement(se);
        // beginCalled is true even though it threw
        assertTrue(action.beginCalled);
    }

    @Test
    public void testBodyActionExceptionIsHandledGracefully() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        action.throwInBody = true; // make body throw
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // push the action via startElement (begin does not throw)
        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(7, 4), path);
        interpreter.startElement(se);

        BodyEvent be = createBodyEvent("some text", null);
        // No exception should propagate out of characters()
        interpreter.characters(be);
        assertTrue(action.bodyCalled);
    }

    @Test
    public void testEndActionExceptionIsHandledGracefully() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        RecordingAction action = new RecordingAction();
        action.throwInEnd = true; // make end throw
        ruleStore.setSupplier(() -> action);

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // push the action via startElement
        StartEvent se = createStartEvent("", "elem", "elem", new StubAttributes(),
                new StubLocator(8, 5), path);
        interpreter.startElement(se);

        // end element – exception must be swallowed
        EndEvent ee = createEndEvent("", "elem", "elem", new StubLocator(8, 12));
        interpreter.endElement(ee);

        assertTrue(action.endCalled);
    }

    @Test
    public void testLocatorSetAndGet() {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        StubLocator loc = new StubLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        interpreter.setDocumentLocator(null);
        assertNull(interpreter.getLocator());
    }

    @Test
    public void testImplicitActionSupplierIsUsedWhenNoRuleMatches() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore(); // will return null
        ruleStore.setSupplier(null);
        StubElementPath path = new StubElementPath();

        RecordingAction implicit = new RecordingAction();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());
        interpreter.setImplicitActionSupplier(() -> implicit);

        StartEvent se = createStartEvent("", "any", "any", new StubAttributes(),
                new StubLocator(11, 1), path);
        interpreter.startElement(se);

        // Since the rule store returned null, the implicit action should have been used.
        assertTrue("Implicit action's begin() should have been called", implicit.beginCalled);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the inner CAI_WithLocatorSupport class                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCAI_WithLocatorSupportOriginStringWhenLocatorPresent() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // set a locator
        StubLocator loc = new StubLocator(42, 7);
        interpreter.setDocumentLocator(loc);

        // access the inner class via reflection
        java.lang.reflect.Method getOrigin = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOrigin.setAccessible(true);
        Object origin = getOrigin.invoke(interpreter.cai);
        String expected = SaxEventInterpreter.class.getName() + "@42:7";
        assertEquals(expected, origin);
    }

    @Test
    public void testCAI_WithLocatorSupportOriginStringWhenLocatorAbsent() throws Exception {
        StubContext context = new StubContext();
        StubRuleStore ruleStore = new StubRuleStore();
        StubElementPath path = new StubElementPath();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, path,
                Collections.emptyList());

        // ensure locator is null
        interpreter.setDocumentLocator(null);

        java.lang.reflect.Method getOrigin = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOrigin.setAccessible(true);
        Object origin = getOrigin.invoke(interpreter.cai);
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals(expected, origin);
    }
}
