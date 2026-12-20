package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefActionTest {

    /**
     * A thin concrete subclass that simply exposes the protected methods of
     * {@link AppenderRefAction} so that they can be invoked directly from the test
     * code.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates an {@link Attributes} instance containing the
     * {@code ref} attribute (the constant name is {@link JoranConstants#REF_ATTRIBUTE}).
     */
    private Attributes attributesWithRef(String refValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (refValue != null) {
            attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", refValue);
        }
        return attrs;
    }

    @Test
    public void testValidPreconditionsWithRefAttribute() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Mock the required context objects – they are not used by PreconditionValidator
        // for the simple “ref must be present” rule.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes attrs = attributesWithRef("myAppender");

        boolean result = action.callValidPreconditions(ic, "appender-ref", attrs);
        assertTrue("validPreconditions should return true when ref attribute is present", result);
    }

    @Test
    public void testValidPreconditionsMissingRefAttribute() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Attributes without a REF attribute
        Attributes attrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(ic, "appender-ref", attrs);
        assertFalse("validPreconditions should return false when ref attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModelSetsRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        String expectedRef = "fileAppender";
        Attributes attrs = attributesWithRef(expectedRef);

        Model model = action.callBuildCurrentModel(ic, "appender-ref", attrs);
        assertThat("Returned model should be an instance of AppenderRefModel",
                model, instanceOf(AppenderRefModel.class));

        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("AppenderRefModel.ref should match the attribute value", expectedRef, arm.getRef());
    }

    @Test
    public void testBuildCurrentModelWhenRefMissing() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes attrs = new AttributesImpl(); // no REF attribute

        Model model = action.callBuildCurrentModel(ic, "appender-ref", attrs);
        assertThat(model, instanceOf(AppenderRefModel.class));

        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("AppenderRefModel.ref should be null when REF attribute is absent", arm.getRef());
    }

    @Test
    public void testBeginPushesModelWhenPreconditionsPass() throws ActionException {
        AppenderRefAction action = new AppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes attrs = attributesWithRef("console");

        // Preconditions are satisfied, begin should push the model onto the stack
        action.begin(ic, "appender-ref", attrs);

        assertFalse("Model stack should not be empty after successful begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertThat(top, instanceOf(AppenderRefModel.class));
        assertEquals("console", ((AppenderRefModel) top).getRef());
    }

    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsFail() throws ActionException {
        AppenderRefAction action = new AppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // No REF attribute -> preconditions fail
        Attributes attrs = new AttributesImpl();

        action.begin(ic, "appender-ref", attrs);

        assertTrue("Model stack should remain empty when preconditions fail", ic.isModelStackEmpty());
    }

    @Test
    public void testEndPopsModel() throws ActionException {
        AppenderRefAction action = new AppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes attrs = attributesWithRef("file");

        // First call begin – this should push a model
        action.begin(ic, "appender-ref", attrs);
        assertFalse("Model stack should contain a model after begin()", ic.isModelStackEmpty());

        // Now call end – this should pop the model
        action.end(ic, "appender-ref");
        assertTrue("Model stack should be empty after end()", ic.isModelStackEmpty());
    }

    @Test
    public void testBodyIsNoOp() throws ActionException {
        // The BaseModelAction implementation of body does nothing; we just verify that
        // calling it does not throw and does not affect the model stack.
        AppenderRefAction action = new AppenderRefAction();

        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Push a dummy model so that the stack is non‑empty
        Model dummy = new Model();
        ic.pushModel(dummy);
        int sizeBefore = ic.getCopyOfModelStack().size();

        action.body(ic, "some body text");

        int sizeAfter = ic.getCopyOfModelStack().size();
        assertEquals("Calling body() should not modify the model stack", sizeBefore, sizeAfter);
    }
}
