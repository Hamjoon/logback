package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefinePropertyActionTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName,
                                          Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testBuildCurrentModelPopulatesAllFields() throws Exception {
        // arrange
        DefinePropertyAction action = new DefinePropertyAction();

        // create an Attributes instance with name, class and scope
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // act
        Model model = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                null,               // interpretationContext – not used in the method
                "define",           // element name (any string)
                attrs);

        // assert
        assertTrue("Returned model should be an instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        assertEquals("myProperty", defineModel.getName());
        assertEquals("java.lang.String", defineModel.getClassName());
        assertEquals("context", defineModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelHandlesMissingOptionalScope() throws Exception {
        // arrange
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "propWithoutScope");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Integer");
        // note: no SCOPE_ATTRIBUTE

        // act
        Model model = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                null,
                "define",
                attrs);

        // assert
        assertTrue(model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        assertEquals("propWithoutScope", defineModel.getName());
        assertEquals("java.lang.Integer", defineModel.getClassName());
        assertNull("Scope should be null when not supplied", defineModel.getScopeStr());
    }

    @Test
    public void testValidPreconditionsAllAttributesPresentReturnsTrue() throws Exception {
        // arrange
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "validProp");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");

        // act
        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                null,               // SaxEventInterpretationContext – not needed for validator logic
                "define",
                attrs);

        // assert
        assertTrue("Preconditions should be valid when both name and class attributes are present", result);
    }

    @Test
    public void testValidPreconditionsMissingClassAttributeReturnsFalse() throws Exception {
        // arrange
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "noClassProp");
        // CLASS_ATTRIBUTE intentionally omitted

        // act
        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                null,
                "define",
                attrs);

        // assert
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsMissingNameAttributeReturnsFalse() throws Exception {
        // arrange
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Boolean");
        // NAME_ATTRIBUTE intentionally omitted

        // act
        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                null,
                "define",
                attrs);

        // assert
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }
}
