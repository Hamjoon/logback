package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ShutdownHookAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of all public methods (inherited from {@link BaseModelAction})</li>
 *   <li>Basic behaviour of the overridden protected methods {@code validPreconditions}
 *       and {@code buildCurrentModel}</li>
 *   <li>Edge‑case handling (null arguments, missing attributes, etc.)</li>
 *   <li>Exception propagation for the public API methods {@code begin},
 *       {@code body} and {@code end} when required arguments are {@code null}</li>
 * </ul>
 */
public class ShutdownHookActionTest {

    /* --------------------------------------------------------------------- */
    /* 1.  Public methods of ShutdownHookAction (inherited from BaseModelAction) */
    /* --------------------------------------------------------------------- */
    // public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    // public void body(SaxEventInterpretationContext, String) throws ActionException
    // public void end(SaxEventInterpretationContext, String) throws ActionException
    // public String toString()

    /* --------------------------------------------------------------------- */
    /* 2.  Tests for protected method: validPreconditions */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_ShouldAlwaysReturnTrue_EvenWithNulls()
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        ShutdownHookAction action = new ShutdownHookAction();

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        // all parameters null → still true
        Boolean result = (Boolean) m.invoke(action, null, null, null);
        assertTrue("validPreconditions must return true even when arguments are null", result);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Tests for protected method: buildCurrentModel */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_ShouldCreateShutdownHookModel_WithClassName()
            throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Prepare attributes with CLASS_ATTRIBUTE set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        Model model = (Model) m.invoke(action, null, "shutdownHook", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Verify that the class name was stored (reflection on the field defined in ComponentModel)
        // ComponentModel defines a field named "className". We access it reflectively.
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertEquals("com.example.MyHook", classNameValue);
    }

    @Test
    public void buildCurrentModel_ShouldCreateShutdownHookModel_WithNullClassName()
            throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Attributes without CLASS_ATTRIBUTE (value will be null)
        AttributesImpl attrs = new AttributesImpl(); // empty

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        Model model = (Model) m.invoke(action, null, "shutdownHook", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // className field should be null
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertNull("Class name should be null when attribute is missing", classNameValue);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenAttributesIsNull()
            throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        // Pass null for the Attributes argument – the implementation calls attributes.getValue(...)
        // which will raise NPE.
        m.invoke(action, null, "shutdownHook", null);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Tests for public API methods (begin, body, end) */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void begin_ShouldThrowNPE_WhenInterpretationContextIsNull()
            throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        // All arguments null → we expect a NPE because the BaseModelAction implementation
        // dereferences the context (e.g., to push a model onto its stack).
        action.begin(null, null, null);
    }

    @Test(expected = NullPointerException.class)
    public void body_ShouldThrowNPE_WhenInterpretationContextIsNull()
            throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        // body is allowed to receive a non‑null string, but the context is mandatory.
        action.body(null, "some body text");
    }

    @Test(expected = NullPointerException.class)
    public void end_ShouldThrowNPE_WhenInterpretationContextIsNull()
            throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        // end with null context should result in NPE.
        action.end(null, null);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  toString – inherited from Action – basic sanity check */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_ShouldReturnNonNullString() {
        ShutdownHookAction action = new ShutdownHookAction();
        String s = action.toString();
        assertNotNull("toString must never return null", s);
        // The default implementation includes the class name; we assert that.
        assertTrue("toString should contain the class name",
                s.contains(ShutdownHookAction.class.getSimpleName()));
    }
}
