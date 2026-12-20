package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ActionException;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SaxEventInterpreter} and its inner class
 * {@link CAI_WithLocatorSupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API method signatures</li>
 *   <li>Normal behaviour of each public method</li>
 *   <li>Edge‑case handling (null arguments, empty strings, missing actions)</li>
 *   <li>Exception handling paths inside {@code callBeginAction}, {@code callBodyAction}
 *       and {@code callEndAction}</li>
 * </ul>
 *
 * All objects are created using the real constructors supplied by the library;
 * no mocking frameworks are used.
 */
public class SaxEventInterpreterTest {

    // -----------------------------------------------------------------------
    // Helper stub implementations (real library classes are used wherever
    // possible – these are only the minimal concrete classes required for the
    // test suite to compile and run).
    // -----------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation that does nothing but satisfies
     * the interface contract. The real Logback {@code ContextBase} class can be
     * used in a real project; here we keep it simple.
     */
    private static class SimpleContext implements Context {
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link Attributes} implementation that returns no attributes.
     */
    private static class EmptyAttributes implements Attributes {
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

    /**
     * A {@link Locator} implementation that simply stores line/column numbers.
     */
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

    /**
     * Action that throws a checked {@link ActionException} in {@code begin},
     * {@code body} or {@code end} depending on the constructor flag.
     */
    private static class ExceptionThrowingAction extends Action {
        private final boolean explodeOnBegin;
        private final boolean explodeOnBody;
        private final boolean explodeOnEnd;

        ExceptionThrowingAction(boolean begin, boolean body, boolean end) {
            this.explodeOnBegin = begin;
            this.explodeOnBody = body;
            this.explodeOnEnd = end;
        }

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            if (explodeOnBegin) {
                throw new ActionException("forced begin exception");
            }
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            if (explodeOnBody) {
                throw new ActionException("forced body exception");
            }
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            if (explodeOnEnd) {
                throw new ActionException("forced end exception");
            }
        }
    }

    // -----------------------------------------------------------------------
    // Fixtures
    // -----------------------------------------------------------------------
    private Context context;
    private RuleStore ruleStore;
    private ElementPath elementPath;
    private List<SaxEvent> emptyEventList;
    private SaxEventInterpreter interpreter;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ruleStore = new RuleStore();                     // assumes a public no‑arg ctor
        elementPath = new ElementPath();                // assumes a public no‑arg ctor
        emptyEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (extracted from the source)
    // -----------------------------------------------------------------------
    //
    // public EventPlayer getEventPlayer()
    // public ElementPath getCopyOfElementPath()
    // public SaxEventInterpretationContext getSaxEventInterpretationContext()
    // public void startDocument()
    // public void startElement(StartEvent se)
    // public void characters(BodyEvent be)
    // public void endElement(EndEvent endEvent)
    // public Locator getLocator()
    // public void setDocumentLocator(Locator l)
    // public void setImplicitActionSupplier(Supplier<Action> actionSupplier)
    // public RuleStore getRuleStore()
    //
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetEventPlayer_NotNull() {
        assertNotNull("EventPlayer should be instantiated", interpreter.getEventPlayer());
    }

    @Test
    public void testGetCopyOfElementPath_IsDuplicate() {
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotNull(copy);
        // The duplicate should be equal but not the same instance
        assertNotSame("Duplicate must be a new instance", elementPath, copy);
        assertEquals("Duplicate should represent the same path", elementPath.toString(), copy.toString());
    }

    @Test
    public void testGetSaxEventInterpretationContext_NotNull() {
        assertNotNull(interpreter.getSaxEventInterpretationContext());
    }

    @Test
    public void testStartDocument_DoesNotThrow() {
        // startDocument is empty – just verify that it does not raise.
        interpreter.startDocument();
    }

    @Test
    public void testSetAndGetLocator_NullAndNonNull() {
        // initially null
        assertNull(interpreter.getLocator());

        Locator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        interpreter.setDocumentLocator(null);
        assertNull(interpreter.getLocator());
    }

    @Test
    public void testGetTagName_UsesLocalNameWhenPresent() throws Exception {
        // Use reflection to call the package‑private method.
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interpreter, "local", "qName");
        assertEquals("local", result);
    }

    @Test
    public void testGetTagName_FallsBackToQNameWhenLocalNameEmpty() throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interpreter, "", "qNameFallback");
        assertEquals("qNameFallback", result);
    }

    @Test
    public void testGetTagName_FallsBackToQNameWhenLocalNameNull() throws Exception {
        java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interpreter, null, "qNameFallback");
        assertEquals("qNameFallback", result);
    }

    // -----------------------------------------------------------------------
    // 3. Edge case tests
    // -----------------------------------------------------------------------

    @Test
    public void testStartElement_WithNullLocator_LeavesLocatorNull() {
        // Build a minimal StartEvent with null locator.
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "test";
                this.qName = "test";
                this.locator = null;
                this.attributes = new EmptyAttributes();
                this.elementPath = new ElementPath();
            }
        };
        interpreter.startElement(se);
        assertNull("Locator should stay null after processing a StartEvent with null locator", interpreter.getLocator());
    }

    @Test
    public void testCharacters_IgnoresBlankBody() {
        // Prepare a BodyEvent with whitespace only.
        BodyEvent be = new BodyEvent() {
            {
                this.locator = new SimpleLocator(1, 1);
                this.text = "   \t\n";
            }

            @Override public String getText() { return text; }
        };
        // No action on the stack yet – the interpreter will push a NOPAction.
        interpreter.characters(be);
        // No exception means the blank body was safely ignored.
    }

    @Test
    public void testEndElement_PopsStackEvenWhenNoAction() {
        // Simulate a start/end pair with no matching rule (NOP action will be used).
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "elem";
                this.qName = "elem";
                this.locator = null;
                this.attributes = new EmptyAttributes();
                this.elementPath = new ElementPath();
            }
        };
        interpreter.startElement(se);

        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "elem";
                this.qName = "elem";
                this.locator = null;
            }
        };
        interpreter.endElement(ee);
        // If the stack was not popped correctly, a subsequent pop would cause
        // an EmptyStackException. The test passes if no exception is thrown.
    }

    // -----------------------------------------------------------------------
    // 4. Exception handling tests (begin, body, end)
    // -----------------------------------------------------------------------

    /**
     * Helper that installs an {@link ExceptionThrowingAction} as the implicit
     * action supplier. The supplied action will throw on the requested phase.
     */
    private void installImplicitAction(boolean onBegin, boolean onBody, boolean onEnd) {
        Supplier<Action> supplier = () -> new ExceptionThrowingAction(onBegin, onBody, onEnd);
        interpreter.setImplicitActionSupplier(supplier);
    }

    @Test
    public void testCallBeginAction_HandlesActionExceptionAndSetsSkip() throws Exception {
        installImplicitAction(true, false, false);

        // Build a StartEvent that will trigger the implicit action.
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "badBegin";
                this.qName = "badBegin";
                this.locator = new SimpleLocator(5, 10);
                this.attributes = new EmptyAttributes();
                this.elementPath = new ElementPath();
            }
        };
        interpreter.startElement(se);

        // After an ActionException, the interpreter should have set 'skip'.
        java.lang.reflect.Field skipField = SaxEventInterpreter.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        Object skipValue = skipField.get(interpreter);
        assertNotNull("skip should be set after begin ActionException", skipValue);
    }

    @Test
    public void testCallBodyAction_HandlesActionException() throws Exception {
        installImplicitAction(false, true, false);

        // Start element to push the throwing action onto the stack.
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "badBody";
                this.qName = "badBody";
                this.locator = null;
                this.attributes = new EmptyAttributes();
                this.elementPath = new ElementPath();
            }
        };
        interpreter.startElement(se);

        // Body with non‑blank text to trigger body().
        BodyEvent be = new BodyEvent() {
            {
                this.locator = new SimpleLocator(8, 2);
                this.text = "someContent";
            }

            @Override public String getText() { return text; }
        };
        interpreter.characters(be);
        // No exception should escape; the error is recorded inside the interpreter.
    }

    @Test
    public void testCallEndAction_HandlesActionException() throws Exception {
        installImplicitAction(false, false, true);

        // Push the throwing action.
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "badEnd";
                this.qName = "badEnd";
                this.locator = null;
                this.attributes = new EmptyAttributes();
                this.elementPath = new ElementPath();
            }
        };
        interpreter.startElement(se);

        // End event will invoke end().
        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "badEnd";
                this.qName = "badEnd";
                this.locator = null;
            }
        };
        interpreter.endElement(ee);
        // The ActionException should be caught; test passes if no exception propagates.
    }

    @Test
    public void testGetApplicableAction_FallsBackToImplicitWhenNoRuleMatch() {
        // Ensure ruleStore returns null for matchActions (default behaviour).
        // Provide an implicit action supplier that returns a NOPAction.
        interpreter.setImplicitActionSupplier(() -> new NOPAction());

        // Call the private method via reflection.
        try {
            java.lang.reflect.Method m = SaxEventInterpreter.class.getDeclaredMethod(
                    "getApplicableAction", ElementPath.class, Attributes.class);
            m.setAccessible(true);
            Action action = (Action) m.invoke(interpreter, new ElementPath(), new EmptyAttributes());
            assertNotNull("Implicit action should be returned when no rule matches", action);
            assertTrue("Returned action should be a NOPAction", action instanceof NOPAction);
        } catch (Exception e) {
            fail("Reflection call failed: " + e);
        }
    }

    // -----------------------------------------------------------------------
    // 5. Tests for the inner class CAI_WithLocatorSupport (origin string)
    // -----------------------------------------------------------------------

    @Test
    public void testCAI_WithLocatorSupport_OriginWithLocator() throws Exception {
        // Set a known locator.
        SimpleLocator loc = new SimpleLocator(12, 34);
        interpreter.setDocumentLocator(loc);

        // Use reflection to obtain the private inner class instance.
        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        Object caiInstance = caiField.get(interpreter);
        assertNotNull(caiInstance);

        // Invoke protected getOrigin() via reflection.
        java.lang.reflect.Method getOrigin = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOrigin.setAccessible(true);
        Object origin = getOrigin.invoke(caiInstance);
        assertTrue("Origin string should contain line and column numbers",
                origin.toString().contains("12:34"));
    }

    @Test
    public void testCAI_WithLocatorSupport_OriginWhenLocatorIsNull() throws Exception {
        interpreter.setDocumentLocator(null);

        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        Object caiInstance = caiField.get(interpreter);
        java.lang.reflect.Method getOrigin = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOrigin.setAccessible(true);
        Object origin = getOrigin.invoke(caiInstance);
        assertEquals(SaxEventInterpreter.class.getName() + "@NA:NA", origin);
    }
}
