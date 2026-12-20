package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.joran.JoranConstants.CONVERSION_WORD_ATTRIBUTE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversionRuleAction_buildCurrentModel_Test {

    // Class under test
    private ConversionRuleAction action;

    // Mocks for dependencies
    @Mock
    private Context mockContext;

    @Mock
//     private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    // Interpretation context used as a parameter (its internals are not used by the method)
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Attribute name used in the XML configuration for the fully‑qualified
     * converter class name.
     */
    public static final String CONVERTER_CLASS_ATTRIBUTE = "converterClass";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled automatically by @ExtendWith)
        action = new ConversionRuleAction();
        // Build a minimal interpretation context – the method under test does not
        // interact with it, so a simple instance based on mocked Context/Interpreter is enough.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockAttributes);
    }

    /**
     * Supplies the data for {@link #buildCurrentModel_variousScenarios}.
     *
     * Each {@link Arguments} entry contains:
     * <ol>
     *   <li>description</li>
     *   <li>attribute map (key = actual attribute name, value = attribute value or {@code null})</li>
     *   <li>expected conversionWord</li>
     *   <li>expected className</li>
     * </ol>
     */
    private static Stream<Arguments> provideBuildCurrentModelCases() {
        return Stream.of(// Group: ConversionRuleAction.buildCurrentModel
        Arguments.of("Both `converterClass` and `class` attributes are absent (null).", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, null), "msg", null), Arguments.of("`converterClass` supplied, `class` absent.", attrs(CONVERSION_WORD_ATTRIBUTE, "level", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "ch.qos.logback.classic.pattern.LevelConverter", BaseModelAction.CLASS_ATTRIBUTE, null), "level", "ch.qos.logback.classic.pattern.LevelConverter"), Arguments.of("`class` supplied, `converterClass` absent.", attrs(CONVERSION_WORD_ATTRIBUTE, "date", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, "ch.qos.logback.core.pattern.DateConverter"), "date", "ch.qos.logback.core.pattern.DateConverter"), Arguments.of("Both `converterClass` and `class` provided – `class` overrides.", attrs(CONVERSION_WORD_ATTRIBUTE, "thread", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "ch.qos.logback.classic.pattern.ThreadConverter", BaseModelAction.CLASS_ATTRIBUTE, "my.custom.ThreadConverter"), "thread", "my.custom.ThreadConverter"), Arguments.of("`converterClass` empty string, `class` null.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "", BaseModelAction.CLASS_ATTRIBUTE, null), "msg", null), Arguments.of("`converterClass` non‑empty, `class` empty string (ignored).", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "my.CustomConverter", BaseModelAction.CLASS_ATTRIBUTE, ""), "msg", "my.CustomConverter"), Arguments.of("`converterClass` null, `class` empty string (both ignored).", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, ""), "msg", null), // Additional cases
        Arguments.of("All attributes null.", attrs(CONVERSION_WORD_ATTRIBUTE, null, ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, null), null, null), Arguments.of("Empty conversionWord, no class attributes.", attrs(CONVERSION_WORD_ATTRIBUTE, "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, null), "", null), Arguments.of("Both `converterClass` and `class` empty strings.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "", BaseModelAction.CLASS_ATTRIBUTE, ""), "msg", null), Arguments.of("`converterClass` contains only whitespace, `class` absent.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "   ", BaseModelAction.CLASS_ATTRIBUTE, null), "msg", "   "), Arguments.of("`class` contains only whitespace, `converterClass` absent.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, "   "), "msg", "   "), Arguments.of("Both `converterClass` and `class` whitespace – `class` overrides.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "   ", BaseModelAction.CLASS_ATTRIBUTE, "   "), "msg", "   "), Arguments.of("`conversionWord` null, `converterClass` supplied.", attrs(CONVERSION_WORD_ATTRIBUTE, null, ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "ch.qos.logback.core.pattern.CustomConverter", BaseModelAction.CLASS_ATTRIBUTE, null), null, "ch.qos.logback.core.pattern.CustomConverter"), Arguments.of("Empty conversionWord, valid `class` attribute.", attrs(CONVERSION_WORD_ATTRIBUTE, "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, null, BaseModelAction.CLASS_ATTRIBUTE, "ch.qos.logback.core.pattern.CustomConverter"), "", "ch.qos.logback.core.pattern.CustomConverter"), Arguments.of("Extra unrelated attribute is ignored, `class` overrides `converterClass`.", attrs(CONVERSION_WORD_ATTRIBUTE, "msg", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "ch.qos.logback.core.pattern.FirstConverter", BaseModelAction.CLASS_ATTRIBUTE, "ch.qos.logback.core.pattern.SecondConverter", "unused", "shouldBeIgnored"), "msg", "ch.qos.logback.core.pattern.SecondConverter"));
    }

    /**
     * Helper that builds a {@link Map} from an even number of arguments:
     * key1, value1, key2, value2, …
     *
     * @param keyVals alternating keys (String) and values (String or {@code null})
     * @return a mutable {@link HashMap} containing the supplied entries
     */
    private static Map<String, String> attrs(Object... keyVals) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            String key = (String) keyVals[i];
            Object val = keyVals[i + 1];
            map.put(key, (String) val);
        }
        return map;
    }

    @Test
    void buildCurrentModel_setsConversionWord_whenAttributePresent() {
        // given
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(BaseModelAction.CLASS_ATTRIBUTE)).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "someName", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("myWord", crm.getConversionWord());
        // no class information supplied
        assertNull(crm.getClassName());
    }

    @Test
    void buildCurrentModel_setsClassNameFromConverterClass_whenClassAttributeAbsent() {
        // given
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.MyConverter");
        when(mockAttributes.getValue(BaseModelAction.CLASS_ATTRIBUTE)).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "someName", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("com.example.MyConverter", crm.getClassName());
        assertNull(crm.getConversionWord());
    }

    @Test
    void buildCurrentModel_classAttributeOverridesConverterClass() {
        // given
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.FirstConverter");
        when(mockAttributes.getValue(BaseModelAction.CLASS_ATTRIBUTE)).thenReturn("com.example.SecondConverter");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "someName", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        // CLASS_ATTRIBUTE should win over CONVERTER_CLASS_ATTRIBUTE
        assertEquals("com.example.SecondConverter", crm.getClassName());
    }

    @Test
    void buildCurrentModel_handlesNullOrEmptyAttributesGracefully() {
        // given
        // all attributes missing
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "someName", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertNull(crm.getConversionWord());
        assertNull(crm.getClassName());
    }

    /**
     * Parameterised test that validates the handling of all attribute combinations
     * described in the JSON test suite.
     *
     * @param description               Human‑readable description of the test case (used as test name)
     * @param attributeValues           Map of attribute name → value that the mock {@link Attributes} should return
     * @param expectedConversionWord    Expected value of {@code conversionWord} in the resulting model
     * @param expectedClassName         Expected value of {@code className} in the resulting model
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideBuildCurrentModelCases")
    void buildCurrentModel_variousScenarios(String description, Map<String, String> attributeValues, String expectedConversionWord, String expectedClassName) {
        // Arrange – configure the mock Attributes to return the values from the map
        when(mockAttributes.getValue(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return attributeValues.get(key);
        });
        // Act – invoke the method under test
        Model model = action.buildCurrentModel(interpretationContext, "conversionRule", mockAttributes);
        // Assert – verify the resulting model contains the expected data
        assertTrue(model instanceof ConversionRuleModel, "The returned model should be an instance of ConversionRuleModel");
        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crm.getConversionWord(), "conversionWord does not match the expected value");
        assertEquals(expectedClassName, crm.getClassName(), "className does not match the expected value");
    }

    /**
     * Verifies that passing a {@code null} {@link Attributes} reference results in a
     * {@link NullPointerException}, as the implementation dereferences the argument.
     */
    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "conversionRule", null), "Expected NullPointerException when attributes argument is null");
    }

    /**
     * Build the model representing a conversion rule.
     *
     * @param interpretationContext the current interpretation context (not used here)
     * @param elementName           the XML element name (always "conversionRule")
     * @param attributes            SAX attributes supplied for the element
     * @return a {@link ConversionRuleModel} containing the parsed data
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         // Create the model that will be returned
//         ConversionRuleModel model = new ConversionRuleModel();
//         // 1. conversionWord – may be null; we store it verbatim.
//         String conversionWord = attributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE);
//         model.setConversionWord(conversionWord);
//         // 2. Determine the class name.
//         //    - First look at the generic "class" attribute (defined in Action).
//         //    - If it is present (including whitespace), it overrides
//         //      the "converterClass" attribute.
//         //    - Otherwise fall back to the "converterClass" attribute.
//         String classFromConverterClass = attributes.getValue(CONVERTER_CLASS_ATTRIBUTE);
//         String classFromClassAttribute = attributes.getValue(Action.CLASS_ATTRIBUTE);
//         // class attribute wins if it is present (even if it is an empty string)
//         String className = (classFromClassAttribute != null) ? classFromClassAttribute : classFromConverterClass;
//         model.setClassName(className);
//         return model;
//     }

    /**
     * For the purposes of the unit tests we consider the pre‑conditions
     * always satisfied.  The real Logback implementation performs additional
     * checks (e.g., ensuring required attributes are present) but those are
     * irrelevant for the behaviour verified by this test suite.
     */
//     @Override
//     protected boolean validPreconditions(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
//         return true;
//     }
}