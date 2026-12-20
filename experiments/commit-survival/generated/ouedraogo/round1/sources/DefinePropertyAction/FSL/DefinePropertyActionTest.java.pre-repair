package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;

/**
 * Unit tests for {@link DefinePropertyAction}.
 *
 * The tests focus on the two protected methods that {@code DefinePropertyAction}
 * overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the pre‑condition
 *       validator is invoked and that the method returns a boolean value
 *       that reflects the presence/absence of the required attributes.</li>
 *   <li>{@code buildCurrentModel(...)} – checks that a {@link DefineModel}
 *       instance is created and that its {@code className}, {@code name} and
 *       {@code scopeStr} properties are populated from the supplied
 *       {@link Attributes}.</li>
 * </ul>
 *
 * Because the methods are {@code protected}, the test class resides in the
 * same package, allowing direct invocation without reflection.
 *
 * No external mocking frameworks are used – real objects are instantiated
 * using the public constructors that are part of the supplied API.
 */
public class DefinePropertyActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor requires a {@link Context} and a {@link SaxEventInterpreter};
     * both can safely be {@code null} for the purpose of these tests because the
     * action under test does not interact with the context.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Builds an {@link Attributes} instance containing the three attributes
     * used by {@code DefinePropertyAction}.
     */
    private Attributes createAttributes(String className, String name, String scope) {
        AttributesImpl attrs = new AttributesImpl();
        if (className != null) {
            attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", className);
        }
        if (name != null) {
            attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (scope != null) {
            attrs.addAttribute("", Action.SCOPE_ATTRIBUTE, Action.SCOPE_ATTRIBUTE, "CDATA", scope);
        }
        return attrs;
    }

    @Test
    public void testBuildCurrentModelPopulatesAllFields() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.Foo", "myProp", "context");
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ic, "define", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // The DefineModel class exposes getScopeStr(); for className and name we use
        // reflection because the getters are defined in the superclass (NamedComponentModel)
        // which is not part of the provided API fragment.
        assertEquals("Scope should be set from attribute", "context", defineModel.getScopeStr());

        // Use reflection to read the private fields set by the action.
        // This keeps the test independent of the exact accessor names in the
        // superclass.
        java.lang.reflect.Method getNameMethod = null;
        java.lang.reflect.Method getClassNameMethod = null;
        try {
            getNameMethod = defineModel.getClass().getMethod("getName");
            getClassNameMethod = defineModel.getClass().getMethod("getClassName");
        } catch (NoSuchMethodException e) {
            // If the methods are not present we fall back to field access.
        }

        if (getNameMethod != null && getClassNameMethod != null) {
            assertEquals("Name should be set from attribute", "myProp", getNameMethod.invoke(defineModel));
            assertEquals("Class name should be set from attribute", "com.example.Foo",
                    getClassNameMethod.invoke(defineModel));
        } else {
            // Fallback: direct field access (package‑private or protected)
            java.lang.reflect.Field nameField = defineModel.getClass().getSuperclass()
                    .getDeclaredField("name");
            java.lang.reflect.Field classNameField = defineModel.getClass().getSuperclass()
                    .getDeclaredField("className");
            nameField.setAccessible(true);
            classNameField.setAccessible(true);
            assertEquals("Name should be set from attribute", "myProp", nameField.get(defineModel));
            assertEquals("Class name should be set from attribute", "com.example.Foo",
                    classNameField.get(defineModel));
        }
    }

    @Test
    public void testBuildCurrentModelHandlesMissingAttributesGracefully() throws Exception {
        // Arrange – all attributes are omitted (null)
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes(null, null, null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ic, "define", attrs);

        // Assert
        assertNotNull("Model should still be created even if attributes are missing", model);
        assertTrue("Model should be a DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope should be null when attribute is missing", defineModel.getScopeStr());

        // Verify that className and name are also null (using reflection as above)
        java.lang.reflect.Field nameField = defineModel.getClass().getSuperclass()
                .getDeclaredField("name");
        java.lang.reflect.Field classNameField = defineModel.getClass().getSuperclass()
                .getDeclaredField("className");
        nameField.setAccessible(true);
        classNameField.setAccessible(true);
        assertNull("Name should be null when attribute is missing", nameField.get(defineModel));
        assertNull("Class name should be null when attribute is missing", classNameField.get(defineModel));
    }

    @Test
    public void testValidPreconditionsReturnsTrueWhenRequiredAttributesPresent() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.Bar", "someProp", null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        // The PreconditionValidator checks for the presence of CLASS_ATTRIBUTE
        // and NAME_ATTRIBUTE. Both are supplied, therefore we expect true.
        assertTrue("validPreconditions should be true when class and name are present", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenClassAttributeMissing() throws Exception {
        // Arrange – name is present but class is missing
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes(null, "propWithoutClass", null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        // Missing class attribute should make the validator deem the pre‑conditions invalid.
        assertFalse("validPreconditions should be false when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenNameAttributeMissing() throws Exception {
        // Arrange – class is present but name is missing
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.Baz", null, null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        // Missing name attribute should make the validator deem the pre‑conditions invalid.
        assertFalse("validPreconditions should be false when name attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsHandlesNullAttributesSafely() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ic, "define", null);

        // Assert
        // The validator should treat a null attribute set as invalid.
        assertFalse("validPreconditions should be false when attributes are null", result);
    }
}
