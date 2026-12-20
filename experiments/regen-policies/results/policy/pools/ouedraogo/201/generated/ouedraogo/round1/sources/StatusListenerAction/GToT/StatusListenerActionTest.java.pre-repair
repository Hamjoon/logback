package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusListenerActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link StatusListenerAction}
     * visible for the tests.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the implementation under test does not use them.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Convenience method to build an {@link AttributesImpl} containing a single
     * attribute with the name {@link Action#CLASS_ATTRIBUTE}.
     */
    private AttributesImpl attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        // the constants from Action are public static final, we can reuse them directly
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA",
                className == null ? "" : className);
        return attrs;
    }

    // -------------------------------------------------------------------------
    //  Tests for validPreconditions(...)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributeIsPresent() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = attributesWithClass("java.lang.String");

        boolean result = action.callValidPreconditions(ctx, "statusListener", attrs);
        assertTrue("validPreconditions should return true for a non‑empty class name", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsMissing() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // create an AttributesImpl without the CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false when CLASS_ATTRIBUTE is missing", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsEmptyString() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = attributesWithClass("");

        boolean result = action.callValidPreconditions(ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false for empty class name", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsAllSpaces() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = attributesWithClass("   ");

        boolean result = action.callValidPreconditions(ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false for class name consisting only of spaces",
                result);
    }

    // -------------------------------------------------------------------------
    //  Tests for buildCurrentModel(...)
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldReturnStatusListenerModel_WithCorrectClassName() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        AttributesImpl attrs = attributesWithClass(expectedClassName);

        Model model = action.callBuildCurrentModel(ctx, "statusListener", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertThat("Model must be an instance of StatusListenerModel",
                model, instanceOf(StatusListenerModel.class));

        // The StatusListenerModel inherits from ComponentModel which stores the class name.
        // The field is private; we use reflection to verify its value.
        try {
            java.lang.reflect.Field classNameField = model.getClass().getSuperclass()
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object actual = classNameField.get(model);
            assertEquals("Class name stored in the model must match the attribute value",
                    expectedClassName, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access className field via reflection: " + e);
        }
    }

    // -------------------------------------------------------------------------
    //  Integration style test – exercising the public begin() method which
    //  internally calls validPreconditions() and buildCurrentModel().
    // -------------------------------------------------------------------------

    @Test
    public void begin_ShouldPushStatusListenerModel_OnValidAttributes() throws ActionException {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = attributesWithClass("java.lang.String");

        // The begin method is defined in BaseModelAction (superclass).  It should
        // validate pre‑conditions and, if they pass, push the newly created model.
        action.begin(ctx, "statusListener", attrs);

        Model top = ctx.peekModel();
        assertNotNull("Model stack must contain a model after successful begin()", top);
        assertThat(top, instanceOf(StatusListenerModel.class));
    }

    @Test
    public void begin_ShouldNotPushModel_WhenPreconditionsFail() throws ActionException {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Attributes without CLASS_ATTRIBUTE – preconditions must fail.
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ctx, "statusListener", attrs);

        assertTrue("Model stack must remain empty when preconditions fail",
                ctx.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    //  Edge case: very long class name (still syntactically valid)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldAcceptVeryLongClassName() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Build a long but non‑empty class name
        StringBuilder sb = new StringBuilder("com.example.");
        for (int i = 0; i < 100; i++) {
            sb.append('A');
        }
        String longClassName = sb.toString();

        AttributesImpl attrs = attributesWithClass(longClassName);
        boolean result = action.callValidPreconditions(ctx, "statusListener", attrs);
        assertTrue("validPreconditions should accept a very long but non‑empty class name", result);
    }
}
