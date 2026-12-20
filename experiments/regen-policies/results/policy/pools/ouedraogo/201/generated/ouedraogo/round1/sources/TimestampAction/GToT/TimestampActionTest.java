package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link TimestampAction}.
 *
 * The test class follows the workflow described in the task:
 *
 * 1. List public methods (inherited from {@link BaseModelAction}):
 *    - {@code void begin(SaxEventInterpretationContext, String, Attributes)}
 *    - {@code void body(SaxEventInterpretationContext, String)}
 *    - {@code void end(SaxEventInterpretationContext, String)}
 *
 *    The class under test overrides two protected methods:
 *    - {@code boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)}
 *    - {@code Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
 *
 * 2. Provide basic tests for the overridden methods.
 * 3. Identify edge‑cases (missing/empty attributes) and test them.
 * 4. Merge everything into a single test file.
 */
public class TimestampActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores attribute
     * name/value pairs in a {@link Map}. Only {@link #getValue(String)} is
     * required for the code under test; all other methods return defaults.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        void set(String name, String value) {
            map.put(name, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return "";
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            // Not used by TimestampAction
            return null;
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Very small stub implementation of {@link Context}.  The test does not
     * rely on any Context behaviour, it only needs an instance to satisfy the
     * constructor of {@link SaxEventInterpretationContext}.
     */
    private static class DummyContext implements Context {
        // All methods are no‑ops – the interface has many methods, but for the
        // purpose of these tests we can leave them empty.
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void addTurboFilter(ch.qos.logback.core.spi.TurboFilter tf) {}
        @Override public void reset() {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
    }

    // -----------------------------------------------------------------------
    // Helper to invoke protected methods via reflection
    // -----------------------------------------------------------------------
    private static boolean invokeValidPreconditions(TimestampAction action,
                                                     SaxEventInterpretationContext ctx,
                                                     String elementName,
                                                     Attributes attrs) throws Exception {
        java.lang.reflect.Method m = TimestampAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class,
                        String.class, Attributes.class);
        m.setAccessible(true);
        return (boolean) m.invoke(action, ctx, elementName, attrs);
    }

    private static Model invokeBuildCurrentModel(TimestampAction action,
                                                 SaxEventInterpretationContext ctx,
                                                 String elementName,
                                                 Attributes attrs) throws Exception {
        java.lang.reflect.Method m = TimestampAction.class
                .getDeclaredMethod("buildCurrentModel", SaxEventInterpretContext.class,
                        String.class, Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    // -----------------------------------------------------------------------
    // 1. Basic happy‑path test for validPreconditions()
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsWhenAllAttributesPresent() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertTrue("validPreconditions should return true when required attributes are present", result);
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case: missing KEY attribute
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsMissingKey() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        // KEY omitted
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when KEY attribute is missing", result);
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case: empty KEY attribute (all spaces)
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsEmptyKey() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "   "); // all spaces
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when KEY attribute is blank", result);
    }

    // -----------------------------------------------------------------------
    // 4. Edge‑case: missing DATE_PATTERN attribute
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsMissingDatePattern() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        // DATE_PATTERN omitted

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when datePattern attribute is missing", result);
    }

    // -----------------------------------------------------------------------
    // 5. Edge‑case: empty DATE_PATTERN attribute
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsEmptyDatePattern() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, ""); // empty string

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        boolean result = invokeValidPreconditions(action, ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when datePattern is empty", result);
    }

    // -----------------------------------------------------------------------
    // 6. Basic happy‑path test for buildCurrentModel()
    // -----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelAllAttributesSet() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss");
        attrs.set(TimestampAction.TIME_REFERENCE_ATTRIBUTE, "epoch");
        attrs.set(Action.SCOPE_ATTRIBUTE, "context");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        Model model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);
        assertTrue("buildCurrentModel should return a TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("epoch", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }

    // -----------------------------------------------------------------------
    // 7. Edge‑case: optional attributes (timeReference, scope) omitted
    // -----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelOptionalAttributesMissing() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        // TIME_REFERENCE and SCOPE are not set

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        Model model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);
        assertTrue(model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());
        assertNull("timeReference should be null when not supplied", tsModel.getTimeReference());
        assertNull("scopeStr should be null when not supplied", tsModel.getScopeStr());
    }

    // -----------------------------------------------------------------------
    // 8. Verify that the model returned is a fresh instance (not shared)
    // -----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelCreatesNewInstanceEachCall() throws Exception {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs1 = new SimpleAttributes();
        attrs1.set(Action.KEY_ATTRIBUTE, "key1");
        attrs1.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "p1");

        SimpleAttributes attrs2 = new SimpleAttributes();
        attrs2.set(Action.KEY_ATTRIBUTE, "key2");
        attrs2.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "p2");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        Model model1 = invokeBuildCurrentModel(action, ctx, "timestamp", attrs1);
        Model model2 = invokeBuildCurrentModel(action, ctx, "timestamp", attrs2);

        assertNotSame("Each invocation should produce a distinct model instance", model1, model2);
    }

    // -----------------------------------------------------------------------
    // 9. Integration style test: use the public begin() method which internally
    //    calls validPreconditions() and buildCurrentModel().
    // -----------------------------------------------------------------------
    @Test
    public void testBeginPushesModelWhenPreconditionsValid() throws ActionException {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        // The begin() method should succeed (no exception) and push a model onto the stack
        action.begin(ctx, "timestamp", attrs);

        assertFalse("Model stack should not be empty after a successful begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertTrue("Top of the stack should be a TimestampModel", top instanceof TimestampModel);
        TimestampModel ts = (TimestampModel) top;
        assertEquals("myKey", ts.getKey());
        assertEquals("yyyy-MM-dd", ts.getDatePattern());
    }

    // -----------------------------------------------------------------------
    // 10. Integration style test: begin() should NOT push a model when
    //     preconditions are not met (error case). The BaseModelAction.begin()
    //     implementation (from Logback) adds an error and returns without
    //     pushing a model. We verify that the stack stays empty.
    // -----------------------------------------------------------------------
    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsInvalid() throws ActionException {
        TimestampAction action = new TimestampAction();

        SimpleAttributes attrs = new SimpleAttributes();
        // Missing required attributes
        // attrs.set(Action.KEY_ATTRIBUTE, "myKey");
        // attrs.set(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(), null);

        action.begin(ctx, "timestamp", attrs);

        assertTrue("Model stack must be empty when preconditions fail", ctx.isModelStackEmpty());
    }
}
