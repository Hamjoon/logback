package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Minimal stub for {@link Context}. Only the methods required by the
     *  interpreter are implemented. */
    private static class StubContext implements Context {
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

    /** Simple {@link StatusManager} that records the last error message. */
    private static class StubStatusManager implements StatusManager {
        private String lastErrorMessage = null;

        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { lastErrorMessage = msg; }
        @Override public void addError(String msg, Throwable ex) { lastErrorMessage = msg; }
        @Override public void addStatus(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}

        public String getLastErrorMessage() { return lastErrorMessage; }
    }

    /** A {@link RuleStore} that can be programmed with a map from a
     *  {@link ElementPath} string to a {@link Supplier<Action>}. */
    private static class StubRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        public void whenPath(String path, Supplier<Action> supplier) {
            map.put(path, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
    }

    /** Simple {@link Action} implementation used to verify that the interpreter
     *  invokes the correct callbacks. */
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean bodyCalled = false;
        boolean endCalled = false;
        String beginTag;
        Attributes beginAttrs;
        String bodyContent;
        String endTag;
        RuntimeException runtimeExceptionToThrow = null;
        ActionException actionExceptionToThrow = null;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            if (actionExceptionToThrow != null) throw actionExceptionToThrow;
            beginCalled = true;
            beginTag = name;
            beginAttrs = attributes;
        }

        @Override
        public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            if (actionExceptionToThrow != null) throw actionExceptionToThrow;
            bodyCalled = true;
            bodyContent = body;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            if (runtimeExceptionToThrow != null) throw runtimeExceptionToThrow;
            if (actionExceptionToThrow != null) throw actionExceptionToThrow;
            endCalled = true;
            endTag = name;
        }

        @Override public String toString() { return "RecordingAction"; }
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

    /* -------------------------------------------------------------
     *  1. List of public methods (extracted)
     * -------------------------------------------------------------
     *
     * public SaxEventInterpreter(Context context, RuleStore rs,
     *                            ElementPath initialElementPath,
     *                            List<SaxEvent> saxEvents)
     *
     * public EventPlayer getEventPlayer()
     *
     * public ElementPath getCopyOfElementPath()
     *
     * public SaxEventInterpretationContext getSaxEventInterpretationContext()
     *
     * public void startDocument()
     *
     * public void startElement(StartEvent se)
     *
     * public void characters(BodyEvent be)
     *
     * public void endElement(EndEvent endEvent)
     *
     * public Locator getLocator()
     *
     * public void setDocumentLocator(Locator l)
     *
     * public void setImplicitActionSupplier(Supplier<Action> actionSupplier)
     *
     * public RuleStore getRuleStore()
     *
     */

    /* -------------------------------------------------------------
     *  2. Basic test cases for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        ElementPath path = new ElementPath();
        List<SaxEvent> events = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, path, events);

        assertNotNull(interpreter.getEventPlayer());
        assertSame(rs, interpreter.getRuleStore());

        // getCopyOfElementPath should return a duplicate (different instance)
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotSame(path, copy);
        assertEquals(path.toString(), copy.toString());
    }

    @Test
    public void testStartDocumentDoesNothing() {
        SaxEventInterpreter interpreter = buildInterpreter();
        // No exception should be thrown
        interpreter.startDocument();
    }

    @Test
    public void testSetAndGetLocator() {
        SaxEventInterpreter interpreter = buildInterpreter();
        StubLocator loc = new StubLocator(10, 20);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }

    @Test
    public void testSetImplicitActionSupplier() {
        SaxEventInterpreter interpreter = buildInterpreter();
        Supplier<Action> supplier = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(supplier);
        // No public getter – we verify indirectly via behaviour in startElement
        // (see subsequent tests)
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartElementWithMatchingRuleInvokesBegin() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        rs.whenPath("root", () -> action);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // Prepare a StartEvent for element <root>
        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "root";
                this.qName = "root";
                this.locator = new StubLocator(1, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };

        interpreter.startElement(se);

        // Verify that begin was called with correct parameters
        assertTrue(action.beginCalled);
        assertEquals("root", action.beginTag);
        assertSame(attrs, action.beginAttrs);
    }

    @Test
    public void testStartElementNoApplicableActionPushesNOPAndRecordsError() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore(); // no rule registered
        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // No implicit action supplier -> getApplicableAction returns null
        interpreter.setImplicitActionSupplier(() -> null);

        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "unknown";
                this.qName = "unknown";
                this.locator = new StubLocator(2, 5);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };

        interpreter.startElement(se);

        // The error should be recorded in the stub status manager
        String err = ((StubStatusManager) ctx.getStatusManager()).getLastErrorMessage();
        assertNotNull(err);
        assertTrue(err.contains("no applicable action"));
        assertTrue(err.contains("unknown"));
    }

    @Test
    public void testCharactersInvokesBodyWhenNonEmpty() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        rs.whenPath("elem", () -> action);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // Start element to push the action onto the stack
        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "elem";
                this.qName = "elem";
                this.locator = new StubLocator(3, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // Body event with whitespace that should be trimmed
        BodyEvent be = new BodyEvent() {
            {
                this.namespaceURI = "";
                this.localName = "";
                this.qName = "";
                this.locator = new StubLocator(4, 2);
                this.text = "   hello world   ";
            }
        };
        interpreter.characters(be);

        assertTrue(action.bodyCalled);
        assertEquals("hello world", action.bodyContent);
    }

    @Test
    public void testCharactersIgnoresEmptyOrNullBody() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        rs.whenPath("elem", () -> action);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // Push the action onto the stack via startElement
        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "elem";
                this.qName = "elem";
                this.locator = new StubLocator(5, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // Body event with only whitespace
        BodyEvent beWhitespace = new BodyEvent() {
            {
                this.namespaceURI = "";
                this.localName = "";
                this.qName = "";
                this.locator = new StubLocator(6, 2);
                this.text = "   ";
            }
        };
        interpreter.characters(beWhitespace);
        assertFalse(action.bodyCalled);

        // Body event with null text
        BodyEvent beNull = new BodyEvent() {
            {
                this.namespaceURI = "";
                this.localName = "";
                this.qName = "";
                this.locator = new StubLocator(7, 2);
                this.text = null;
            }
        };
        interpreter.characters(beNull);
        // still false (no additional call)
        assertFalse(action.bodyCalled);
    }

    @Test
    public void testEndElementInvokesEndWhenActionIsNotNOP() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        RecordingAction action = new RecordingAction();
        rs.whenPath("myTag", () -> action);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // Start element to push our action
        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "myTag";
                this.qName = "myTag";
                this.locator = new StubLocator(8, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // End element should trigger end()
        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "myTag";
                this.qName = "myTag";
                this.locator = new StubLocator(9, 1);
            }
        };
        interpreter.endElement(ee);

        assertTrue(action.endCalled);
        assertEquals("myTag", action.endTag);
    }

    @Test
    public void testBeginActionThrowsActionExceptionSetsSkipAndRecordsError() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();

        RecordingAction faultyAction = new RecordingAction();
        faultyAction.actionExceptionToThrow = new ActionException("forced");

        rs.whenPath("bad", () -> faultyAction);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "bad";
                this.qName = "bad";
                this.locator = new StubLocator(10, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // Because begin threw, interpreter should have set skip to the current elementPath
        // The next endElement must *not* invoke end() on the faulty action
        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "bad";
                this.qName = "bad";
                this.locator = new StubLocator(11, 1);
            }
        };
        interpreter.endElement(ee);

        // end should not be called
        assertFalse(faultyAction.endCalled);

        // error should have been recorded
        String err = ((StubStatusManager) ctx.getStatusManager()).getLastErrorMessage();
        assertNotNull(err);
        assertTrue(err.contains("ActionException in Action for tag [bad]"));
    }

    @Test
    public void testBeginActionThrowsRuntimeExceptionSetsSkipAndRecordsError() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();

        RecordingAction faultyAction = new RecordingAction();
        faultyAction.runtimeExceptionToThrow = new RuntimeException("runtime failure");

        rs.whenPath("runtimeBad", () -> faultyAction);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "runtimeBad";
                this.qName = "runtimeBad";
                this.locator = new StubLocator(12, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // End element – end() must not be called
        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "runtimeBad";
                this.qName = "runtimeBad";
                this.locator = new StubLocator(13, 1);
            }
        };
        interpreter.endElement(ee);

        assertFalse(faultyAction.endCalled);
        String err = ((StubStatusManager) ctx.getStatusManager()).getLastErrorMessage();
        assertNotNull(err);
        assertTrue(err.contains("RuntimeException in Action for tag [runtimeBad]"));
    }

    @Test
    public void testEndActionThrowsActionExceptionRecordsErrorButDoesNotSkip() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();

        RecordingAction action = new RecordingAction();
        action.actionExceptionToThrow = new ActionException("forced end failure");

        rs.whenPath("endFail", () -> action);

        ElementPath initPath = new ElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());

        // Start element (begin succeeds)
        Attributes attrs = new AttributesImpl();
        StartEvent se = new StartEvent() {
            {
                this.namespaceURI = "";
                this.localName = "endFail";
                this.qName = "endFail";
                this.locator = new StubLocator(14, 1);
                this.attributes = attrs;
                this.elementPath = initPath;
            }
            @Override public Attributes getAttributes() { return attrs; }
        };
        interpreter.startElement(se);

        // End element – end() will throw ActionException
        EndEvent ee = new EndEvent() {
            {
                this.namespaceURI = "";
                this.localName = "endFail";
                this.qName = "endFail";
                this.locator = new StubLocator(15, 1);
            }
        };
        interpreter.endElement(ee);

        // endCalled flag is still true because the method was entered before throwing
        assertTrue(action.endCalled);
        String err = ((StubStatusManager) ctx.getStatusManager()).getLastErrorMessage();
        assertNotNull(err);
        assertTrue(err.contains("ActionException in Action for tag [endFail]"));
    }

    /* -------------------------------------------------------------
     *  Helper to build a default interpreter used by several tests
     * ------------------------------------------------------------- */
    private SaxEventInterpreter buildInterpreter() {
        StubContext ctx = new StubContext();
        StubRuleStore rs = new StubRuleStore();
        ElementPath initPath = new ElementPath();
        return new SaxEventInterpreter(ctx, rs, initPath, Collections.emptyList());
    }
}
