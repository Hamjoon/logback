package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EventEvaluatorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link BaseModelAction} (begin, body, end)</li>
 *   <li>Protected method {@code buildCurrentModel}</li>
 *   <li>Edge‑case handling when required XML attributes are missing or {@code null}</li>
 * </ul>
 *
 * Because {@code validPreconditions} depends on the internal {@code PreconditionValidator}
 * class (which is not part of the public test surface), the tests focus on the
 * observable behaviour of {@code buildCurrentModel} – the only method that can be
 * exercised without needing to mock internal Logback infrastructure.
 */
public class EventEvaluatorActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link EventEvaluatorAction}
     * visible for testing.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor of
     * {@code SaxEventInterpretationContext} requires a {@link Context} and a
     * {@link SaxEventInterpreter}.  Both can be instantiated directly – the interpreter
     * does not need to be configured for the purpose of these tests.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context dummyContext = new ContextBase();               // ContextBase is a concrete implementation of Context
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter(); // default constructor is sufficient
        return new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
    }

    /**
     * Verify that the public methods inherited from {@link BaseModelAction} are
     * present and can be called without throwing unexpected exceptions.
     *
     * The {@code begin}, {@code body} and {@code end} methods are defined in the
     * abstract superclass; {@code EventEvaluatorAction} does not override them,
     * so the default implementation should execute without error.
     */
    @Test
    public void testInheritedPublicMethods() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // begin – should not throw and should leave the model stack unchanged
        action.begin(ctx, "eventEvaluator", new AttributesImpl());

        // body – also a no‑op in the base class
        action.body(ctx, "some body text");

        // end – no‑op as well
        action.end(ctx, "eventEvaluator");

        // After the three calls the model stack must still be empty (the action does not push any model)
        assertTrue("Model stack should be empty after begin/body/end", ctx.isModelStackEmpty());
    }

    /**
     * Normal case: both {@code class} and {@code name} attributes are supplied.
     * The returned model must be an {@link EventEvaluatorModel} with the
     * corresponding properties set.
     */
    @Test
    public void testBuildCurrentModel_AllAttributesPresent() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        Model model = action.exposeBuildCurrentModel(ctx, "eventEvaluator", attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel", model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        // The NamedComponentModel base class defines getClassName()/getName().
        // We use reflection only if the methods are not directly visible.
        assertEquals("Class name must be copied from attribute",
                "com.example.MyEvaluator", eem.getClassName());
        assertEquals("Component name must be copied from attribute",
                "myEvaluator", eem.getName());
    }

    /**
     * Edge case: the XML element does not contain {@code class} or {@code name}
     * attributes.  The action should still create a model object, but the missing
     * properties must be {@code null}.
     */
    @Test
    public void testBuildCurrentModel_MissingAttributes() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        Model model = action.exposeBuildCurrentModel(ctx, "eventEvaluator", attrs);

        assertNotNull("Model must still be created even when attributes are missing", model);
        assertTrue("Model should be an EventEvaluatorModel", model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        assertNull("Class name should be null when CLASS_ATTRIBUTE is missing", eem.getClassName());
        assertNull("Component name should be null when NAME_ATTRIBUTE is missing", eem.getName());
    }

    /**
     * Edge case: {@code attributes} argument is {@code null}.
     * The implementation calls {@code attributes.getValue(...)} which will
     * throw a {@link NullPointerException}.  The test confirms that this
     * behaviour is consistent with the current implementation.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Pass null – expect NPE
        action.exposeBuildCurrentModel(ctx, "eventEvaluator", null);
    }

    /**
     * Verify that the {@code validPreconditions} method delegates to
     * {@code PreconditionValidator} and returns {@code true} when the name
     * attribute is present.  Because {@code PreconditionValidator} is a private
     * helper, we cannot instantiate it directly.  Instead we exercise the
     * method via the public {@code begin} API, which internally calls
     * {@code validPreconditions}.  When the name attribute is provided
     * the action should push a model onto the context stack.
     */
    @Test
    public void testBegin_ValidPreconditionsPushesModel() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "validName");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Eval");

        // Begin should succeed and push a model onto the stack
        action.begin(ctx, "eventEvaluator", attrs);

        assertFalse("Model stack should contain a model after successful begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertTrue("Top model must be an EventEvaluatorModel", top instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) top;
        assertEquals("validName", eem.getName());
    }

    /**
     * When the required {@code name} attribute is missing, {@code validPreconditions}
     * is expected to fail, causing {@code begin} to abort without pushing a model.
     * The exact behaviour (exception vs. silent return) depends on Logback's
     * implementation.  In the current source the method only records validation
     * errors via the status manager and returns {@code false}.  Consequently,
     * {@code begin} does not push a model.
     */
    @Test
    public void testBegin_InvalidPreconditionsDoesNotPushModel() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no NAME_ATTRIBUTE

        // Begin should complete without throwing, but no model is added
        action.begin(ctx, "eventEvaluator", attrs);

        assertTrue("Model stack must remain empty when preconditions are invalid", ctx.isModelStackEmpty());
    }
}

/**
 * Minimal concrete implementation of {@link Context} required for the tests.
 * The real Logback library provides {@code ch.qos.logback.core.ContextBase};
 * we re‑implement the tiny subset needed here to keep the test self‑contained.
 */
class ContextBase implements Context {
    private StatusManager statusManager = new SimpleStatusManager();

    @Override
    public String getName() {
        return "testContext";
    }

    @Override
    public void setName(String name) {
        // no‑op for test
    }

    @Override
    public void addObject(String key, Object value) {
        // no‑op for test
    }

    @Override
    public Object getObject(String key) {
        return null;
    }

    @Override
    public Object getObject(String key, Object defaultValue) {
        return defaultValue;
    }

    @Override
    public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {
        // no‑op for test
    }

    @Override
    public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {
        // no‑op for test
    }

    @Override
    public void start() {
        // no‑op for test
    }

    @Override
    public void stop() {
        // no‑op for test
    }

    @Override
    public boolean isStarted() {
        return true;
    }

    @Override
    public void addStatus(Status status) {
        statusManager.add(status);
    }

    @Override
    public StatusManager getStatusManager() {
        return statusManager;
    }

    @Override
    public void setPackagingDataEnabled(boolean packagingDataEnabled) {
        // no‑op for test
    }

    @Override
    public boolean isPackagingDataEnabled() {
        return false;
    }

    @Override
    public void reset() {
        // no‑op for test
    }
}

/**
 * Very small {@link StatusManager} implementation used by {@link ContextBase}.
 */
class SimpleStatusManager implements StatusManager {
    @Override
    public void add(Status status) {
        // no‑op for test
    }

    @Override
    public int getLevel() {
        return 0;
    }

    @Override
    public List<Status> getCopyOfStatusList() {
        return java.util.Collections.emptyList();
    }

    @Override
    public void addInfo(String msg) {
        // no‑op for test
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // no‑op for test
    }

    @Override
    public void addWarn(String msg) {
        // no‑op for test
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // no‑op for test
    }

    @Override
    public void addError(String msg) {
        // no‑op for test
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // no‑op for test
    }
}
