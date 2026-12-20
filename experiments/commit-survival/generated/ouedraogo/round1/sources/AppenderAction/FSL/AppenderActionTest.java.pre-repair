package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link AppenderAction}
     * visible for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        public boolean invokeValidPreconditions(SaxEventInterpretationContext ic,
                                                String name,
                                                AttributesImpl attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String name,
                                             AttributesImpl attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * of the real class accepts a {@link ch.qos.logback.core.Context} and a
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  For the
     * purpose of these unit tests the two parameters are not used, therefore
     * {@code null} can safely be passed.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenBothAttributesPresent() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Action defines the constant names for the attributes.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);
        assertTrue("Preconditions should be satisfied when both class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only the name attribute is supplied.
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);
        assertFalse("Preconditions should fail when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameAttributeMissing() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only the class attribute is supplied.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);
        assertFalse("Preconditions should fail when the name attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_returnsAppenderModelWithCorrectFields() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "ch.example.MyAppender";
        String expectedName  = "myAppender";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", expectedName);

        Model model = action.invokeBuildCurrentModel(ic, "appender", attrs);

        // The method must return an instance of AppenderModel.
        assertTrue("Returned model should be an AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // Use reflection to read the private fields that store the class name and the component name.
        // The actual field names in the real Logback source are "className" and "name".
        Field classField = AppenderModel.class.getDeclaredField("className");
        classField.setAccessible(true);
        Object classValue = classField.get(appenderModel);
        assertEquals("AppenderModel should contain the class name supplied via the attribute",
                     expectedClass, classValue);

        Field nameField = AppenderModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Object nameValue = nameField.get(appenderModel);
        assertEquals("AppenderModel should contain the name supplied via the attribute",
                     expectedName, nameValue);
    }

    @Test
    public void buildCurrentModel_handlesMissingAttributesGracefully() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes at all.
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.invokeBuildCurrentModel(ic, "appender", attrs);
        assertTrue("Even without attributes we should get an AppenderModel instance", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // When an attribute is missing the corresponding field should stay null.
        Field classField = AppenderModel.class.getDeclaredField("className");
        classField.setAccessible(true);
        assertNull("Class name should be null when the CLASS attribute is absent", classField.get(appenderModel));

        Field nameField = AppenderModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("Name should be null when the NAME attribute is absent", nameField.get(appenderModel));
    }

    @Test
    public void begin_throwsActionExceptionWhenPreconditionsFail() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Attributes without the required CLASS attribute – preconditions must fail.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        try {
            action.begin(ic, "appender", attrs);
            fail("Expected ActionException because preconditions are not satisfied");
        } catch (ActionException e) {
            // Expected path – the exception message should contain the element name.
            assertTrue(e.getMessage().contains("appender"));
        } catch (Exception e) {
            fail("Expected ActionException, but got: " + e);
        }
    }

    @Test
    public void begin_pushesModelOntoInterpretationContextWhenPreconditionsPass() throws ActionException {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Preconditions are satisfied, so begin() should push a model onto the stack.
        action.begin(ic, "appender", attrs);

        // The stack must not be empty and the top model must be the one we built.
        assertFalse("Model stack should contain a model after a successful begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertTrue("Top model on the stack should be an AppenderModel", top instanceof AppenderModel);
    }
}
