package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefinePropertyActionTest {

    /**
     * Helper subclass that exposes the protected methods of {@link DefinePropertyAction}
     * so that they can be exercised directly from the test code.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name,
                                         org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} required for the
     * tests.  Both {@link Context} and {@link SaxEventInterpreter} have public
     * no‑arg constructors in the original library, therefore we can instantiate
     * them directly.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context context = new Context();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        return new SaxEventInterpretationContext(context, interpreter);
    }

    /**
     * Populates an {@link AttributesImpl} instance with the given values.
     *
     * @param className the value for the {@code class} attribute (may be {@code null})
     * @param name      the value for the {@code name} attribute (may be {@code null})
     * @param scope     the value for the {@code scope} attribute (may be {@code null})
     * @return a fully populated {@link AttributesImpl}
     */
    private AttributesImpl buildAttributes(String className, String name, String scope) {
        AttributesImpl attrs = new AttributesImpl();

        if (className != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        }
        if (name != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (scope != null) {
            attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scope);
        }
        return attrs;
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = buildAttributes("com.example.MyClass", "myProp", "local");

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertTrue("Preconditions should be satisfied when class, name and scope are present", result);
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // class attribute omitted
        AttributesImpl attrs = buildAttributes(null, "myProp", "local");

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should fail when the class attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // name attribute omitted
        AttributesImpl attrs = buildAttributes("com.example.MyClass", null, "local");

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should fail when the name attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_PopulatesAllFields() throws Exception {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "com.example.MyClass";
        String expectedName = "myProp";
        String expectedScope = "local";

        AttributesImpl attrs = buildAttributes(expectedClass, expectedName, expectedScope);

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // verify scope (public getter exists)
        assertEquals("Scope string must be set correctly", expectedScope, defineModel.getScopeStr());

        // The class name and component name are defined in the superclass
        // {@code NamedComponentModel}.  They are not part of the public API
        // listed in the task, therefore we obtain them via reflection.
        Field classNameField = defineModel.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        String actualClassName = (String) classNameField.get(defineModel);
        assertEquals("Class name must be set correctly", expectedClass, actualClassName);

        Field nameField = defineModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(defineModel);
        assertEquals("Component name must be set correctly", expectedName, actualName);
    }

    @Test
    public void testBuildCurrentModel_NullOptionalAttributes() throws Exception {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Only mandatory attributes (class and name) are supplied; scope is omitted.
        AttributesImpl attrs = buildAttributes("com.example.MyClass", "myProp", null);

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be a DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // Scope is optional – should be null when not supplied.
        assertNull("Scope string should be null when the attribute is missing", defineModel.getScopeStr());

        // Verify class and name via reflection as before.
        Field classNameField = defineModel.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        assertEquals("com.example.MyClass", (String) classNameField.get(defineModel));

        Field nameField = defineModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myProp", (String) nameField.get(defineModel));
    }
}
