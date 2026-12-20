package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of the public API (inherited from {@link BaseModelAction} and {@link Action}).</li>
 *   <li>Normal behaviour of the protected {@code buildCurrentModel} method.</li>
 *   <li>Behaviour of the protected {@code validPreconditions} method, including the
 *       deprecation warning for the {@code substitutionProperty} element.</li>
 *   <li>Edge‑case handling when attributes are missing or empty.</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a small concrete subclass
 * {@link TestablePropertyAction} is used to expose them for the tests.
 */
public class PropertyActionTest {

    /**
     * Helper subclass that records any warning messages emitted via {@code addWarn}.
     */
    private static class TestablePropertyAction extends PropertyAction {
        private String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            // Capture the warning instead of delegating to the real Context
            this.lastWarnMessage = msg;
        }

        public String getLastWarnMessage() {
            return lastWarnMessage;
        }
    }

    /**
     * Utility to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName,
                                           Class<?>[] paramTypes, Object[] args) throws Exception {
        Method m = target.getClass().getSuperclass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    // -------------------------------------------------------------------------
    // 1.  Public API extraction (inherited)
    // -------------------------------------------------------------------------
    // The public methods that can be called on a PropertyAction instance are:
    //   - void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   - void body(SaxEventInterpretationContext, String) throws ActionException
    //   - void end(SaxEventInterpretationContext, String) throws ActionException
    //   - String toString()
    // (All other methods are protected or inherited from Object.)

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testBuildCurrentModel_AllAttributesSet() throws Exception {
        // Prepare attributes with all expected keys
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myVal");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "myFile.xml");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "myRes.properties");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // Minimal context – the actual context is not used inside buildCurrentModel
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        TestablePropertyAction action = new TestablePropertyAction();

        PropertyModel model = (PropertyModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                new Object[]{ctx, "property", attrs}
        );

        assertNotNull("Model must not be null", model);
        assertEquals("myProp", model.getName());
        assertEquals("myVal", model.getValue());
        assertEquals("myFile.xml", model.getFile());
        assertEquals("myRes.properties", model.getResource());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void testBuildCurrentModel_MissingAttributes() throws Exception {
        // No attributes are added – all values should be null in the model
        AttributesImpl attrs = new AttributesImpl();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestablePropertyAction action = new TestablePropertyAction();

        PropertyModel model = (PropertyModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                new Object[]{ctx, "property", attrs}
        );

        assertNotNull("Model must not be null", model);
        assertNull("Name should be null when attribute missing", model.getName());
        assertNull("Value should be null when attribute missing", model.getValue());
        assertNull("File should be null when attribute missing", model.getFile());
        assertNull("Resource should be null when attribute missing", model.getResource());
        assertNull("Scope should be null when attribute missing", model.getScopeStr());
    }

    @Test
    public void testBuildCurrentModel_EmptyAttributeValues() throws Exception {
        // Attributes are present but contain empty strings
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestablePropertyAction action = new TestablePropertyAction();

        PropertyModel model = (PropertyModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                new Object[]{ctx, "property", attrs}
        );

        assertNotNull(model);
        assertEquals("", model.getName());
        assertEquals("", model.getValue());
        assertEquals("", model.getFile());
        assertEquals("", model.getResource());
        assertEquals("", model.getScopeStr());
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests for validPreconditions
    // -------------------------------------------------------------------------

    @Test
    public void testValidPreconditions_ReturnsTrueAndAddsWarningForDeprecatedElement() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                new Object[]{ctx, "substitutionProperty", null}
        );

        assertTrue("validPreconditions must always return true", result);
        assertNotNull("A warning should have been recorded for deprecated element", action.getLastWarnMessage());
        assertTrue("Warning must mention 'substitutionProperty'",
                action.getLastWarnMessage().contains("[substitutionProperty]"));
    }

    @Test
    public void testValidPreconditions_NoWarningForNormalElement() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                new Object[]{ctx, "property", null}
        );

        assertTrue("validPreconditions must always return true", result);
        assertNull("No warning should be emitted for non‑deprecated elements", action.getLastWarnMessage());
    }

    // -------------------------------------------------------------------------
    // 4.  Integration test of the public begin/end workflow (smoke test)
    // -------------------------------------------------------------------------

    @Test
    public void testBeginPushesModelOntoContextStack() throws Exception {
        // Build attributes for a simple property
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "testKey");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "testValue");

        // Use a real context (null is acceptable for this limited test)
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        PropertyAction action = new PropertyAction();
        // The begin method will internally call buildCurrentModel and push it onto the context stack
        action.begin(ctx, "property", attrs);

        // After begin, the model stack must contain a PropertyModel with the supplied data
        assertFalse("Model stack should not be empty after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top model should be a PropertyModel", top instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) top;
        assertEquals("testKey", pm.getName());
        assertEquals("testValue", pm.getValue());

        // Cleanup – end should pop the model (no exception expected)
        action.end(ctx, "property");
        assertTrue("Model stack should be empty after end()", ctx.isModelStackEmpty());
    }
}
