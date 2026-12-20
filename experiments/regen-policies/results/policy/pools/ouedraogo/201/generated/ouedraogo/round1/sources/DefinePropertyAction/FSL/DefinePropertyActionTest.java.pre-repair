package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link DefinePropertyAction}.
 *
 * The tests verify:
 * <ul>
 *   <li>pre‑condition validation logic (presence of required attributes)</li>
 *   <li>correct construction of a {@link DefineModel} with the supplied attribute values</li>
 *   <li>behaviour when optional attributes (e.g. {@code scope}) are omitted</li>
 * </ul>
 *
 * The test class lives in the same package as the class under test, therefore it can
 * invoke the protected {@code validPreconditions} and {@code buildCurrentModel}
 * methods directly.
 */
public class DefinePropertyActionTest {

    /** Helper to create an {@link Attributes} instance with the given values. */
    private Attributes createAttributes(String classValue, String nameValue, String scopeValue) {
        AttributesImpl attrs = new AttributesImpl();
        // Action's static attribute names are inherited; we use them directly.
        if (classValue != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", classValue);
        }
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (scopeValue != null) {
            attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scopeValue);
        }
        return attrs;
    }

    /** Minimal {@link SaxEventInterpretationContext} – the tests do not depend on its internal state. */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments may be null because the current tests never touch the context.
        return new SaxEventInterpretationContext(null, null);
    }

    /** Access a private field via reflection (used for NamedComponentModel's fields). */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // -----------------------------------------------------------------------
    // validPreconditions() tests
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_allRequiredAttributesPresent_returnsTrue() {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.MyClass", "myProperty", null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertTrue("Preconditions should be valid when both class and name attributes are present", result);
    }

    @Test
    public void validPreconditions_missingClassAttribute_returnsFalse() {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes(null, "myProperty", null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_missingNameAttribute_returnsFalse() {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.MyClass", null, null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when the name attribute is missing", result);
    }

    @Test
    public void validPreconditions_missingBothRequiredAttributes_returnsFalse() {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes(null, null, null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when both required attributes are missing", result);
    }

    // -----------------------------------------------------------------------
    // buildCurrentModel() tests
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_allAttributesSet_modelPopulatedCorrectly() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.MyClass", "myProperty", "local");
        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertNotNull("Returned model must not be null", model);
        assertTrue("Returned model must be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // Verify className and name via reflection (they are declared in NamedComponentModel)
        String className = (String) getPrivateField(defineModel, "className");
        String name = (String) getPrivateField(defineModel, "name");

        assertEquals("com.example.MyClass", className);
        assertEquals("myProperty", name);
        assertEquals("local", defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_missingOptionalScope_scopeIsNull() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes("com.example.MyClass", "myProperty", null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertNotNull(model);
        assertTrue(model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope string should be null when the scope attribute is absent",
                defineModel.getScopeStr());

        // Verify name and className still populated
        String className = (String) getPrivateField(defineModel, "className");
        String name = (String) getPrivateField(defineModel, "name");
        assertEquals("com.example.MyClass", className);
        assertEquals("myProperty", name);
    }

    @Test
    public void buildCurrentModel_allAttributesNull_fieldsAreNull() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        Attributes attrs = createAttributes(null, null, null);
        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertNotNull(model);
        assertTrue(model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;

        // All fields should be null
        String className = (String) getPrivateField(defineModel, "className");
        String name = (String) getPrivateField(defineModel, "name");
        assertNull(className);
        assertNull(name);
        assertNull(defineModel.getScopeStr());
    }
}
