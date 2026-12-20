package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qqs.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /* ------------------------------------------------------------
     * Simple stub implementations for the Logback interfaces
     * ------------------------------------------------------------ */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public String getOrigin() { return null; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    private static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(StatusManager sm) { }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus("INFO: " + msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus("INFO: " + msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus("WARN: " + msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus("WARN: " + msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus("ERROR: " + msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus("ERROR: " + msg)); }
        @Override public void addStatus(Status status) { add(status); }
    }

    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "testContext"; }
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

    private static class SimpleRuleStore implements RuleStore {
        private final Map<String, Supplier<Action>> map = new HashMap<>();

        void addRule(String pattern, Supplier<Action> supplier) {
            map.put(pattern, supplier);
        }

        @Override public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {}
        @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
        @Override public Supplier<Action> matchActions(ElementPath elementPath) {
            // use the stable string representation as key
            return map.get(elementPath.toString());
        }
        @Override public void addTransparentPathPart(String pathPart) {}
        @Override public void addPathPathMapping(String originalName, String modifiedName) {}
    }

    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;
        final List<String> bodies = new ArrayList<>();
        final String name;

        RecordingAction(String name) { this.name = name; }

        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            beginCalled = true;
        }

        @Override public void body(SaxEventInterpretationContext intercon, String body) {
            bodies.add(body);
        }

        @Override public void end(SaxEventInterpretationContext intercon, String name) {
            endCalled = true;
        }

        @Override public String toString() { return "RecordingAction[" + this.name + "]"; }
    }

    private static class ExceptionThrowingAction extends Action {
        final boolean throwInBegin;
        final boolean throwInBody;
        final boolean throwInEnd;
        final boolean runtimeInBegin;
        final boolean runtimeInEnd;

        ExceptionThrowingAction(boolean throwInBegin, boolean throwInBody, boolean throwInEnd,
                                boolean runtimeInBegin, boolean runtimeInEnd) {
            this.throwInBegin = throwInBegin;
            this.throwInBody = throwInBody;
            this.throwInEnd = throwInEnd;
            this.runtimeInBegin = runtimeInBegin;
            this.runtimeInEnd = runtimeInEnd;
        }

        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            if (runtimeInBegin) throw new RuntimeException("runtime in begin");
            if (throwInBegin) throw new ActionException("action exception in begin");
        }

        @Override public void body(SaxEventInterpretationContext intercon, String body) throws ActionException {
            if (throwInBody) throw new ActionException("action exception in body");
        }

        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            if (runtimeInEnd) throw new RuntimeException("runtime in end");
            if (throwInEnd) throw new ActionException("action exception in end");
        }

        @Override public String toString() { return "ExceptionThrowingAction"; }
    }

    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) { this.line = line; this.column = column; }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /* ------------------------------------------------------------
     * Helper to create a StartEvent with minimal data
     * ------------------------------------------------------------ */
    private static StartEvent createStartEvent(String localName, String qName, Attributes attrs) {
        return new StartEvent() {
            @Override public String getNamespaceURI() { return ""; }
            @Override public String getLocalName() { return localName; }
            @Override public String getQName() { return qName; }
            @Override public Locator getLocator() { return new SimpleLocator(1, 1); }
            @Override public Attributes getAttributes() { return attrs; }
        };
    }

    private static BodyEvent createBodyEvent(String text) {
        return new BodyEvent() {
            @Override public String getNamespaceURI() { return ""; }
            @Override public String getLocalName() { return ""; }
            @Override public String getQName() { return ""; }
            @Override public Locator getLocator() { return new SimpleLocator(2, 3); }
            @Override public String getText() { return text; }
        };
    }

    private static EndEvent createEndEvent(String localName, String qName) {
        return new EndEvent() {
            @Override public String getNamespaceURI() { return ""; }
            @Override public String getLocalName() { return localName; }
            @Override public String getQName() { return qName; }
            @Override public Locator getLocator() { return new SimpleLocator(3, 4); }
        };
    }

    /* ------------------------------------------------------------
     * 1. getTagName tests
     * ------------------------------------------------------------ */
    @Test
    public void testGetTagNamePrefersLocalName() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        assertEquals("local", sei.getTagName("local", "qName"));
    }

    @Test
    public void testGetTagNameFallsBackToQNameWhenLocalNameEmpty() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        assertEquals("qName", sei.getTagName("", "qName"));
        assertEquals("qName", sei.getTagName(null, "qName"));
    }

    /* ------------------------------------------------------------
     * 2. startElement with a matching rule
     * ------------------------------------------------------------ */
    @Test
    public void testStartElementAppliesMatchingAction() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        RecordingAction action = new RecordingAction("test");
        rs.addRule("root", () -> action);

        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        Attributes attrs = new AttributesImpl();
        StartEvent se = createStartEvent("root", "root", attrs);
        sei.startElement(se);

        // elementPath should contain "root"
        assertEquals(1, sei.getCopyOfElementPath().size());
        assertEquals("root", sei.getCopyOfElementPath().peekLast());

        // action should have been invoked
        assertTrue(action.beginCalled);
    }

    /* ------------------------------------------------------------
     * 3. startElement uses implicit action when ruleStore returns null
     * ------------------------------------------------------------ */
    @Test
    public void testStartElementUsesImplicitActionWhenNoRuleMatch() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // empty, returns null
        RecordingAction implicit = new RecordingAction("implicit");
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        sei.setImplicitActionSupplier(() -> implicit);

        Attributes attrs = new AttributesImpl();
        StartEvent se = createStartEvent("any", "any", attrs);
        sei.startElement(se);

        // implicit action should have been called
        assertTrue(implicit.beginCalled);
    }

    /* ------------------------------------------------------------
     * 4. startElement logs error when no rule and no implicit supplier
     * ------------------------------------------------------------ */
    @Test
    public void testStartElementLogsErrorWhenNoActionAvailable() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // no rules
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        // do NOT set implicitActionSupplier

        Attributes attrs = new AttributesImpl();
        StartEvent se = createStartEvent("missing", "missing", attrs);
        sei.startElement(se);

        // error should be recorded in the status manager
        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        boolean found = statuses.stream().anyMatch(st -> st.getMessage().contains("no applicable action"));
        assertTrue("Expected an error status about no applicable action", found);
    }

    /* ------------------------------------------------------------
     * 5. characters invokes body on the current action
     * ------------------------------------------------------------ */
    @Test
    public void testCharactersInvokesBodyWhenNonEmpty() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        RecordingAction action = new RecordingAction("bodyTest");
        rs.addRule("elem", () -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // push start element so that action is on the stack
        StartEvent se = createStartEvent("elem", "elem", new AttributesImpl());
        sei.startElement(se);

        // now send body event
        BodyEvent be = createBodyEvent("   hello world   ");
        sei.characters(be);

        assertEquals(1, action.bodies.size());
        assertEquals("hello world", action.bodies.get(0));
    }

    @Test
    public void testCharactersIgnoresEmptyOrNullBody() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        RecordingAction action = new RecordingAction("ignoreBody");
        rs.addRule("elem", () -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        StartEvent se = createStartEvent("elem", "elem", new AttributesImpl());
        sei.startElement(se);

        // null body
        BodyEvent nullBody = createBodyEvent(null);
        sei.characters(nullBody);
        // empty after trim
        BodyEvent emptyBody = createBodyEvent("   ");
        sei.characters(emptyBody);

        assertTrue(action.bodies.isEmpty());
    }

    /* ------------------------------------------------------------
     * 6. endElement invokes end on the action (non‑NOP)
     * ------------------------------------------------------------ */
    @Test
    public void testEndElementCallsEndOnAction() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        RecordingAction action = new RecordingAction("endTest");
        rs.addRule("leaf", () -> action);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        StartEvent se = createStartEvent("leaf", "leaf", new AttributesImpl());
        sei.startElement(se);

        EndEvent ee = createEndEvent("leaf", "leaf");
        sei.endElement(ee);

        assertTrue(action.endCalled);
    }

    /* ------------------------------------------------------------
     * 7. begin action throws ActionException -> skip logic
     * ------------------------------------------------------------ */
    @Test
    public void testBeginActionExceptionTriggersSkip() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        ExceptionThrowingAction bad = new ExceptionThrowingAction(true, false, false, false, false);
        rs.addRule("bad", () -> bad);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        StartEvent seBad = createStartEvent("bad", "bad", new AttributesImpl());
        sei.startElement(seBad);

        // after exception, skip should be set to current elementPath
        // next child start should push NOP and not call its begin
        StartEvent seChild = createStartEvent("child", "child", new AttributesImpl());
        sei.startElement(seChild); // should be skipped

        // End of child should clear skip when elementPath matches
        EndEvent eeChild = createEndEvent("child", "child");
        sei.endElement(eeChild);

        // End of bad should now be processed (but action is NOP, so nothing)
        EndEvent eeBad = createEndEvent("bad", "bad");
        sei.endElement(eeBad);

        // Verify that an error was logged
        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        boolean found = statuses.stream().anyMatch(st -> st.getMessage().contains("ActionException in Action for tag [bad]"));
        assertTrue("Expected an error status about ActionException", found);
    }

    /* ------------------------------------------------------------
     * 8. begin action throws RuntimeException -> skip logic
     * ------------------------------------------------------------ */
    @Test
    public void testBeginRuntimeExceptionTriggersSkip() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        ExceptionThrowingAction bad = new ExceptionThrowingAction(false, false, false, true, false);
        rs.addRule("runtime", () -> bad);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        StartEvent se = createStartEvent("runtime", "runtime", new AttributesImpl());
        sei.startElement(se);

        // Verify error logged
        List<Status> sts = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        boolean found = sts.stream().anyMatch(st -> st.getMessage().contains("RuntimeException in Action for tag [runtime]"));
        assertTrue(found);
    }

    /* ------------------------------------------------------------
     * 9. body action throws ActionException -> error logged
     * ------------------------------------------------------------ */
    @Test
    public void testBodyActionExceptionIsLogged() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        ExceptionThrowingAction bad = new ExceptionThrowingAction(false, true, false, false, false);
        rs.addRule("elem", () -> bad);
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        sei.startElement(createStartEvent("elem", "elem", new AttributesImpl()));
        sei.characters(createBodyEvent("some text"));

        List<Status> sts = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        boolean found = sts.stream().anyMatch(st -> st.getMessage().contains("Exception in body() method"));
        assertTrue(found);
    }

    /* ------------------------------------------------------------
     * 10. end action throws ActionException and RuntimeException
     * ------------------------------------------------------------ */
    @Test
    public void testEndActionExceptionsAreLogged() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();

        // Action that throws ActionException in end
        ExceptionThrowingAction ae = new ExceptionThrowingAction(false, false, true, false, false);
        rs.addRule("ae", () -> ae);
        SaxEventInterpreter seiAe = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        seiAe.startElement(createStartEvent("ae", "ae", new AttributesImpl()));
        seiAe.endElement(createEndEvent("ae", "ae"));
        List<Status> stsAe = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertTrue(stsAe.stream().anyMatch(st -> st.getMessage().contains("ActionException in Action for tag [ae]")));

        // Action that throws RuntimeException in end
        ExceptionThrowingAction re = new ExceptionThrowingAction(false, false, false, false, true);
        rs.addRule("re", () -> re);
        SaxEventInterpreter seiRe = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        seiRe.startElement(createStartEvent("re", "re", new AttributesImpl()));
        seiRe.endElement(createEndEvent("re", "re"));
        List<Status> stsRe = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertTrue(stsRe.stream().anyMatch(st -> st.getMessage().contains("RuntimeException in Action for tag [re]")));
    }

    /* ------------------------------------------------------------
     * 11. getApplicableAction returns implicit when ruleStore returns null
     * ------------------------------------------------------------ */
    @Test
    public void testGetApplicableActionUsesImplicitWhenNoRule() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore(); // no rule
        RecordingAction implicit = new RecordingAction("implicit");
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        sei.setImplicitActionSupplier(() -> implicit);

        // Call package‑private method directly (same package)
        Action a = sei.getApplicableAction(new ElementPath(), new AttributesImpl());
        assertSame(implicit, a);
    }

    /* ------------------------------------------------------------
     * 12. getCopyOfElementPath returns a duplicate (modifying it does not affect interpreter)
     * ------------------------------------------------------------ */
    @Test
    public void testGetCopyOfElementPathIsIndependent() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        sei.startElement(createStartEvent("a", "a", new AttributesImpl()));
        ElementPath copy = sei.getCopyOfElementPath();
        copy.push("extra");
        // original path should not contain "extra"
        assertEquals(1, sei.getCopyOfElementPath().size());
    }

    /* ------------------------------------------------------------
     * 13. CAI_WithLocatorSupport origin string reflects locator
     * ------------------------------------------------------------ */
    @Test
    public void testCAI_WithLocatorSupportOriginStringUsesLocator() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        // set a locator on the interpreter
        Locator loc = new SimpleLocator(10, 20);
        sei.setDocumentLocator(loc);

        // access private field 'cai' via reflection
        java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("cai");
        f.setAccessible(true);
        CAI_WithLocatorSupport cai = (CAI_WithLocatorSupport) f.get(sei);

        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(cai);
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals(expected, origin);
    }

    /* ------------------------------------------------------------
     * 14. getEventPlayer returns the same instance that was created
     * ------------------------------------------------------------ */
    @Test
    public void testGetEventPlayerReturnsConstructedInstance() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        List<SaxEvent> events = new ArrayList<>();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), events);
        EventPlayer ep = sei.getEventPlayer();
        assertNotNull(ep);
        assertSame(events, ep.getCopyOfPlayerEventList());
    }

    /* ------------------------------------------------------------
     * 15. locator getter / setter work
     * ------------------------------------------------------------ */
    @Test
    public void testLocatorGetterSetter() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());

        Locator loc = new SimpleLocator(5, 6);
        sei.setDocumentLocator(loc);
        assertSame(loc, sei.getLocator());
    }

    /* ------------------------------------------------------------
     * 16. getRuleStore returns the supplied instance
     * ------------------------------------------------------------ */
    @Test
    public void testGetRuleStoreReturnsSuppliedInstance() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore rs = new SimpleRuleStore();
        SaxEventInterpreter sei = new SaxEventInterpreter(ctx, rs, new ElementPath(), Collections.emptyList());
        assertSame(rs, sei.getRuleStore());
    }
}
