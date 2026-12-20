package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor allows {@code null} for both arguments because the
     * {@code AppenderAction} implementation does not touch the context
     * during the protected methods we are exercising.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /**
     * Invokes a protected method via reflection.
     */
    private Object invokeProtected(Object target, String methodName,
                                   Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent_ReturnsTrue() throws Exception {
        // arrange
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // act
        boolean valid = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic, "appender", attrs);

        // assert
        assertTrue("Preconditions should be valid when both class and name attributes are present", valid);
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute_ReturnsFalse() throws Exception {
        // arrange
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only name attribute supplied
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // act
        boolean valid = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic, "appender", attrs);

        // assert
        assertFalse("Preconditions should be invalid when class attribute is missing", valid);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute_ReturnsFalse() throws Exception {
        // arrange
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only class attribute supplied
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        // act
        boolean valid = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic, "appender", attrs);

        // assert
        assertFalse("Preconditions should be invalid when name attribute is missing", valid);
    }

    @Test
    public void testBuildCurrentModel_CreatesAppenderModel_WithCorrectProperties() throws Exception {
        // arrange
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "ch.example.MyAppender";
        String expectedName = "myAppender";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", expectedName);

        // act
        Model model = (Model) invokeProtected(action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic, "appender", attrs);

        // assert type
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // Use reflection to read the values that were set by the action
        Method getClassName = appenderModel.getClass().getMethod("getClassName");
        Method getName = appenderModel.getClass().getMethod("getName");

        String actualClass = (String) getClassName.invoke(appenderModel);
        String actualName = (String) getName.invoke(appenderModel);

        assertEquals("Class name should be copied from the attribute", expectedClass, actualClass);
        assertEquals("Appender name should be copied from the attribute", expectedName, actualName);
    }

    @Test
    public void testBuildCurrentModel_WithMissingAttributes_ResultsInNullProperties() throws Exception {
        // arrange
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // act
        Model model = (Model) invokeProtected(action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic, "appender", attrs);

        // assert
        assertNotNull("Model should still be created even if attributes are missing", model);
        assertTrue("Model should be an AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // Reflectively obtain getters; they may return null when attribute was absent
        Method getClassName = appenderModel.getClass().getMethod("getClassName");
        Method getName = appenderModel.getClass().getMethod("getName");

        assertNull("Class name should be null when CLASS_ATTRIBUTE is missing", getClassName.invoke(appenderModel));
        assertNull("Appender name should be null when NAME_ATTRIBUTE is missing", getName.invoke(appenderModel));
    }
}
