package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConversionRuleAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual logic of the class:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – we verify the boolean outcome for
 *        the relevant attribute combinations.</li>
 *   <li>{@code buildCurrentModel(...)} – we verify that a {@link ConversionRuleModel}
 *        is correctly populated from the supplied {@link Attributes}.</li>
 * </ul>
 *
 * Because the methods are protected we expose them through a small
 * concrete subclass used only in the test suite.
 */
public class ConversionRuleActionTest {

    /**
     * A thin concrete subclass that simply exposes the protected methods
     * of {@link ConversionRuleAction} so that they can be invoked from the
     * test code.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        Model invokeBuildCurrentModel(Attributes attrs) {
            // The interpretation context is not used in the method under test,
            // therefore we can safely pass {@code null}.
            return super.buildCurrentModel(null, "conversionRule", attrs);
        }

        boolean invokeValidPreconditions(Attributes attrs) {
            // The interpretation context is not used by the current implementation
            // of {@code validPreconditions} other than being passed to the
            // {@code PreconditionValidator}.  The validator tolerates a {@code null}
            // context for the purpose of these unit tests.
            return super.validPreconditions(null, "conversionRule", attrs);
        }
    }

    /**
     * Helper that creates a mocked {@link Attributes} instance returning the
     * supplied values for {@code getValue(String)}.
     */
    private Attributes attributesFor(String... keyValuePairs) {
        Attributes attrs = Mockito.mock(Attributes.class);
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            String key = keyValuePairs[i];
            String value = keyValuePairs[i + 1];
            Mockito.when(attrs.getValue(key)).thenReturn(value);
        }
        // For any key that we did not explicitly stub, return {@code null}
        Mockito.when(attrs.getValue(Mockito.anyString())).thenAnswer(invocation -> null);
        return attrs;
    }

    /**
     * Retrieves the class name stored inside a {@link ConversionRuleModel}.
     * The {@code ComponentModel} base class (not part of the public API
     * supplied in the exercise) defines a {@code getClassName()} method.
     * We access it via reflection to keep the test independent of the exact
     * inheritance hierarchy.
     */
    private String getClassNameFromModel(ConversionRuleModel model) throws Exception {
        Method getter = model.getClass().getMethod("getClassName");
        Object result = getter.invoke(model);
        return (String) result;
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for buildCurrentModel()                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_setsConversionWordOnly_whenNoClassAttributes() throws Exception {
        // given
        Attributes attrs = attributesFor(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord"
                // No CLASS_ATTRIBUTE nor CONVERTER_CLASS_ATTRIBUTE
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        Model model = action.invokeBuildCurrentModel(attrs);

        // then
        assertTrue("Model should be a ConversionRuleModel", model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("myWord", crm.getConversionWord());
        // class name should be null because no class attribute was supplied
        assertNull(getClassNameFromModel(crm));
    }

    @Test
    public void buildCurrentModel_usesDeprecatedConverterClass_whenOnlyConverterClassProvided() throws Exception {
        // given
        Attributes attrs = attributesFor(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.MyConverter"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        Model model = action.invokeBuildCurrentModel(attrs);

        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("word", crm.getConversionWord());
        assertEquals("com.example.MyConverter", getClassNameFromModel(crm));
    }

    @Test
    public void buildCurrentModel_classAttributeOverridesDeprecated_whenBothProvided() throws Exception {
        // given
        Attributes attrs = attributesFor(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter",
                Action.CLASS_ATTRIBUTE, "com.example.NewConverter"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        Model model = action.invokeBuildCurrentModel(attrs);

        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("word", crm.getConversionWord());
        // The newer CLASS_ATTRIBUTE must win over the deprecated one.
        assertEquals("com.example.NewConverter", getClassNameFromModel(crm));
    }

    @Test
    public void buildCurrentModel_handlesMissingConversionWordGracefully() throws Exception {
        // given: only class attribute, no conversionWord
        Attributes attrs = attributesFor(
                Action.CLASS_ATTRIBUTE, "com.example.OnlyClass"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        Model model = action.invokeBuildCurrentModel(attrs);

        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertNull("conversionWord should be null when attribute is missing", crm.getConversionWord());
        assertEquals("com.example.OnlyClass", getClassNameFromModel(crm));
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for validPreconditions()                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrue_whenClassAttributePresent() {
        // given: class attribute present (new attribute) – this satisfies the
        // required pre‑condition.
        Attributes attrs = attributesFor(
                Action.CLASS_ATTRIBUTE, "com.example.SomeClass",
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "cWord"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        boolean result = action.invokeValidPreconditions(attrs);

        // then
        assertTrue("validPreconditions should succeed when CLASS_ATTRIBUTE is supplied", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenDeprecatedConverterClassPresent() {
        // given: only the deprecated attribute is present – the validator
        // treats it as valid (it will emit a warning internally).
        Attributes attrs = attributesFor(
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Deprecated",
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "cWord"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        boolean result = action.invokeValidPreconditions(attrs);

        // then
        assertTrue("validPreconditions should succeed when deprecated CONVERTER_CLASS_ATTRIBUTE is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalse_whenNoClassAttributes() {
        // given: neither CLASS_ATTRIBUTE nor CONVERTER_CLASS_ATTRIBUTE present.
        Attributes attrs = attributesFor(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "cWord"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        boolean result = action.invokeValidPreconditions(attrs);

        // then
        assertFalse("validPreconditions should fail when both class attributes are missing", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenBothClassAttributesPresent() {
        // given: both attributes present – the validator should accept the
        // configuration (it will log a warning that CLASS_ATTRIBUTE wins).
        Attributes attrs = attributesFor(
                Action.CLASS_ATTRIBUTE, "com.example.New",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Old",
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "cWord"
        );
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // when
        boolean result = action.invokeValidPreconditions(attrs);

        // then
        assertTrue("validPreconditions should succeed when both class attributes are supplied", result);
    }
}
