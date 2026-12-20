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
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpreter}.
 *
 * The tests cover:
 *   • All public methods (basic sanity checks)
 *   • Normal processing of start‑element / body / end‑element with a real Action
 *   • Edge cases such as null locators and missing actions (NOP fallback)
 *   • Exception handling in {@code begin}, {@code body} and {@code end}
 *
 * No external library code is used – only the classes that appear in the
 * supplied source and simple test doubles created in this file.
 */
public class SaxEventInterpreterTest {

    /** Simple {@link Context} implementation that records added error messages. */
    private static class SimpleContext implements Context {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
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

        // The ContextAwareImpl implementation forwards errors to the context's
        // StatusManager.  For the purpose of these tests we simply capture the
        // message strings via the {@code addError(String)} method below.
        @Override public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        // Unused methods of ContextAware – provide empty implementations.
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}

        /** Returns the list of error messages that were recorded. */
        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** A very small {@link Action} implementation that records the calls it receives. */
    private static class RecordingAction extends Action {
        private String begunTag;
        private Attributes begunAttributes;
        private String body;
        private String endedTag;
        private boolean beginCalled;
        private boolean bodyCalled;
        private boolean endCalled;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            beginCalled = true;
            begunTag = name;
            begunAttributes = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) {
            bodyCalled = true;
            this.body = body;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) {
            endCalled = true;
            endedTag = name;
        }

