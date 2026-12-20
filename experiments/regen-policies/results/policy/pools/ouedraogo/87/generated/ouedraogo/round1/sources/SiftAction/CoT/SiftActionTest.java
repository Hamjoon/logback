package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SiftActionTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**
     * -----------------------------------------------------------------
     * Tests for {@link SiftAction#buildCurrentModel(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}
     * -----------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelReturnsSiftModel() throws Exception {
        SiftAction action = new SiftAction();

        // Parameters – they are not used inside the method, so null / dummy values are fine
        SaxEventInterpretationContext ctx = null;
        String localName = "sift";
        AttributesImpl attrs = new AttributesImpl(); // empty attributes

        Object result = invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                localName,
                attrs
        );

        assertNotNull("buildCurrentModel should never return null", result);
        assertTrue("Returned object must be an instance of SiftModel", result instanceof SiftModel);
    }

    /**
     * -----------------------------------------------------------------
     * Tests for {@link SiftAction#validPreconditions(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}
     * -----------------------------------------------------------------
     */

    @Test
    public void testValidPreconditionsWithZeroAttributes() throws Exception {
        SiftAction action = new SiftAction();

        // Use a completely empty AttributesImpl – zero attributes
        AttributesImpl emptyAttrs = new AttributesImpl();

        // The context, element name are irrelevant for the zero‑attribute check
        SaxEventInterpretationContext ctx = null;
        String elementName = "sift";

        Object result = invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                elementName,
                emptyAttrs
        );

        assertTrue("validPreconditions should return true when there are no attributes", (Boolean) result);
    }

    @Test
    public void testValidPreconditionsWithOneAttribute() throws Exception {
        SiftAction action = new SiftAction();

        // AttributesImpl with a single attribute – this should violate the “zero attributes” rule
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "value");

        SaxEventInterpretationContext ctx = null;
        String elementName = "sift";

        Object result = invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                elementName,
                attrs
        );

        assertFalse("validPreconditions should return false when at least one attribute is present", (Boolean) result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributesThrowsNPE() throws Exception {
        SiftAction action = new SiftAction();

        // Passing a null Attributes reference – the implementation (via PreconditionValidator) is expected
        // to dereference it, resulting in a NullPointerException.
        SaxEventInterpretationContext ctx = null;
        String elementName = "sift";

        invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                elementName,
                null   // attributes == null
        );
    }

    /**
     * -----------------------------------------------------------------
     * Edge‑case tests for buildCurrentModel – ensure it never returns null
     * and always creates a new instance.
     * -----------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelAlwaysCreatesNewInstance() throws Exception {
        SiftAction action = new SiftAction();

        AttributesImpl attrs = new AttributesImpl();
        SaxEventInterpretationContext ctx = null;
        String localName = "sift";

        Object first = invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                localName,
                attrs
        );

        Object second = invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ctx,
                localName,
                attrs
        );

        assertNotSame("Each call to buildCurrentModel should return a distinct object", first, second);
    }
}
