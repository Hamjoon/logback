package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorActionTest {

    /**
     * Minimal {@link Context} implementation.  All methods are no‑ops or return
     * simple defaults because the tests only need a non‑null instance – the
     * {@code EventEvaluatorAction} does not depend on any concrete context behaviour.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
    }

    /**
     * Helper subclass that exposes the protected methods of {@link EventEvaluatorAction}
     * so that they can be invoked directly from the test code.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ic,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }

        boolean invokeValidPreconditions(SaxEventInterpretationContext ic,
                                         String name,
                                         Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} with a dummy {@link Context}
     * and a {@code null} interpreter – the interpreter is not used by the code
     * paths exercised in this test suite.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    @Test
    public void testBuildCurrentModelCreatesEventEvaluatorModel() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = action.invokeBuildCurrentModel(ic, "eventEvaluator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of EventEvaluatorModel",
                model, instanceOf(EventEvaluatorModel.class));

        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        // The getters are defined in NamedComponentModel – they are part of the public API.
        assertEquals("com.example.MyEvaluator", eem.getClassName());
        assertEquals("myEvaluator", eem.getName());
    }

    @Test
    public void testValidPreconditionsSucceedsWhenNameAttributePresent() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        // name attribute present – required by PreconditionValidator for this action
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.invokeValidPreconditions(ic, "eventEvaluator", attrs);

        // Assert
        assertTrue("validPreconditions should return true when name attribute is present", result);
    }

    @Test
    public void testValidPreconditionsFailsWhenNameAttributeMissing() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.invokeValidPreconditions(ic, "eventEvaluator", attrs);

        // Assert
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    @Test
    public void testBeginPushesModelOnStackWhenPreconditionsMet() throws ActionException {
        // This test exercises the public {@code begin} method inherited from BaseModelAction.
        // When the preconditions are satisfied, the action should create a model and push it
        // onto the SaxEventInterpretationContext's model stack.

        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "stackedEvaluator");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.StackedEvaluator");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        action.begin(ic, "eventEvaluator", attrs);

        // Assert
        assertFalse("Model stack should not be empty after begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertNotNull("Top model on stack should not be null", top);
        assertThat(top, instanceOf(EventEvaluatorModel.class));

        EventEvaluatorModel eem = (EventEvaluatorModel) top;
        assertEquals("com.example.StackedEvaluator", eem.getClassName());
        assertEquals("stackedEvaluator", eem.getName());
    }

    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsFail() throws ActionException {
        // Arrange: omit the required name attribute → preconditions fail
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        action.begin(ic, "eventEvaluator", attrs);

        // Assert
        assertTrue("Model stack should remain empty when preconditions fail", ic.isModelStackEmpty());
    }
}
