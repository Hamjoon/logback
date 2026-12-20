package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class IfActionTest {

    private static final String CONDITION_ATTR = IfAction.CONDITION_ATTRIBUTE;

    /**
     * Helper to create an {@link Attributes} instance with a single attribute.
     */
    private Attributes createAttributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        if (name != null) {
            attrs.addAttribute("", name, name, "CDATA", value);
        }
        return attrs;
    }

    /**
     * The {@code validPreconditions} method should return {@code true}
     * when the required {@code condition} attribute is present, regardless
     * of its value (including empty string).
     */
    @Test
    public void validPreconditions_withConditionAttribute_returnsTrue() {
        IfAction action = new IfAction();
        Attributes attrs = createAttributes(CONDITION_ATTR, "true");

        // The method does not use the interpretation context for validation,
        // so we can safely pass {@code null}.
        boolean result = action.validPreconditions(null, "if", attrs);

        assertTrue("validPreconditions should be true when condition attribute is present", result);
    }

    /**
     * The {@code validPreconditions} method should return {@code false}
     * when the required {@code condition} attribute is missing.
     */
    @Test
    public void validPreconditions_missingConditionAttribute_returnsFalse() {
        IfAction action = new IfAction();
        Attributes attrs = createAttributes(null, null); // no attributes

        boolean result = action.validPreconditions(null, "if", attrs);

        assertFalse("validPreconditions should be false when condition attribute is missing", result);
    }

    /**
     * The {@code validPreconditions} method should also succeed when the
     * {@code condition} attribute is present but its value is an empty string.
     */
    @Test
    public void validPreconditions_emptyConditionValue_returnsTrue() {
        IfAction action = new IfAction();
        Attributes attrs = createAttributes(CONDITION_ATTR, "");

        boolean result = action.validPreconditions(null, "if", attrs);

        assertTrue("validPreconditions should be true when condition attribute is present even if empty", result);
    }

    /**
     * {@code buildCurrentModel} must create an {@link IfModel},
     * store the supplied condition string and return it as a {@link Model}.
     */
    @Test
    public void buildCurrentModel_withConditionAttribute_setsCondition() {
        IfAction action = new IfAction();
        String expectedCondition = "someCondition";
        Attributes attrs = createAttributes(CONDITION_ATTR, expectedCondition);

        Model model = action.buildCurrentModel(null, "if", attrs);

        assertNotNull("Model returned should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be stored correctly in IfModel", expectedCondition, ifModel.getCondition());
    }

    /**
     * When the {@code condition} attribute is missing, the resulting {@link IfModel}
     * should have a {@code null} condition.
     */
    @Test
    public void buildCurrentModel_missingConditionAttribute_conditionIsNull() {
        IfAction action = new IfAction();
        Attributes attrs = createAttributes(null, null); // no attributes

        Model model = action.buildCurrentModel(null, "if", attrs);

        assertNotNull("Model returned should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    /**
     * When the {@code condition} attribute is present with an empty value,
     * the {@link IfModel} should contain an empty string (not {@code null}).
     */
    @Test
    public void buildCurrentModel_emptyConditionValue_conditionIsEmptyString() {
        IfAction action = new IfAction();
        Attributes attrs = createAttributes(CONDITION_ATTR, "");

        Model model = action.buildCurrentModel(null, "if", attrs);
        assertTrue(model instanceof IfModel);
        IfModel ifModel = (IfModel) model;

        assertEquals("Condition should be an empty string when attribute value is empty",
                "", ifModel.getCondition());
    }

    /**
     * Each call to {@code buildCurrentModel} must return a fresh instance.
     */
    @Test
    public void buildCurrentModel_multipleCalls_returnDistinctInstances() {
        IfAction action = new IfAction();
        Attributes attrs1 = createAttributes(CONDITION_ATTR, "cond1");
        Attributes attrs2 = createAttributes(CONDITION_ATTR, "cond2");

        Model model1 = action.buildCurrentModel(null, "if", attrs1);
        Model model2 = action.buildCurrentModel(null, "if", attrs2);

        assertNotSame("Each call should return a new Model instance", model1, model2);
        assertEquals("First model should keep its own condition", "cond1", ((IfModel) model1).getCondition());
        assertEquals("Second model should keep its own condition", "cond2", ((IfModel) model2).getCondition());
    }
}