        // getters for assertions
        public boolean isBeginCalled() { return beginCalled; }
        public boolean isBodyCalled() { return bodyCalled; }
        public boolean isEndCalled() { return endCalled; }
        public String getBegunTag() { return begunTag; }
        public Attributes getBegunAttributes() { return begunAttributes; }
        public String getBody() { return body; }
        public String getEndedTag() { return endedTag; }
    }

    /** A {@link RuleStore} stub that can be programmed with a single supplier. */
    private static class StubRuleStore extends RuleStore {
        private Supplier<Action> supplierToReturn;

        public StubRuleStore(Supplier<Action> supplier) {
            this.supplierToReturn = supplier;
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            // The test does not need a sophisticated matching algorithm – we simply
            // return the preset supplier (which may be null to trigger the implicit path).
            return supplierToReturn;
        }
    }

    /** Minimal {@link Locator} implementation used in tests. */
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

    private SimpleContext context;
    private ElementPath elementPath;               // will be a Mockito mock
    private List<SaxEvent> emptyEventList;

    @Before
    public void setUp() {
        context = new SimpleContext();
        elementPath = mock(ElementPath.class);
        // elementPath.duplicate() must return a (different) mock that equals itself.
        when(elementPath.duplicate()).thenReturn(elementPath);
        emptyEventList = Collections.emptyList();
    }

    /** -----------------------------------------------------------------
     *  1.  Public API sanity checks (no side effects)
     *  ----------------------------------------------------------------- */
    @Test
    public void testGettersAndSetters() {
        RuleStore dummyStore = mock(RuleStore.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, dummyStore, elementPath, emptyEventList);

        // getEventPlayer should never be null (constructed in the ctor)
        assertNotNull(interpreter.getEventPlayer());

        // getCopyOfElementPath returns a duplicate of the supplied path
        assertSame(elementPath, interpreter.getCopyOfElementPath());

        // getSaxEventInterpretationContext must be non‑null
        assertNotNull(interpreter.getSaxEventInterpretationContext());

        // startDocument does nothing but must not throw
        interpreter.startDocument();

        // Locator handling
        assertNull(interpreter.getLocator());
        Locator loc = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        // RuleStore getter
        assertSame(dummyStore, interpreter.getRuleStore());
    }

    /** -----------------------------------------------------------------
     *  2.  Normal processing flow: start‑element → characters → end‑element
     *  ----------------------------------------------------------------- */
    @Test
    public void testNormalProcessingFlow() {
        // Prepare a RecordingAction and make the RuleStore return it
        RecordingAction action = new RecordingAction();
        StubRuleStore ruleStore = new StubRuleStore(() -> action);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

        // --- startElement -------------------------------------------------
        StartEvent startEvent = mock(StartEvent.class);
        Attributes attrs = mock(Attributes.class);
        Locator startLoc = new SimpleLocator(1, 5);
        when(startEvent.getLocator()).thenReturn(startLoc);
        when(startEvent.namespaceURI).thenReturn("");
        when(startEvent.localName).thenReturn("testTag");
        when(startEvent.qName).thenReturn("");
        when(startEvent.attributes).thenReturn(attrs);

        interpreter.startElement(startEvent);

        // verify that begin was called with the correct tag name and attributes
        assertTrue(action.isBeginCalled());
        assertEquals("testTag", action.getBegunTag());
        assertSame(attrs, action.getBegunAttributes());

        // --- characters ---------------------------------------------------
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.locator).thenReturn(new SimpleLocator(2, 10));
        when(bodyEvent.getText()).thenReturn("  some   text  ");
        interpreter.characters(bodyEvent);

        // body should be trimmed and passed to the action
        assertTrue(action.isBodyCalled());
        assertEquals("some   text", action.getBody());

        // --- endElement ---------------------------------------------------
        EndEvent endEvent = mock(EndEvent.class);
        when(endEvent.locator).thenReturn(new SimpleLocator(3, 1));
        when(endEvent.namespaceURI).thenReturn("");
        when(endEvent.localName).thenReturn("testTag");
        when(endEvent.qName).thenReturn("");

        interpreter.endElement(endEvent);

        // end must have been called with the same tag name
        assertTrue(action.isEndCalled());
        assertEquals("testTag", action.getEndedTag());
    }

    /** -----------------------------------------------------------------
     *  3.  When RuleStore yields no action the interpreter must fall back
     *      to the implicit action supplier (NOP) and must not throw.
     *  ----------------------------------------------------------------- */
    @Test
    public void testImplicitActionFallback() {
        // RuleStore returns null → interpreter will call the implicit supplier
        StubRuleStore ruleStore = new StubRuleStore(null);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

        // supply a simple implicit action (a NOPAction is fine)
        interpreter.setImplicitActionSupplier(() -> new NOPAction());

        // mock a start event
        StartEvent startEvent = mock(StartEvent.class);
        when(startEvent.getLocator()).thenReturn(null);
        when(startEvent.namespaceURI).thenReturn("");
        when(startEvent.localName).thenReturn("unknownTag");
        when(startEvent.qName).thenReturn("");
        when(startEvent.attributes).thenReturn(mock(Attributes.class));

        // No exception should be thrown even though there is no applicable action
        interpreter.startElement(startEvent);

        // characters with empty body must be ignored without error
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.locator).thenReturn(null);
        when(bodyEvent.getText()).thenReturn("   "); // whitespace only
        interpreter.characters(bodyEvent);

        // end element should simply pop the NOP action
        EndEvent endEvent = mock(EndEvent.class);
        when(endEvent.locator).thenReturn(null);
        when(endEvent.namespaceURI).thenReturn("");
        when(endEvent.localName).thenReturn("unknownTag");
        when(endEvent.qName).thenReturn("");
        interpreter.endElement(endEvent);

        // No errors should have been recorded in the context
        assertTrue(context.getErrorMessages().isEmpty());
    }

    /** -----------------------------------------------------------------
     *  4.  Exception handling – ActionException in begin, body and end.
     *      The interpreter must swallow the exception, set the skip flag and
     *      report the error via the CAI_WithLocatorSupport (which ends up in
     *      the context's error list).
     *  ----------------------------------------------------------------- */
    @Test
    public void testExceptionHandlingInActions() {
        // Action that throws ActionException in every lifecycle method
        Action explodingAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
                throw new ActionException("boom in begin");
            }

            @Override
            public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
                throw new ActionException("boom in body");
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                throw new ActionException("boom in end");
            }
        };

        StubRuleStore ruleStore = new StubRuleStore(() -> explodingAction);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

        // ---- begin throws ------------------------------------------------
        StartEvent startEvent = mock(StartEvent.class);
        when(startEvent.getLocator()).thenReturn(new SimpleLocator(5, 1));
        when(startEvent.namespaceURI).thenReturn("");
        when(startEvent.localName).thenReturn("badTag");
        when(startEvent.qName).thenReturn("");
        when(startEvent.attributes).thenReturn(mock(Attributes.class));

        interpreter.startElement(startEvent);
        // The exception is swallowed – the test only checks that processing continues
        assertFalse(context.getErrorMessages().isEmpty());
        assertThat(context.getErrorMessages().get(0), org.hamcrest.Matchers.containsString("ActionException in Action for tag [badTag]"));

        // ---- body throws -------------------------------------------------
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.locator).thenReturn(new SimpleLocator(6, 2));
        when(bodyEvent.getText()).thenReturn("payload");
        interpreter.characters(bodyEvent);
        // second error message should refer to body()
        assertEquals(2, context.getErrorMessages().size());
        assertThat(context.getErrorMessages().get(1), org.hamcrest.Matchers.containsString("Exception in body() method for action"));

        // ---- end throws --------------------------------------------------
        EndEvent endEvent = mock(EndEvent.class);
        when(endEvent.locator).thenReturn(new SimpleLocator(7, 3));
        when(endEvent.namespaceURI).thenReturn("");
        when(endEvent.localName).thenReturn("badTag");
        when(endEvent.qName).thenReturn("");
        interpreter.endElement(endEvent);
        // third error message should refer to end()
        assertEquals(3, context.getErrorMessages().size());
        assertThat(context.getErrorMessages().get(2), org.hamcrest.Matchers.containsString("ActionException in Action for tag [badTag]"));
    }

    /** -----------------------------------------------------------------
     *  5.  getLocator returns the locator that was set via setDocumentLocator
     *      or via the last event processed.
     *  ----------------------------------------------------------------- */
    @Test
    public void testLocatorPropagation() {
        RuleStore dummyStore = mock(RuleStore.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, dummyStore, elementPath, emptyEventList);

        // initially null
        assertNull(interpreter.getLocator());

        // set directly
        Locator loc = new SimpleLocator(12, 34);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());

        // startElement should replace the locator with the one from the event
        StartEvent startEvent = mock(StartEvent.class);
        Locator startLoc = new SimpleLocator(13, 1);
        when(startEvent.getLocator()).thenReturn(startLoc);
        when(startEvent.namespaceURI).thenReturn("");
        when(startEvent.localName).thenReturn("a");
        when(startEvent.qName).thenReturn("");
        when(startEvent.attributes).thenReturn(mock(Attributes.class));
        interpreter.startElement(startEvent);
        assertSame(startLoc, interpreter.getLocator());

        // characters event updates it again
        BodyEvent bodyEvent = mock(BodyEvent.class);
        Locator bodyLoc = new SimpleLocator(14, 5);
        when(bodyEvent.locator).thenReturn(bodyLoc);
        when(bodyEvent.getText()).thenReturn("x");
        interpreter.characters(bodyEvent);
        assertSame(bodyLoc, interpreter.getLocator());

        // endElement updates it once more
        EndEvent endEvent = mock(EndEvent.class);
        Locator endLoc = new SimpleLocator(15, 9);
        when(endEvent.locator).thenReturn(endLoc);
        when(endEvent.namespaceURI).thenReturn("");
        when(endEvent.localName).thenReturn("a");
        when(endEvent.qName).thenReturn("");
        interpreter.endElement(endEvent);
        assertSame(endLoc, interpreter.getLocator());
    }
}
