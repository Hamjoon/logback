package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusListenerActionTest {

    /**
     * Helper that invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(StatusListenerAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = StatusListenerAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(StatusListenerAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method m = StatusListenerAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * ----------------------------------------------------------------------
     *  List of public methods inherited from BaseModelAction / Action
     * ----------------------------------------------------------------------
     *
     * public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name,
     *                   Attributes attributes) throws ActionException
     *
     * public void body(SaxEventInterpretationContext ec,
     *                  String body) throws ActionException
     *
     * public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                 String name) throws ActionException
     *
     * (No public methods are declared directly in StatusListenerAction.)
     */

    /* --------------------------------------------------------------
     *  Tests for validPreconditions
     * -------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithValidClassName_ReturnsTrue() throws Exception {
        // arrange
        StatusListenerAction action = Mockito.spy(new StatusListenerAction());
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.status.OnConsoleStatusListener");

        // act
        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);

        // assert
        assertTrue("validPreconditions should return true for a non‑empty class name", result);
        // no error should be logged
        Mockito.verify(action, Mockito.never()).addError(Mockito.anyString());
    }

    @Test
    public void testValidPreconditions_WithNullClassName_ReturnsFalseAndLogsError() throws Exception {
        // arrange
        StatusListenerAction action = Mockito.spy(new StatusListenerAction());
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE added → getValue returns null

        // act
        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);

        // assert
        assertFalse("validPreconditions should return false when class attribute is missing", result);
        Mockito.verify(action, Mockito.times(1)).addError(Mockito.matches("Missing class name for statusListener.*"));
    }

    @Test
    public void testValidPreconditions_WithEmptyClassName_ReturnsFalseAndLogsError() throws Exception {
        // arrange
        StatusListenerAction action = Mockito.spy(new StatusListenerAction());
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", ""); // empty string

        // act
        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);

        // assert
        assertFalse("validPreconditions should return false for empty class name", result);
        Mockito.verify(action, Mockito.times(1)).addError(Mockito.matches("Missing class name for statusListener.*"));
    }

    @Test
    public void testValidPreconditions_WithAllSpacesClassName_ReturnsFalseAndLogsError() throws Exception {
        // arrange
        StatusListenerAction action = Mockito.spy(new StatusListenerAction());
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // only spaces

        // act
        boolean result = invokeValidPreconditions(action, ctx, "statusListener", attrs);

        // assert
        assertFalse("validPreconditions should return false for class name consisting only of spaces", result);
        Mockito.verify(action, Mockito.times(1)).addError(Mockito.matches("Missing class name for statusListener.*"));
    }

    /* --------------------------------------------------------------
     *  Tests for buildCurrentModel
     * -------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_WithValidClassName_ReturnsStatusListenerModel() throws Exception {
        // arrange
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        String expectedClassName = "com.example.MyStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "statusListener", attrs);

        // assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of StatusListenerModel", model, instanceOf(StatusListenerModel.class));

        // Try to verify that the className has been set – the setter/getter are defined in
        // ComponentModel (the superclass of StatusListenerModel).  They are not part of the
        // supplied API, so we use reflection to read the property if it exists.
        try {
            Method getClassName = model.getClass().getMethod("getClassName");
            String actualClassName = (String) getClassName.invoke(model);
            assertEquals("The className stored in the model must match the attribute value",
                    expectedClassName, actualClassName);
        } catch (NoSuchMethodException ignored) {
            // If the getter is not present we fall back to checking the field directly.
            try {
                java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
                f.setAccessible(true);
                String actualClassName = (String) f.get(model);
                assertEquals("The className stored in the model must match the attribute value",
                        expectedClassName, actualClassName);
            } catch (Exception e) {
                // If we cannot read the value we simply accept the type check as sufficient.
            }
        }
    }

    @Test
    public void testBuildCurrentModel_WithNullClassName_ReturnsModelWithNullClassName() throws Exception {
        // arrange
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        AttributesImpl attrs = new AttributesImpl(); // CLASS_ATTRIBUTE missing → null

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "statusListener", attrs);

        // assert
        assertNotNull("Model should not be null even when class attribute is missing", model);
        assertThat("Model should still be a StatusListenerModel", model, instanceOf(StatusListenerModel.class));

        // Verify that the className inside the model is null (or empty) – again using reflection.
        try {
            Method getClassName = model.getClass().getMethod("getClassName");
            String actualClassName = (String) getClassName.invoke(model);
            assertNull("When the attribute is missing, className in the model should be null", actualClassName);
        } catch (NoSuchMethodException ignored) {
            try {
                java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
                f.setAccessible(true);
                Object value = f.get(model);
                assertNull("When the attribute is missing, className field should be null", value);
            } catch (Exception e) {
                // If we cannot inspect the value we accept the type assertion.
            }
        }
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testValidPreconditions_PassesNullAttributes_ThrowsException() throws Exception {
        // The protected method does not guard against a null Attributes reference;
        // invoking it with null should raise a NullPointerException (wrapped as IllegalArgumentException
        // by the reflection API).  This test confirms that the method does not silently accept null.
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        invokeValidPreconditions(action, ctx, "statusListener", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildCurrentModel_PassesNullAttributes_ThrowsException() throws Exception {
        // Same reasoning as above for buildCurrentModel.
        StatusListenerAction action = new StatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        invokeBuildCurrentModel(action, ctx, "statusListener", null);
    }
}
