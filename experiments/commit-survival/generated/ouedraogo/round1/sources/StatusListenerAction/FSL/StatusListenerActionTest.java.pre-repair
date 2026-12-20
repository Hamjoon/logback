package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper to read a private field via reflection.
     */
    private static Object readPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor of the real class
     * requires a {@link ch.qos.logback.core.Context} and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     * For the purpose of these unit tests the two arguments can safely be {@code null} because the
     * {@code validPreconditions} method does not dereference them – it only uses the static
     * {@code getLineNumber} helper, which tolerates a {@code null} argument.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsMissing() {
        // given
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // when
        boolean result = action.validPreconditions(ctx, "statusListener", attrs);

        // then
        assertFalse("validPreconditions must return false when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsEmpty() {
        // given
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", ""); // empty value
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // when
        boolean result = action.validPreconditions(ctx, "statusListener", attrs);

        // then
        assertFalse("validPreconditions must return false when the class attribute is empty", result);
    }

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributeIsPresent() {
        // given
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyStatusListener");
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // when
        boolean result = action.validPreconditions(ctx, "statusListener", attrs);

        // then
        assertTrue("validPreconditions must return true when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void buildCurrentModel_ShouldCreateStatusListenerModel_WithCorrectClassName() throws Exception {
        // given
        StatusListenerAction action = new StatusListenerAction();
        String expectedClassName = "com.example.MyStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // when
        Model model = action.buildCurrentModel(ctx, "statusListener", attrs);

        // then
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        // The concrete {@code StatusListenerModel} stores the class name in a private field
        // named {@code className}.  Because the public API does not expose a getter, we
        // retrieve the value via reflection.
        Object actualClassName = readPrivateField(model, "className");
        assertEquals("The className stored in the model must match the attribute value",
                expectedClassName, actualClassName);
    }

    @Test
    public void buildCurrentModel_ShouldHandleNullClassName() throws Exception {
        // given
        StatusListenerAction action = new StatusListenerAction();
        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE at all
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // when
        Model model = action.buildCurrentModel(ctx, "statusListener", attrs);

        // then
        assertNotNull("Model must not be null even when class attribute is missing", model);
        assertTrue("Model must be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        Object actualClassName = readPrivateField(model, "className");
        assertNull("When the CLASS_ATTRIBUTE is absent the model's className should be null", actualClassName);
    }
}
