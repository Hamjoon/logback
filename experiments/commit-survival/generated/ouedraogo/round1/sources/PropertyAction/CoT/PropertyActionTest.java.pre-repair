package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (exposed) methods of {@code PropertyAction}</li>
 *   <li>Behaviour of {@code validPreconditions}</li>
 *   <li>Behaviour of {@code buildCurrentModel} with normal, missing and empty attribute values</li>
 *   <li>Edge‑case handling such as {@code null} attribute values</li>
 * </ul>
 *
 * A small test‑helper subclass is used to expose the protected methods of
 * {@link PropertyAction} without altering the production code.
 */
public class PropertyActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link PropertyAction}
     * visible for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                         String name,
                                         Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Utility method to create a {@link SaxEventInterpretationContext}.
     * The constructor only stores the supplied {@code Context} and {@code SaxEventInterpreter};
     * they are not used by the methods under test, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    // -------------------------------------------------------------------------
    //  List of public (exposed) methods of PropertyAction
    // -------------------------------------------------------------------------
    // 1. boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
    // 2. Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testValidPreconditionsReturnsTrueForNormalElement() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty – values are irrelevant for this method
        boolean result = action.exposeValidPreconditions(ctx, "property", attrs);

        assertTrue("validPreconditions should always return true", result);
    }

    @Test
    public void testValidPreconditionsLogsWarningForDeprecatedElement() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();

        // The method should still return true even for the deprecated element name.
        boolean result = action.exposeValidPreconditions(ctx, "substitutionProperty", attrs);
        assertTrue("validPreconditions must return true even for deprecated element", result);

        // The warning is added via ContextAwareBase.addWarn().  Since we are not
        // using a real Context/StatusManager we cannot inspect the warning directly.
        // The purpose of this test is to ensure the method does not throw and returns true.
    }

    @Test
    public void testBuildCurrentModel_AllAttributesPresent() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Populate the attribute list using the constants defined in Action.
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "/tmp/config.properties");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "classpath:myResource.xml");

        Model model = action.exposeBuildCurrentModel(ctx, "property", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("context", propModel.getScopeStr());
        assertEquals("/tmp/config.properties", propModel.getFile());
        assertEquals("classpath:myResource.xml", propModel.getResource());
    }

    @Test
    public void testBuildCurrentModel_MissingOptionalAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only the mandatory 'name' attribute is supplied.
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        Model model = action.exposeBuildCurrentModel(ctx, "property", attrs);
        assertNotNull(model);
        assertTrue(model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        assertEquals("onlyName", propModel.getName());
        // The rest should be null because the attribute was not present.
        assertNull(propModel.getValue());
        assertNull(propModel.getScopeStr());
        assertNull(propModel.getFile());
        assertNull(propModel.getResource());
    }

    @Test
    public void testBuildCurrentModel_EmptyAttributeValues() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "");

        Model model = action.exposeBuildCurrentModel(ctx, "property", attrs);
        assertNotNull(model);
        assertTrue(model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        // Empty strings are retained as empty strings (not converted to null)
        assertEquals("", propModel.getName());
        assertEquals("", propModel.getValue());
        assertEquals("", propModel.getScopeStr());
        assertEquals("", propModel.getFile());
        assertEquals("", propModel.getResource());
    }

    @Test
    public void testBuildCurrentModel_NullAttributesReference() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Pass a null Attributes reference – the method should handle it gracefully
        // because the implementation only calls getValue on the reference.
        // In a real scenario the framework never passes null, but we test robustness.
        try {
            Model model = action.exposeBuildCurrentModel(ctx, "property", null);
            // If no exception is thrown, the method must have returned a model with all fields null.
            assertNotNull("Model should be created even when attributes are null", model);
            assertTrue(model instanceof PropertyModel);
            PropertyModel propModel = (PropertyModel) model;
            assertNull(propModel.getName());
            assertNull(propModel.getValue());
            assertNull(propModel.getScopeStr());
            assertNull(propModel.getFile());
            assertNull(propModel.getResource());
        } catch (NullPointerException npe) {
            // The current implementation does not guard against null; this test documents the
            // expected behaviour (i.e., it should NOT throw). If a NPE occurs, the test will fail.
            fail("buildCurrentModel should not throw NullPointerException when Attributes is null");
        }
    }
}
