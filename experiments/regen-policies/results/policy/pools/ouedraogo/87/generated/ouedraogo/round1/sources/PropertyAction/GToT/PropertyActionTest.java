package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class PropertyActionTest {

    /** --------------------------------------------------------------------
     *  Helper – a minimal no‑op implementation of SaxEventInterpreter.
     *  The real interface has many methods, but for the purpose of the
     *  tests we only need an instance that can be passed to the
     *  SaxEventInterpretationContext constructor.
     * -------------------------------------------------------------------- */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No behaviour required for the tests.
    }

    /** --------------------------------------------------------------------
     *  Utility to create a PropertyAction with a usable Context.
     * -------------------------------------------------------------------- */
    private PropertyAction createAction() {
        PropertyAction action = new PropertyAction();
        // ContextBase is a concrete implementation of the Context interface.
        ContextBase context = new ContextBase();
        action.setContext(context);
        return action;
    }

    /** --------------------------------------------------------------------
     *  1. Test that validPreconditions returns true for the deprecated element
     *     and that a warning is recorded in the context's StatusManager.
     * -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_DeprecatedElement_EmitsWarning() throws Exception {
        PropertyAction action = createAction();

        // Build a dummy interpretation context – the method does not use it.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        // Invoke the protected method via reflection.
        Method m = PropertyAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(action, ctx, "substitutionProperty", null);

        assertTrue("validPreconditions should return true for any element", result);

        // Verify that a warning status has been added.
        StatusManager sm = ((ContextBase) action.getContext()).getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        boolean found = warnings.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("[substitutionProperty] element has been deprecated"));
        assertTrue("A deprecation warning should have been recorded", found);
    }

    /** --------------------------------------------------------------------
     *  2. Test that validPreconditions returns true and does NOT add a warning
     *     for a normal element name.
     * -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_NormalElement_NoWarning() throws Exception {
        PropertyAction action = createAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        Method m = PropertyAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(action, ctx, "property", null);
        assertTrue(result);

        // No warning should be present.
        StatusManager sm = ((ContextBase) action.getContext()).getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        boolean found = warnings.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN);
        assertFalse("No warning should be recorded for a non‑deprecated element", found);
    }

    /** --------------------------------------------------------------------
     *  3. Test buildCurrentModel when all expected attributes are supplied.
     * -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModel_AllAttributesPresent() throws Exception {
        PropertyAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "myFile.xml");
        attrs.addAttribute("", "", PropertyAction.RESOURCE_ATTRIBUTE, "CDATA", "myResource.txt");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Model model = (Model) m.invoke(action, ctx, "property", attrs);

        assertTrue("Returned model should be a PropertyModel", model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("myFile.xml", pm.getFile());
        assertEquals("myResource.txt", pm.getResource());
        assertEquals("context", pm.getScopeStr());
    }

    /** --------------------------------------------------------------------
     *  4. Test buildCurrentModel when attributes are missing – fields should be null.
     * -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModel_MissingAttributes() throws Exception {
        PropertyAction action = createAction();

        // Empty attribute set – no values supplied.
        AttributesImpl attrs = new AttributesImpl();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Model model = (Model) m.invoke(action, ctx, "property", attrs);

        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        // All getters should return null when the attribute was not present.
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getScopeStr());
    }

    /** --------------------------------------------------------------------
     *  5. Test that passing a null Attributes reference results in a
     *     NullPointerException (the current implementation does not guard
     *     against it). This is an edge‑case test.
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes_NPE() throws Exception {
        PropertyAction action = createAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        // This should throw NPE because the method dereferences attributes.
        m.invoke(action, ctx, "property", null);
    }

    /** --------------------------------------------------------------------
     *  6. Verify that the public API inherited from BaseModelAction works
     *     without throwing exceptions when called with minimal valid data.
     *     The focus is on begin/body/end – they delegate to the protected
     *     methods we already tested, so we only check that they do not crash.
     * -------------------------------------------------------------------- */
    @Test
    public void testInheritedPublicMethods_DoNotThrow() throws Exception {
        PropertyAction action = createAction();

        // Prepare a minimal attribute set (only name is required for the model).
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "test");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(), new DummySaxEventInterpreter());

        // begin
        action.begin(ctx, "property", attrs);
        // body – supply a dummy body text
        action.body(ctx, "some body text");
        // end
        action.end(ctx, "property");

        // If no exception is thrown the test passes.
    }
}
