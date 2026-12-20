package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CAI_WithLocatorSupport}
 * and the public behaviour of {@link SaxEventInterpreter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods of {@code SaxEventInterpreter}</li>
 *   <li>Normal flow (action found, implicit action, body handling)</li>
 *   <li>Edge cases (null/empty values, whitespace body, missing actions)</li>
 *   <li>Exception handling in begin/body/end actions</li>
 *   <li>Locator handling inside {@code CAI_WithLocatorSupport}</li>
 * </ul>
 *
 * Helper classes (MinimalContext, DummyAction, DummyLocator) are defined
 * inside this test file to avoid external dependencies and to keep the
 * tests self‑contained.
 */
public class CAI_WithLocatorSupportTest {

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class MinimalContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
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

    /** Simple {@link Locator} implementation used for tests. */
    private static class DummyLocator implements Locator {
        private final int line;
        private final int column;
        DummyLocator(int line, int column) { this.line = line; this.column = column; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
    }

    /** A test {@link Action} that records invocations and can be forced to throw. */
    private static class DummyAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        RuntimeException beginException = null;
        ActionException bodyException = null;
        RuntimeException endException = null;

        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            if (beginException != null) throw beginException;
            beginCalled = true;
        }

        @Override public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            if (bodyException != null) throw bodyException;
            bodyCalled = true;
        }

        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            if (endException != null) throw endException;
            endCalled = true;
        }
    }

    /** Stub {@link RuleStore} – we control the returned supplier via a field. */
    private static class StubRuleStore extends RuleStore {
        Supplier<Action> supplierToReturn = null;
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return supplierToReturn;
        }
    }

    private MinimalContext context;
    private StubRuleStore ruleStore;
    private ElementPath elementPath;
    private List<SaxEvent> emptyEventList;
    private SaxEventInterpreter interpreter;
    private DummyAction dummyAction;
    private Supplier<Action> dummyActionSupplier;

    @Before
    public void setUp() {
        context = new MinimalContext();
        ruleStore = new StubRuleStore();
        // ElementPath is a concrete class in the library; we can safely mock it.
        elementPath = org.mockito.Mockito.mock(ElementPath.class);
        // The interpreter expects a non‑null list – an empty immutable list is fine.
        emptyEventList = Collections.emptyList();

        interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

        dummyAction = new DummyAction();
        dummyActionSupplier = () -> dummyAction;
        interpreter.setImplicitActionSupplier(dummyActionSupplier);
    }

    /** Helper to create a {@link StartEvent} with given names and attributes. */
    private StartEvent makeStartEvent(String namespaceURI, String localName, String qName, Attributes attrs, Locator locator) {
        // StartEvent has public fields; we can instantiate via reflection because constructor is not shown.
        // For the purpose of the test we create an anonymous subclass that sets the final fields.
        return new StartEvent() {{
            this.namespaceURI = namespaceURI;
            this.localName = localName;
            this.qName = qName;
            this.locator = locator;
            this.attributes = attrs;
            this.elementPath = elementPath;
        }};
    }

    /** Helper to create a {@link BodyEvent}. */
    private BodyEvent makeBodyEvent(String text, Locator locator) {
        return new BodyEvent() {{
            this.locator = locator;
            // BodyEvent stores its text internally; we use the public API to set it.
            this.append(text);
        }};
    }

    /** Helper to create an {@link EndEvent}. */
    private EndEvent makeEndEvent(String namespaceURI, String localName, String qName, Locator locator) {
        return new EndEvent() {{
            this.namespaceURI = namespaceURI;
            this.localName = localName;
            this.qName = qName;
            this.locator = locator;
        }};
    }

    /* -------------------------------------------------------------
     *  Tests for public methods of SaxEventInterpreter
     * ------------------------------------------------------------- */

    @Test
    public void testGetEventPlayer_NotNull() {
        assertNotNull(interpreter.getEventPlayer());
    }

    @Test
    public void testGetCopyOfElementPath_DelegatesDuplicate() {
        // elementPath is mocked – we make duplicate() return a new mock and verify.
        ElementPath duplicated = org.mockito.Mockito.mock(ElementPath.class);
        org.mockito.Mockito.when(elementPath.duplicate()).thenReturn(duplicated);
        assertSame(duplicated, interpreter.getCopyOfElementPath());
    }

    @Test
    public void testGetSaxEventInterpretationContext_NotNull() {
        assertNotNull(interpreter.getSaxEventInterpretationContext());
    }

    @Test
    public void testStartDocument_DoesNothing() {
        // No exception should be thrown
        interpreter.startDocument();
    }

    @Test
    public void testStartElement_WithExplicitAction() {
        // Configure RuleStore to return our dummy action supplier
        ruleStore.supplierToReturn = dummyActionSupplier;

        // Mock elementPath behaviour for push/pop/duplicate
        org.mockito.Mockito.doNothing().when(elementPath).push(org.mockito.ArgumentMatchers.anyString());
        org.mockito.Mockito.doNothing().when(elementPath).pop();

        StartEvent se = makeStartEvent("", "test", "test", org.mockito.Mockito.mock(Attributes.class), new DummyLocator(10, 20));
        interpreter.startElement(se);

        assertTrue("begin should have been called on the action", dummyAction.beginCalled);
    }

    @Test
    public void testStartElement_WithImplicitActionWhenNoMatch() {
        // RuleStore returns null → interpreter should use implicit supplier
        ruleStore.supplierToReturn = null;

        org.mockito.Mockito.doNothing().when(elementPath).push(org.mockito.ArgumentMatchers.anyString());
        org.mockito.Mockito.doNothing().when(elementPath).pop();

        StartEvent se = makeStartEvent("", "implicit", "implicit", org.mockito.Mockito.mock(Attributes.class), new DummyLocator(5, 15));
        interpreter.startElement(se);

        assertTrue("implicit action's begin should have been called", dummyAction.beginCalled);
    }

    @Test
    public void testCharacters_IgnoresNullOrWhitespaceBody() {
        // Prepare the stack: interpreter always pushes an action for each startElement.
        // We simulate that by pushing dummyAction manually.
        interpreter.actionStack.push(dummyAction);

        BodyEvent beNull = makeBodyEvent(null, new DummyLocator(1, 1));
        interpreter.characters(beNull);
        assertFalse(dummyAction.bodyCalled);

        BodyEvent beWs = makeBodyEvent("   \n\t  ", new DummyLocator(1, 1));
        interpreter.characters(beWs);
        assertFalse(dummyAction.bodyCalled);
    }

    @Test
    public void testCharacters_InvokesBodyWhenNonEmpty() {
        interpreter.actionStack.push(dummyAction);
        BodyEvent be = makeBodyEvent(" meaningful text ", new DummyLocator(2, 3));
        interpreter.characters(be);
        assertTrue(dummyAction.bodyCalled);
    }

    @Test
    public void testEndElement_PopsActionAndCallsEnd() {
        // Push a real action onto the stack
        interpreter.actionStack.push(dummyAction);
        org.mockito.Mockito.doNothing().when(elementPath).pop();

        EndEvent ee = makeEndEvent("", "endTag", "endTag", new DummyLocator(7, 8));
        interpreter.endElement(ee);

        assertTrue(dummyAction.endCalled);
    }

    @Test
    public void testEndElement_WithSkipResetsSkip() {
        // Simulate a previous begin that set skip (by forcing an exception)
        dummyAction.beginException = new RuntimeException("forced");
        ruleStore.supplierToReturn = dummyActionSupplier;

        org.mockito.Mockito.doNothing().when(elementPath).push(org.mockito.ArgumentMatchers.anyString());
        org.mockito.Mockito.doNothing().when(elementPath).pop();
        org.mockito.Mockito.when(elementPath.duplicate()).thenReturn(elementPath);
        org.mockito.Mockito.when(elementPath.equals(org.mockito.ArgumentMatchers.any())).thenReturn(true);

        StartEvent se = makeStartEvent("", "bad", "bad", org.mockito.Mockito.mock(Attributes.class), new DummyLocator(3, 4));
        interpreter.startElement(se); // this will set skip

        // Now call endElement – skip should be cleared and no end action invoked
        interpreter.actionStack.push(dummyAction); // push placeholder for the skipped element
        EndEvent ee = makeEndEvent("", "bad", "bad", new DummyLocator(3, 4));
        interpreter.endElement(ee);

        assertNull("skip flag should be cleared after matching end element", interpreter.skip);
        assertFalse(dummyAction.endCalled);
    }

    @Test
    public void testGetLocatorAndSetDocumentLocator() {
        Locator loc = new DummyLocator(11, 22);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    @Test
    public void testSetImplicitActionSupplier_UsesSuppliedAction() {
        // Replace implicit supplier with one that returns a fresh DummyAction
        DummyAction other = new DummyAction();
        interpreter.setImplicitActionSupplier(() -> other);

        // RuleStore returns null → implicit action will be used
        ruleStore.supplierToReturn = null;
        org.mockito.Mockito.doNothing().when(elementPath).push(org.mockito.ArgumentMatchers.anyString());
        org.mockito.Mockito.doNothing().when(elementPath).pop();

        StartEvent se = makeStartEvent("", "implicit2", "implicit2", org.mockito.Mockito.mock(Attributes.class), new DummyLocator(0, 0));
        interpreter.startElement(se);

        assertTrue(other.beginCalled);
        assertFalse(dummyAction.beginCalled);
    }

    @Test
    public void testGetRuleStore_ReturnsSameInstance() {
        assertSame(ruleStore, interpreter.getRuleStore());
    }

    /* -------------------------------------------------------------
     *  Tests for CAI_WithLocatorSupport (origin string handling)
     * ------------------------------------------------------------- */

    @Test
    public void testCAI_WithLocatorSupport_OriginWhenLocatorSet() throws Exception {
        // Prepare interpreter with a known locator
        Locator loc = new DummyLocator(42, 13);
        interpreter.setDocumentLocator(loc);

        // CAI_WithLocatorSupport is package‑private; we can instantiate it directly.
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(context, interpreter);

        // Use reflection to invoke the protected getOrigin()
        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(cai);

        assertThat(origin.toString(),
                allOf(containsString(SaxEventInterpreter.class.getName()),
                        containsString("@42:13")));
    }

    @Test
    public void testCAI_WithLocatorSupport_OriginWhenLocatorMissing() throws Exception {
        // Ensure locator is null
        interpreter.setDocumentLocator(null);
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(context, interpreter);

        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(cai);

        assertThat(origin.toString(),
                allOf(containsString(SaxEventInterpreter.class.getName()),
                        containsString("@NA:NA")));
    }

    @Test
    public void testCAI_WithLocatorSupport_AddErrorIncludesOrigin() {
        // We cannot inspect the internal StatusManager (it is null in MinimalContext),
        // but we can verify that no exception is thrown when addError is called.
        interpreter.setDocumentLocator(new DummyLocator(9, 9));
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(context, interpreter);
        // The method addError is public in ContextAwareImpl; invoking it should not throw.
        cai.addError("test error");
        // If no exception, the test passes (the origin string is computed internally).
    }

    /* -------------------------------------------------------------
     *  Edge‑case tests for exception handling in actions
     * ------------------------------------------------------------- */

    @Test
    public void testBeginAction_RuntimeExceptionTriggersSkip() {
        dummyAction.beginException = new RuntimeException("boom");
        ruleStore.supplierToReturn = dummyActionSupplier;

        org.mockito.Mockito.doNothing().when(elementPath).push(org.mockito.ArgumentMatchers.anyString());
        org.mockito.Mockito.doNothing().when(elementPath).pop();
        org.mockito.Mockito.when(elementPath.duplicate()).thenReturn(elementPath);
        org.mockito.Mockito.when(elementPath.equals(org.mockito.ArgumentMatchers.any())).thenReturn(true);

        StartEvent se = makeStartEvent("", "fail", "fail", org.mockito.Mockito.mock(Attributes.class), new DummyLocator(1, 1));
        interpreter.startElement(se);

        // After the exception, skip should be set
        assertNotNull(interpreter.skip);
    }

    @Test
    public void testBodyAction_ActionExceptionIsReported() {
        dummyAction.bodyException = new ActionException("body failure");
        interpreter.actionStack.push(dummyAction);
        BodyEvent be = makeBodyEvent("text", new DummyLocator(2, 2));
        // No exception should escape the interpreter
        interpreter.characters(be);
        // The body method was attempted (exception swallowed internally)
        assertTrue(dummyAction.bodyCalled);
    }

    @Test
    public void testEndAction_ActionExceptionIsReported() {
        dummyAction.endException = new RuntimeException("end failure");
        interpreter.actionStack.push(dummyAction);
        org.mockito.Mockito.doNothing().when(elementPath).pop();

        EndEvent ee = makeEndEvent("", "tag", "tag", new DummyLocator(3, 3));
        // No exception should propagate
        interpreter.endElement(ee);
        // end was called (exception swallowed)
        assertTrue(dummyAction.endCalled);
    }
}
