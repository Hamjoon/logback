package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.JoranConstants;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// suppress UnnecessaryStubbingException
@MockitoSettings(strictness = Strictness.LENIENT)
class ConversionRuleAction_validPreconditions_Test {

    private static TestableConversionRuleAction action;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Thin subclass that exposes the protected {@code validPreconditions}
     * method for testing.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {

        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Minimal concrete subclass of {@link SaxEventInterpretationContext}
     * used only for test instantiation. The original class has a protected
     * constructor, so we subclass it to be able to instantiate it from the
     * test code.
     */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {

        SaxEventInterpretContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestableConversionRuleAction();
    }

    /**
     * -----------------------------------------------------------------
     *  Helper that builds a minimal {@link Attributes} mock from a map of
     *  attribute name → value.  The mock implements the three methods used
     *  by {@code PreconditionValidator}: {@code getLength()},
     *  {@code getQName(int)} and {@code getValue(String)}.
     *  -----------------------------------------------------------------
     */
    private Attributes attributesFromMap(Map<String, String> map) {
        Attributes attrs = org.mockito.Mockito.mock(Attributes.class);
        org.mockito.Mockito.when(attrs.getLength()).thenReturn(map.size());
        // getValue(String) is the only method consulted by the validator.
        org.mockito.Mockito.when(attrs.getValue(org.mockito.ArgumentMatchers.anyString())).thenAnswer(invocation -> map.get(invocation.getArgument(0)));
        return attrs;
    }

    /**
     * -----------------------------------------------------------------
     *  Supplies the argument stream for {@link #testValidPreconditions}.
     *  The data mirrors the JSON test‑case specification.
     *  -----------------------------------------------------------------
     */
    private static Stream<Arguments> preconditionArguments() {
        return Stream.of(// Both attributes present (valid)
        Arguments.of(Map.of(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Conv", BaseModelAction.CLASS_ATTRIBUTE, "com.example.Class", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), true, "Both attributes present – should be valid"), // Missing both class attributes (invalid)
        Arguments.of(Map.of(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), false, "Missing both class attributes – should be invalid"), // Only deprecated converterClass attribute (valid)
        Arguments.of(Map.of(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Conv", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), true, "Only deprecated converterClass attribute – should be valid"), // Only modern class attribute (valid)
        Arguments.of(Map.of(BaseModelAction.CLASS_ATTRIBUTE, "com.example.Class", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), true, "Only modern class attribute – should be valid"), // Empty class attribute but valid converterClass (valid)
        Arguments.of(Map.of(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Conv", BaseModelAction.CLASS_ATTRIBUTE, "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), true, "Empty class attribute but valid converterClass – should be valid"), // Empty converterClass attribute but valid class (valid)
        Arguments.of(Map.of(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "", BaseModelAction.CLASS_ATTRIBUTE, "com.example.Class", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg"), true, "Empty converterClass attribute but valid class – should be valid"));
    }

    /**
     * -----------------------------------------------------------------
     *  Scenario 1 – both required attributes are missing.
     *  The method should return {@code false}.
     *  -----------------------------------------------------------------
     */
    @Test
    void whenBothClassAttributesMissing_thenPreconditionsInvalid() {
        // No class attributes, but conversionWord is required.
        Map<String, String> map = new HashMap<>();
        map.put(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg");
        Attributes attrs = attributesFromMap(map);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        boolean result = action.callValidPreconditions(ctx, "conversionRule", attrs);
        assertFalse(result, "validPreconditions should be false when both class attributes are missing");
    }

    /**
     * -----------------------------------------------------------------
     *  Scenario 2 – only the deprecated attribute (converterClass) is present.
     *  The method should treat the configuration as valid (returns {@code true})
     *  and emit a deprecation warning (the warning is logged internally – we
     *  only verify the boolean result here).
     *  -----------------------------------------------------------------
     */
    @Test
    void whenOnlyDeprecatedAttributePresent_thenPreconditionsValid() {
        Map<String, String> map = new HashMap<>();
        map.put(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "some.converter.Class");
        map.put(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg");
        Attributes attrs = attributesFromMap(map);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        boolean result = action.callValidPreconditions(ctx, "conversionRule", attrs);
        assertTrue(result, "validPreconditions should be true when only the deprecated attribute is supplied");
    }

    /**
     * -----------------------------------------------------------------
     *  Scenario 3 – only the modern {@code class} attribute is present.
     *  The method should return {@code true}.
     *  -----------------------------------------------------------------
     */
    @Test
    void whenOnlyClassAttributePresent_thenPreconditionsValid() {
        Map<String, String> map = new HashMap<>();
        map.put(BaseModelAction.CLASS_ATTRIBUTE, "my.package.MyConverter");
        map.put(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg");
        Attributes attrs = attributesFromMap(map);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        boolean result = action.callValidPreconditions(ctx, "conversionRule", attrs);
        assertTrue(result, "validPreconditions should be true when only the class attribute is supplied");
    }

    /**
     * -----------------------------------------------------------------
     *  Scenario 4 – both attributes are supplied.
     *  The method should still be valid (returns {@code true}) and log a
     *  warning that the modern attribute overrides the deprecated one.
     *  -----------------------------------------------------------------
     */
    @Test
    void whenBothAttributesPresent_thenPreconditionsValid() {
        Map<String, String> map = new HashMap<>();
        map.put(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "old.converter.Class");
        map.put(BaseModelAction.CLASS_ATTRIBUTE, "new.converter.Class");
        map.put(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "%msg");
        Attributes attrs = attributesFromMap(map);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        boolean result = action.callValidPreconditions(ctx, "conversionRule", attrs);
        assertTrue(result, "validPreconditions should be true when both attributes are supplied");
    }

    /**
     * -----------------------------------------------------------------
     *  Parameterised test that covers the JSON‑driven scenarios.
     *
     *  Each argument consists of:
     *  <ul>
     *      <li>a map representing the XML attributes supplied to the rule,</li>
     *      <li>the expected boolean result of {@code validPreconditions},</li>
     *      <li>a short description (used only for readability).</li>
     *  </ul>
     *  -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("preconditionArguments")
    void testValidPreconditions(Map<String, String> attrMap, boolean expectedResult, String description) {
        Attributes attrs = attributesFromMap(attrMap);
        SaxEventInterpretContext ctx = new SaxEventInterpretContext(mockContext, mockInterpreter);
        boolean actual = action.callValidPreconditions(ctx, "conversionRule", attrs);
        assertEquals(expectedResult, actual, () -> "Expected validPreconditions to return " + expectedResult + " for case: " + description);
    }

    /**
     * -----------------------------------------------------------------
     *  Explicit test for the null {@link SaxEventInterpretationContext} case.
     *  The implementation creates a {@code PreconditionValidator} with the
     *  supplied context; a {@code NullPointerException} is the documented
     *  outcome.
     *  -----------------------------------------------------------------
     */
    @Test
    void whenContextIsNull_thenThrowsNullPointerException() {
        Attributes attrs = attributesFromMap(Map.of());
        assertThrows(NullPointerException.class, () -> action.callValidPreconditions(null, "conversionRule", attrs), "validPreconditions should propagate NPE when the context is null");
    }
}
