package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyAction}.
 *
 * The test suite covers the two protected methods that contain the
 * implementation logic of this class:
 *
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 *
 * Because those methods are protected we expose them through a small
 * concrete subclass that makes them public.  The tests avoid any
 * mocking; real objects are created using the public constructors that
 * are part of the supplied API.  A {@code null} {@link Context} and
 * {@link SaxEventInterpreter} are sufficient for the current tests
 * because the methods under test do not interact with the interpreter
 * or the context.
 */
public class PropertyActionTest {

    /**
     * A thin concrete subclass that simply exposes the protected methods
     * of {@link PropertyAction} as public methods so that they can be
     * exercised directly from the test code.
     */
    private static class TestablePropertyAction extends PropertyAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String localName,
                                               AttributesImpl attrs) {
            // The original method expects the generic {@link org.xml.sax.Attributes},
            // but {@link AttributesImpl} implements that interface, so we can pass it directly.
            return super.validPreconditions(ctx, localName, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * instance.  The constructor requires a {@link Context} and a
     * {@link SaxEventInterpreter}; for the purpose of these tests neither
     * is used, therefore {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Test that {@code validPreconditions} always returns {@code true}
     * regardless of the element name.  The method also emits a warning
     * when the element name is {@code substitutionProperty}; however,
     * the warning is recorded via {@link ContextAwareBase#addWarn(String)}
     * which ultimately stores a {@link ch.qos.logback.core.status.Status}
     * in the {@link StatusManager}.  Because we do not provide a real
     * {@link Context}, the status manager is {@code null} and we simply
     * verify the return value.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // Normal element name – should return true.
        assertTrue("validPreconditions must return true for ordinary element names",
                action.callValidPreconditions(ctx, "property", attrs));

        // Deprecated element name – should still return true.
        assertTrue("validPreconditions must return true for deprecated element names",
                action.callValidPreconditions(ctx, "substitutionProperty", attrs));
    }

    /**
     * Test that {@code buildCurrentModel} creates a {@link PropertyModel}
     * and correctly copies all supported attributes (name, value, file,
     * resource, and scope).  Each attribute is set to a distinct value so
     * that we can assert a one‑to‑one mapping.
     */
    @Test
    public void testBuildCurrentModelPopulatesAllAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Build an attribute list containing every attribute that PropertyAction
        // cares about.  The attribute names are defined as public constants in
        // the superclass {@link Action}.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "/tmp/myFile.properties");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "myResource.xml");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull("buildCurrentModel must never return null", model);
        assertTrue("Returned model must be an instance of PropertyModel",
                model instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) model;

        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("/tmp/myFile.properties", pm.getFile());
        assertEquals("myResource.xml", pm.getResource());
        assertEquals("context", pm.getScopeStr());
    }

    /**
     * Edge‑case test: when an attribute is missing the corresponding
     * setter should receive {@code null}.  The {@link PropertyModel}
     * getters are expected to return {@code null} for those fields.
     */
    @Test
    public void testBuildCurrentModelWithMissingAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Only provide the mandatory "name" attribute; omit all others.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull(model);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("onlyName", pm.getName());
        assertNull("Value attribute missing -> getter should return null", pm.getValue());
        assertNull("File attribute missing -> getter should return null", pm.getFile());
        assertNull("Resource attribute missing -> getter should return null", pm.getResource());
        assertNull("Scope attribute missing -> getter should return null", pm.getScopeStr());
    }

    /**
     * Defensive test: passing a {@code null} {@link SaxEventInterpretationContext}
     * must not cause a {@link NullPointerException}.  The method does not use
     * the context, so it should behave exactly as when a non‑null context is
     * supplied.
     */
    @Test
    public void testBuildCurrentModelAcceptsNullContext() {
        TestablePropertyAction action = new TestablePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "nullCtxTest");

        Model model = action.callBuildCurrentModel(null, "property", attrs);
        assertNotNull("Model should be created even when context is null", model);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        assertEquals("nullCtxTest", pm.getName());
    }
}
