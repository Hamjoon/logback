package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EventEvaluatorActionTest {

    private EventEvaluatorAction action;
    private SaxEventInterpretationContext interpretationContext;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are not needed for the logic we test,
        // therefore we pass nulls (the constructors tolerate null for these arguments).
        interpretationContext = new SaxEventInterpretationContext(null, null);
        action = new EventEvaluatorAction();
    }

    /**
     * Helper to create an AttributesImpl instance with the given name/value pairs.
     */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /**
     * When the required {@code name} attribute is present and non‑empty,
     * {@link EventEvaluatorAction#validPreconditions} should return {@code true}.
     */
    @Test
    public void validPreconditions_WithNameAttribute_ReturnsTrue() {
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "myEvaluator");
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attributes);
        assertTrue("Preconditions should be valid when a non‑empty name attribute is supplied", result);
    }

    /**
     * When the {@code name} attribute is missing, the precondition validator
     * should mark the configuration as invalid, causing {@code false} to be returned.
     */
    @Test
    public void validPreconditions_MissingNameAttribute_ReturnsFalse() {
        AttributesImpl attributes = new AttributesImpl(); // no attributes at all
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attributes);
        assertFalse("Preconditions should be invalid when the name attribute is missing", result);
    }

    /**
     * An empty {@code name} attribute is treated as invalid – the validator
     * expects a non‑empty value.
     */
    @Test
    public void validPreconditions_EmptyNameAttribute_ReturnsFalse() {
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "");
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attributes);
        assertFalse("Preconditions should be invalid when the name attribute is empty", result);
    }

    /**
     * {@link EventEvaluatorAction#buildCurrentModel} must create an
     * {@link EventEvaluatorModel} and correctly copy the {@code class}
     * and {@code name} attributes into the newly created model.
     */
    @Test
    public void buildCurrentModel_SetsClassAndNameAttributes() throws Exception {
        String className = "com.example.MyEvaluator";
        String evaluatorName = "myEvaluator";

        AttributesImpl attributes = attrs(
                Action.CLASS_ATTRIBUTE, className,
                Action.NAME_ATTRIBUTE, evaluatorName
        );

        Model model = action.buildCurrentModel(interpretationContext, "eventEvaluator", attributes);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The returned model must be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        // Use reflection to verify that the private fields have been populated.
        // The concrete fields are defined in the superclass NamedComponentModel,
        // but they are still present on the concrete instance.
        Field classNameField = findFieldRecursively(model.getClass(), "className");
        Field nameField = findFieldRecursively(model.getClass(), "name");

        classNameField.setAccessible(true);
        nameField.setAccessible(true);

        Object actualClassName = classNameField.get(model);
        Object actualName = nameField.get(model);

        assertEquals("The className field should contain the value from the CLASS attribute",
                className, actualClassName);
        assertEquals("The name field should contain the value from the NAME attribute",
                evaluatorName, actualName);
    }

    /**
     * When the optional {@code class} attribute is omitted, the resulting model
     * should have a {@code null} className field while still preserving the name.
     */
    @Test
    public void buildCurrentModel_MissingClassAttribute_NameIsSet_ClassIsNull() throws Exception {
        String evaluatorName = "onlyName";

        AttributesImpl attributes = attrs(
                Action.NAME_ATTRIBUTE, evaluatorName
        );

        Model model = action.buildCurrentModel(interpretationContext, "eventEvaluator", attributes);

        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);

        Field classNameField = findFieldRecursively(model.getClass(), "className");
        Field nameField = findFieldRecursively(model.getClass(), "name");

        classNameField.setAccessible(true);
        nameField.setAccessible(true);

        assertNull("className should be null when CLASS attribute is missing",
                classNameField.get(model));
        assertEquals("Name should be set even when CLASS attribute is missing",
                evaluatorName, nameField.get(model));
    }

    /**
     * Utility method that walks the class hierarchy to locate a declared field.
     * This is required because the fields we need are declared in a superclass
     * (NamedComponentModel) that is not directly visible in the test source.
     */
    private static Field findFieldRecursively(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
