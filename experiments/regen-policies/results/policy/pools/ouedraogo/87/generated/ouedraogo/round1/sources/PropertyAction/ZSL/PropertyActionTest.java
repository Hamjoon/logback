package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PropertyAction}.
 *
 * The tests focus on the two protected methods:
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 *
 * Because the methods are protected they are accessed via reflection.
 * A spy is used to verify that the correct warning is issued when the
 * deprecated element name {@code substitutionProperty} is encountered.
 */
public class PropertyActionTest {

    private PropertyAction actionSpy;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // Create a spy of PropertyAction so we can verify calls to addWarn(...)
        actionSpy = Mockito.spy(new PropertyAction());

        // Mock Context and SaxEventInterpreter – they are not used directly by the
        // methods under test but are required for the constructor of
        // SaxEventInterpretationContext.
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);

        // Initialise the interpretation context.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        interpretationContext.setContext(mockContext);

        // Attach the context to the action (required for addWarn to work).
        actionSpy.setContext(mockContext);
    }

    /**
     * Helper to invoke the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(String localName, Attributes attrs) throws Exception {
        Method m = PropertyAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(actionSpy, interpretationContext, localName, attrs);
    }

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(String elementName, Attributes attrs) throws Exception {
        Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(actionSpy, interpretationContext, elementName, attrs);
    }

    @Test
    public void testValidPreconditionsReturnsTrueForNormalElement() throws Exception {
        Attributes attrs = new AttributesImpl(); // empty attributes are fine
        boolean result = invokeValidPreconditions("property", attrs);
        assertTrue("validPreconditions should always return true", result);

        // No warning should have been emitted for a non‑deprecated element.
        verify(actionSpy, never()).addWarn(anyString());
    }

    @Test
    public void testValidPreconditionsAddsWarningForDeprecatedElement() throws Exception {
        Attributes attrs = new AttributesImpl();
        boolean result = invokeValidPreconditions("substitutionProperty", attrs);
        assertTrue("validPreconditions should return true even for deprecated element", result);

        // Verify that the specific deprecation warning was added.
        verify(actionSpy, times(1)).addWarn(
                "[substitutionProperty] element has been deprecated. Please use the [variable] element instead."
        );
    }

    @Test
    public void testBuildCurrentModelPopulatesAllAttributes() throws Exception {
        // Prepare an Attributes instance containing all supported attributes.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "/tmp/config.properties");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "classpath:/myresource.properties");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        Model model = invokeBuildCurrentModel("property", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("/tmp/config.properties", propModel.getFile());
        assertEquals("classpath:/myresource.properties", propModel.getResource());
        assertEquals("context", propModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelHandlesMissingAttributesGracefully() throws Exception {
        // No attributes are supplied – all getters should return null.
        Attributes emptyAttrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel("property", emptyAttrs);
        assertNotNull("Model should not be null even when no attributes are present", model);
        assertTrue("Model should be a PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        assertNull("Name should be null when not provided", propModel.getName());
        assertNull("Value should be null when not provided", propModel.getValue());
        assertNull("File should be null when not provided", propModel.getFile());
        assertNull("Resource should be null when not provided", propModel.getResource());
        assertNull("Scope should be null when not provided", propModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelIgnoresIrrelevantAttributes() throws Exception {
        // Include an attribute that is not recognised by PropertyAction.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "unrelated", "CDATA", "something");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        Model model = invokeBuildCurrentModel("property", attrs);
        assertTrue(model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        // The recognized attribute should be set; the unknown one is ignored.
        assertEquals("onlyName", propModel.getName());
        assertNull(propModel.getValue());
        assertNull(propModel.getFile());
        assertNull(propModel.getResource());
        assertNull(propModel.getScopeStr());
    }

    @Test
    public void testValidPreconditionsAlwaysReturnsTrueEvenWithNullAttributes() throws Exception {
        // Pass a null Attributes reference – the method should still return true
        // and not throw a NullPointerException.
        boolean result = invokeValidPreconditions("anyElement", null);
        assertTrue("validPreconditions should return true even when attributes are null", result);
        verify(actionSpy, never()).addWarn(anyString());
    }

    @Test
    public void testBuildCurrentModelWithEmptyStringAttributes() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");

        Model model = invokeBuildCurrentModel("property", attrs);
        assertTrue(model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        // Empty strings should be preserved as empty strings (not converted to null).
        assertEquals("", propModel.getName());
        assertEquals("", propModel.getValue());
        assertEquals("", propModel.getFile());
        assertEquals("", propModel.getResource());
        assertEquals("", propModel.getScopeStr());
    }
}
