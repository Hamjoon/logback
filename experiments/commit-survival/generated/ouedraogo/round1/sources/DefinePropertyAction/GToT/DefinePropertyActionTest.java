package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link DefinePropertyAction}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Extraction of the public (inherited) API – we only need to test the two
 *       protected methods that {@link DefinePropertyAction} overrides:
 *       {@code validPreconditions(...)} and {@code buildCurrentModel(...)}.</li>
 *   <li>Typical (“happy‑path”) usage of both methods.</li>
 *   <li>Edge‑cases such as missing required XML attributes and {@code null}
 *       arguments.</li>
 *   <li>Verification that the created {@link DefineModel} contains the values
 *       supplied via the {@link AttributesImpl} instance.</li>
 * </ul>
 *
 * <p>Because the methods under test are {@code protected}, a small concrete
 * subclass is introduced that simply delegates to the super‑class
 * implementations, making them publicly accessible to the test code.
 */
public class DefinePropertyActionTest {

    /* --------------------------------------------------------------------- *
     * Helper subclass – exposes the protected methods for testing.
     * --------------------------------------------------------------------- */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        public boolean publicValidPreconditions(SaxEventInterpretationContext ic,
                                                String name,
                                                AttributesImpl attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public Model publicBuildCurrentModel(SaxEventInterpretContext ic,
                                              String name,
                                              AttributesImpl attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /* --------------------------------------------------------------------- *
     * Common objects used by many tests.
     * --------------------------------------------------------------------- */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context is a concrete class with a public no‑arg constructor.
        Context ctx = new Context();

        // SaxEventInterpreter is an interface/abstract class – we use a Mockito mock.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /**
     * Utility to build an {@link AttributesImpl} containing the three attributes
     * that {@code DefinePropertyAction} cares about.
     */
    private AttributesImpl buildAttributes(String classAttr,
                                            String nameAttr,
                                            String scopeAttr) {
        AttributesImpl attrs = new AttributesImpl();
        if (classAttr != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", classAttr);
        }
        if (nameAttr != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameAttr);
        }
        if (scopeAttr != null) {
            attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scopeAttr);
        }
        return attrs;
    }

    /* --------------------------------------------------------------------- *
     * 1.  Tests for validPreconditions(...)
     * --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAndNamePresent() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = buildAttributes("some.Class", "myProperty", null);

        assertTrue("Preconditions must be satisfied when both class and name attributes are present",
                action.publicValidPreconditions(ic, "define", attrs));
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassMissing() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = buildAttributes(null, "myProperty", null);

        assertFalse("Preconditions must fail when the class attribute is missing",
                action.publicValidPreconditions(ic, "define", attrs));
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenNameMissing() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = buildAttributes("some.Class", null, null);

        assertFalse("Preconditions must fail when the name attribute is missing",
                action.publicValidPreconditions(ic, "define", attrs));
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenBothClassAndNameMissing() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = buildAttributes(null, null, null);

        assertFalse("Preconditions must fail when both class and name attributes are missing",
                action.publicValidPreconditions(ic, "define", attrs));
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_ShouldThrowNPE_WhenInterpretationContextIsNull() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = buildAttributes("some.Class", "myProperty", null);

        // The implementation does not guard against a null context, so a NPE is expected.
        action.publicValidPreconditions(null, "define", attrs);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_ShouldThrowNPE_WhenAttributesIsNull() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Passing null for the Attributes argument should result in NPE.
        action.publicValidPreconditions(ic, "define", null);
    }

    /* --------------------------------------------------------------------- *
     * 2.  Tests for buildCurrentModel(...)
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_ShouldCreateDefineModel_WithAllAttributesSet() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretContext ic = createInterpretationContext();

        String expectedClass = "com.example.MyClass";
        String expectedName  = "myProp";
        String expectedScope = "local";

        AttributesImpl attrs = buildAttributes(expectedClass, expectedName, expectedScope);

        Model model = action.publicBuildCurrentModel(ic, "define", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // NamedComponentModel (the superclass) defines getName() and getClassName().
        // We use reflection because those getters are not part of the public API supplied
        // in the exercise description.
        try {
            java.lang.reflect.Method getNameMethod = defineModel.getClass().getMethod("getName");
            java.lang.reflect.Method getClassNameMethod = defineModel.getClass().getMethod("getClassName");

            String actualName = (String) getNameMethod.invoke(defineModel);
            String actualClass = (String) getClassNameMethod.invoke(defineModel);

            assertThat(actualName, is(expectedName));
            assertThat(actualClass, is(expectedClass));
        } catch (Exception e) {
            fail("Reflection on DefineModel failed: " + e);
        }

        assertThat(defineModel.getScopeStr(), is(expectedScope));
    }

    @Test
    public void buildCurrentModel_ShouldHandleMissingOptionalScope() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretContext ic = createInterpretationContext();

        String expectedClass = "com.example.MyClass";
        String expectedName  = "myProp";

        // Scope attribute omitted – the method should simply set a null value.
        AttributesImpl attrs = buildAttributes(expectedClass, expectedName, null);

        Model model = action.publicBuildCurrentModel(ic, "define", attrs);
        assertNotNull(model);
        assertTrue(model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope string should be null when the attribute is absent", defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_ShouldSetNullWhenAttributesMissing() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretContext ic = createInterpretationContext();

        // All attributes omitted – the model should still be created with null fields.
        AttributesImpl attrs = buildAttributes(null, null, null);

        Model model = action.publicBuildCurrentModel(ic, "define", attrs);
        assertNotNull(model);
        assertTrue(model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertNull(defineModel.getScopeStr());

        // Verify name and class are also null via reflection.
        try {
            java.lang.reflect.Method getNameMethod = defineModel.getClass().getMethod("getName");
            java.lang.reflect.Method getClassNameMethod = defineModel.getClass().getMethod("getClassName");
            assertNull(getNameMethod.invoke(defineModel));
            assertNull(getClassNameMethod.invoke(defineModel));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenInterpretationContextIsNull() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = buildAttributes("c", "n", "s");

        // The implementation does not check the context argument.
        action.publicBuildCurrentModel(null, "define", attrs);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenAttributesIsNull() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretContext ic = createInterpretationContext();

        // Passing null for Attributes must result in NPE.
        action.publicBuildCurrentModel(ic, "define", null);
    }
}
