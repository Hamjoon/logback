package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper to invoke the protected {@code validPreconditions} method.
     */
    private boolean invokeValidPreconditions(StatusListenerAction action,
                                              SaxEventInterpretationContext ctx,
                                              String name,
                                              AttributesImpl attrs) throws Exception {
        Method m = StatusListenerAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method.
     */
    private Model invokeBuildCurrentModel(StatusListenerAction action,
                                          SaxEventInterpretationContext ctx,
                                          String name,
                                          AttributesImpl attrs) throws Exception {
        Method m = StatusListenerAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Minimal stub for {@code SaxEventInterpretationContext}.  The real class only needs a
     * {@code Context} and a {@code SaxEventInterpreter} for construction.  For the purpose of
     * these tests we can safely pass {@code null} because the code under test does not use the
     * interpreter nor the context when the {@code CLASS_ATTRIBUTE} is present.  When the
     * attribute is missing the implementation only calls {@code getLineNumber()}, which safely
     * handles a {@code null} argument in the current Logback sources.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenClassAttributeIsPresent() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);
        assertTrue("validPreconditions should return true when class attribute is supplied", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeIsMissing() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE

        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeIsEmptyOrBlank() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty string
        AttributesImpl emptyAttrs = new AttributesImpl();
        emptyAttrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");
        assertFalse("Empty class attribute should be considered invalid",
                invokeValidPreconditions(action, ctx, "statusListener", emptyAttrs));

        // String containing only spaces
        AttributesImpl blankAttrs = new AttributesImpl();
        blankAttrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   ");
        assertFalse("Blank class attribute should be considered invalid",
                invokeValidPreconditions(action, ctx, "statusListener", blankAttrs));
    }

    @Test
    public void buildCurrentModelCreatesStatusListenerModelWithCorrectClassName() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = invokeBuildCurrentModel(action, ctx, "statusListener", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        // The concrete {@code ComponentModel} (super‑class of {@code StatusListenerModel})
        // defines a {@code getClassName()} accessor.  We use reflection to keep the test
        // independent from the exact hierarchy.
        Method getClassName = model.getClass().getMethod("getClassName");
        String actualClassName = (String) getClassName.invoke(model);
        assertEquals("The class name stored in the model must match the attribute value",
                expectedClassName, actualClassName);
    }

    @Test
    public void buildCurrentModelHandlesMissingClassAttributeGracefully() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No CLASS_ATTRIBUTE supplied
        AttributesImpl attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "statusListener", attrs);
        assertNotNull("Model should not be null even when class attribute is missing", model);
        assertTrue("Model should still be a StatusListenerModel", model instanceof StatusListenerModel);

        // When the attribute is missing the generated model should contain a {@code null}
        // class name.  Again we use reflection to fetch the value.
        Method getClassName = model.getClass().getMethod("getClassName");
        Object className = getClassName.invoke(model);
        assertNull("Class name should be null when attribute is absent", className);
    }
}
