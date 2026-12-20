package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import org.junit.Test;

import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.AppenderRefModel;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual logic of the action:
 *
 * <ul>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link AppenderRefModel}
 *       and copies the value of the {@code ref} attribute.</li>
 *   <li>{@code validPreconditions(...)} – validates the presence of the
 *       required {@code ref} attribute.  Because the concrete validator
 *       class is not part of the public API, the test accesses the method
 *       via reflection and supplies minimal arguments.</li>
 * </ul>
 *
 * The tests avoid any external dependencies: they use only the public
 * constructors and methods that are visible in the supplied source code.
 * No mocking of library interfaces is performed.
 */
public class AppenderRefActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * instance.  The constructor accepts a {@code Context} and a
     * {@code SaxEventInterpreter}; both may be {@code null} for the
     * purpose of these tests because the methods under test never touch
     * the context.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be null – the action does not use them.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(AppenderRefAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method method = AppenderRefAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        method.setAccessible(true);
        return (Model) method.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(AppenderRefAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method method = AppenderRefAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        method.setAccessible(true);
        return (Boolean) method.invoke(action, ctx, elementName, attrs);
    }

    @Test
    public void testBuildCurrentModel_WithRefAttribute() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        Model model = invokeBuildCurrentModel(action, ctx, "appender-ref", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("The ref attribute must be copied to the model",
                "myAppender", arm.getRef());
    }

    @Test
    public void testBuildCurrentModel_WithoutRefAttribute() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        Model model = invokeBuildCurrentModel(action, ctx, "appender-ref", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("When the ref attribute is missing, getRef() should return null",
                arm.getRef());
    }

    @Test
    public void testValidPreconditions_WithRefAttribute() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "validRef");

        // Act
        boolean result = invokeValidPreconditions(action, ctx, "appender-ref", attrs);

        // Assert
        // The concrete validator checks that the ref attribute is present.
        // Therefore the precondition should be satisfied.
        assertTrue("Preconditions should be valid when ref attribute is present", result);
    }

    @Test
    public void testValidPreconditions_WithoutRefAttribute() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        // Act
        boolean result = invokeValidPreconditions(action, ctx, "appender-ref", attrs);

        // Assert
        // Without the required ref attribute the validator marks the precondition as invalid.
        assertFalse("Preconditions should be invalid when ref attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_NullAttributes() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        boolean result = invokeValidPreconditions(action, ctx, "appender-ref", null);

        // Assert
        // The validator should treat a null attribute set as invalid.
        assertFalse("Preconditions should be invalid when attributes are null", result);
    }
}
