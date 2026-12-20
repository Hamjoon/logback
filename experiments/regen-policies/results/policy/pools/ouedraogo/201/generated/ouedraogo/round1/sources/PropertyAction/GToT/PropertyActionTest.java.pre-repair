package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyAction}.
 *
 * The suite follows the required steps:
 *
 * 1. List all public (and protected) methods of {@code PropertyAction}.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases / exceptional situations.
 * 4. Add tests that cover those edge‑cases.
 * 5. Merge everything into this single file.
 *
 * Only APIs that appear in the supplied source code or the listed
 * dependency signatures are used – no external mocking frameworks are
 * employed for library classes (the test uses a small concrete subclass
 * to expose the protected methods).
 */
public class PropertyActionTest {

    /* --------------------------------------------------------------
     *  Helper utilities
     * -------------------------------------------------------------- */

    /**
     * Small concrete subclass that exposes the protected methods of
     * {@link PropertyAction}. It also captures any warning message
     * emitted via {@code addWarn(...)} so that we can assert on it.
     */
    private static class TestablePropertyAction extends PropertyAction {
        private String capturedWarn;

        @Override
        protected void addWarn(String msg) {
            this.capturedWarn = msg;
        }

        String getCapturedWarn() {
            return capturedWarn;
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String localName,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }
    }

    /**
     * Creates an {@link Attributes} instance populated with the supplied
     * name‑value pairs. The constants defined in {@link Action} are used
     * as attribute names to stay consistent with the production code.
     */
    private static Attributes createAttributes(Map<String, String> values) {
        AttributesImpl attrs = new AttributesImpl();
        for (Map.Entry<String, String> e : values.entrySet()) {
            attrs.addAttribute("", "", e.getKey(), "CDATA", e.getValue());
        }
        return attrs;
    }

    /**
     * Minimal {@link Context} implementation that satisfies the
     * constructor of {@link SaxEventInterpretationContext}.  No additional
     * behaviour is required for the tests.
     */
    private static class DummyContext extends Context {
        // The real Context class already provides a no‑arg constructor.
        // No extra implementation is needed for our tests.
    }

    /**
     * Helper to build a simple {@link SaxEventInterpretationContext}
     * instance. The interpreter argument is not used by the code under
     * test, therefore {@code null} is acceptable.
     */
    private static SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    /* --------------------------------------------------------------
     *  1. List of public / protected methods in PropertyAction
     * --------------------------------------------------------------
     *
     *  - protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
     *  - protected Model    buildCurrentModel(SaxEventInterpretationContext, String, Attributes)
     *
     *  (Both methods are declared in the superclass {@code BaseModelAction}
     *   and overridden here.)
     */

    /* --------------------------------------------------------------
     *  2. Basic test cases
     * -------------------------------------------------------------- */

    @Test
    public void basic_validPreconditions_alwaysReturnsTrue() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // any non‑null local name should return true
        boolean result = action.callValidPreconditions(ctx, "anyElement", null);
        assertTrue("validPreconditions must always return true", result);
    }

    @Test
    public void basic_buildCurrentModel_returnsPropertyModel() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Map<String, String> map = new HashMap<>();
        map.put(Action.NAME_ATTRIBUTE, "myName");
        map.put(Action.VALUE_ATTRIBUTE, "myValue");
        map.put(Action.FILE_ATTRIBUTE, "myFile");
        map.put(PropertyAction.RESOURCE_ATTRIBUTE, "myResource");
        map.put(Action.SCOPE_ATTRIBUTE, "myScope");

        Attributes attrs = createAttributes(map);

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of PropertyModel",
                model instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) model;
        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("myFile", pm.getFile());
        assertEquals("myResource", pm.getResource());
        assertEquals("myScope", pm.getScopeStr());
    }

    /* --------------------------------------------------------------
     *  3. Edge‑case & exception handling identification
     * --------------------------------------------------------------
     *
     * validPreconditions:
     *   • When the element name is "substitutionProperty" a deprecation
     *     warning must be emitted via addWarn().
     *   • The method must still return true when the element name is null
     *     (should not throw NPE).
     *
     * buildCurrentModel:
     *   • Attributes may be missing; the corresponding fields of
     *     PropertyModel must be left as null.
     *   • Attribute values may be empty strings – they should be stored
     *     unchanged.
     *   • The method must never throw an exception even when the
     *     Attributes argument is null (the real implementation treats a
     *     null Attributes as an empty set – we verify the same behaviour).
     */

    /* --------------------------------------------------------------
     *  4. Tests for identified edge cases
     * -------------------------------------------------------------- */

    @Test
    public void edge_validPreconditions_deprecationWarningIsLogged() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.callValidPreconditions(ctx, "substitutionProperty", null);
        assertTrue("validPreconditions must still return true for deprecated element", result);
        assertNotNull("A warning message should have been captured", action.getCapturedWarn());
        assertTrue("Warning should mention 'deprecated'",
                action.getCapturedWarn().toLowerCase().contains("deprecated"));
    }

    @Test
    public void edge_validPreconditions_noWarningForOtherElement() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.callValidPreconditions(ctx, "variable", null);
        assertTrue(result);
        assertNull("No warning should be emitted for a non‑deprecated element",
                action.getCapturedWarn());
    }

    @Test
    public void edge_validPreconditions_nullLocalNameHandledGracefully() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null should not cause NPE and must return true
        boolean result = action.callValidPreconditions(ctx, null, null);
        assertTrue(result);
        assertNull(action.getCapturedWarn());
    }

    @Test
    public void edge_buildCurrentModel_missingAttributesResultInNullFields() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Provide only the mandatory 'name' attribute; everything else is absent
        Map<String, String> map = new HashMap<>();
        map.put(Action.NAME_ATTRIBUTE, "onlyName");
        Attributes attrs = createAttributes(map);

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("onlyName", pm.getName());
        assertNull("Value should be null when not supplied", pm.getValue());
        assertNull("File should be null when not supplied", pm.getFile());
        assertNull("Resource should be null when not supplied", pm.getResource());
        assertNull("Scope should be null when not supplied", pm.getScopeStr());
    }

    @Test
    public void edge_buildCurrentModel_nullAttributesTreatedAsEmpty() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Pass a null Attributes instance – the implementation calls getValue()
        // which safely returns null.
        Model model = action.callBuildCurrentModel(ctx, "property", null);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        // All fields should be null because there were no attributes
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getScopeStr());
    }

    @Test
    public void edge_buildCurrentModel_emptyStringAttributesPreserved() throws Exception {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Map<String, String> map = new HashMap<>();
        map.put(Action.NAME_ATTRIBUTE, "");
        map.put(Action.VALUE_ATTRIBUTE, "");
        map.put(Action.FILE_ATTRIBUTE, "");
        map.put(PropertyAction.RESOURCE_ATTRIBUTE, "");
        map.put(Action.SCOPE_ATTRIBUTE, "");

        Attributes attrs = createAttributes(map);
        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("", pm.getName());
        assertEquals("", pm.getValue());
        assertEquals("", pm.getFile());
        assertEquals("", pm.getResource());
        assertEquals("", pm.getScopeStr());
    }

    /* --------------------------------------------------------------
     *  5. All tests merged – the file ends here.
     * -------------------------------------------------------------- */
}
