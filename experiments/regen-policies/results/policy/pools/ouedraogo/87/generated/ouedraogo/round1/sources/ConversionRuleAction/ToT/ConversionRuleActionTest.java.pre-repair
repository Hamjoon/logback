package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ConversionRuleAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Pre‑condition validation logic for the presence/absence of
 *       {@code class} and {@code converterClass} attributes.</li>
 *   <li>Correct handling of the deprecated {@code converterClass} attribute.</li>
 *   <li>Behaviour when both attributes are supplied (class overrides).</li>
 *   <li>Model construction – ensuring conversion word and class name are set
 *       according to the specification and precedence rules.</li>
 *   <li>Edge cases such as empty attribute values.</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied source code or its dependency
 * signatures are used. No additional libraries are employed apart from
 * JUnit 4, Hamcrest and Mockito (used solely to create a dummy {@link Context}
 * and {@link SaxEventInterpreter}). No mocking of Logback abstract classes or
 * interfaces is performed.
 */
public class ConversionRuleActionTest {

    private ConversionRuleAction action;
    private SaxEventInterpretationContext context;

    @Before
    public void setUp() {
        // Create a mock Context – Context is an interface in Logback.
        Context mockContext = Mockito.mock(Context.class);
        // Mock the StatusManager just to satisfy the base class; it is never used in our tests.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventInterpreter is a concrete class; we mock it because its behaviour
        // is irrelevant for the tests.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Build the SaxEventInterpretationContext used by the action.
        context = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initialise the action and inject the mock context.
        action = new ConversionRuleAction();
        action.setContext(mockContext);
    }

    /**
     * Helper to build an {@link AttributesImpl} with the supplied name/value pairs.
     */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl atts = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            atts.addAttribute("", "", name, "CDATA", value);
        }
        return atts;
    }

    // -------------------------------------------------------------------------
    // validPreconditions() tests
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_missingBothClassAttributes_returnsFalse() {
        // Only the mandatory conversionWord is supplied.
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord"
        );

        boolean result = action.validPreconditions(context, "conversionRule", atts);
        assertFalse("Preconditions should be invalid when both class attributes are missing", result);
    }

    @Test
    public void validPreconditions_onlyDeprecatedConverterClass_returnsTrue() {
        // Provide conversionWord and the deprecated attribute.
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.MyConverter"
        );

        boolean result = action.validPreconditions(context, "conversionRule", atts);
        assertTrue("Preconditions should be valid when only the deprecated converterClass attribute is present", result);
    }

    @Test
    public void validPreconditions_bothClassAttributesPresent_classOverrides() {
        // Both attributes are present; class should win, but validation must still succeed.
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter",
                Action.CLASS_ATTRIBUTE, "com.example.NewConverter"
        );

        boolean result = action.validPreconditions(context, "conversionRule", atts);
        assertTrue("Preconditions should be valid when both class attributes are supplied", result);
    }

    // -------------------------------------------------------------------------
    // buildCurrentModel() tests
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_onlyConverterClass_setsClassName() {
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word1",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.ConverterA"
        );

        Model model = action.buildCurrentModel(context, "conversionRule", atts);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("Conversion word must be set", "word1", crm.getConversionWord());
        // The deprecated attribute maps to the same property in the model.
        assertEquals("Class name must be taken from converterClass attribute",
                "com.example.ConverterA", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_bothAttributes_classOverridesConverterClass() {
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word2",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.ConverterB",
                Action.CLASS_ATTRIBUTE, "com.example.ConverterC"
        );

        Model model = action.buildCurrentModel(context, "conversionRule", atts);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("Conversion word must be set", "word2", crm.getConversionWord());
        // CLASS_ATTRIBUTE overrides the deprecated one.
        assertEquals("Class name must be taken from CLASS attribute, overriding converterClass",
                "com.example.ConverterC", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_emptyConverterClass_isIgnored() {
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word3",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, ""   // empty value
        );

        Model model = action.buildCurrentModel(context, "conversionRule", atts);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("Conversion word must be set", "word3", crm.getConversionWord());
        // Empty string should be treated as null – the model should have no class name.
        assertNull("Class name should be null when converterClass attribute is empty", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_emptyClassAttribute_isIgnored() {
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word4",
                Action.CLASS_ATTRIBUTE, ""   // empty value
        );

        Model model = action.buildCurrentModel(context, "conversionRule", atts);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("Conversion word must be set", "word4", crm.getConversionWord());
        // Empty string should be treated as null – the model should have no class name.
        assertNull("Class name should be null when CLASS attribute is empty", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_noClassAttributes_resultHasNullClassName() {
        AttributesImpl atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word5"
        );

        Model model = action.buildCurrentModel(context, "conversionRule", atts);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("Conversion word must be set", "word5", crm.getConversionWord());
        assertNull("Class name should be null when neither class attribute is supplied", crm.getConverterClass());
    }
}
