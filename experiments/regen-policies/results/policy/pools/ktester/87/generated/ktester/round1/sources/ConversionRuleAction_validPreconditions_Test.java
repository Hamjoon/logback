package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static ch.qos.logback.core.joran.JoranConstants.CONVERSION_WORD_ATTRIBUTE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConversionRuleAction_validPreconditions_Test {

    private ConversionRuleAction action;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpretationContext mockSeic;

    @Mock
    private Attributes mockAttributes;

    /* -------------------------------------------------------------
     *  Parameterised normal‑behaviour tests (no exceptions)
     * ------------------------------------------------------------- */
    private static class NormalCase {

        final String description;

        // value for the new "class" attribute (null → missing)
        final String classAttr;

        // value for the deprecated attribute (null → missing)
        final String converterClassAttr;

        // value for the required conversionWord attribute (null → missing)
        final String conversionWord;

        // what the method should return
        final boolean expectedResult;

        NormalCase(String description, String classAttr, String converterClassAttr, String conversionWord, boolean expectedResult) {
            this.description = description;
            this.classAttr = classAttr;
            this.converterClassAttr = converterClassAttr;
            this.conversionWord = conversionWord;
            this.expectedResult = expectedResult;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked Context.
        action = new ConversionRuleAction();
        action.setContext(mockContext);
        action = new ConversionRuleAction();
        action.setContext(mockContext);
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// both required attributes missing → false
        Arguments.of(new NormalCase("Both class and converterClass missing", null, null, "dummyWord", false)), // only new class attribute present → true
        Arguments.of(new NormalCase("Only class attribute present", "com.example.MyConverter", null, "dummyWord", true)), // only deprecated attribute present → true (warning expected)
        Arguments.of(new NormalCase("Only converterClass attribute present", null, "com.example.MyConverter", "dummyWord", true)), // both attributes present → true (class overrides)
        Arguments.of(new NormalCase("Both class and converterClass present", "com.example.NewConverter", "com.example.OldConverter", "dummyWord", true)), // class attribute empty → treated as missing → false
        Arguments.of(new NormalCase("Class attribute empty string", "", null, "dummyWord", false)), // converterClass attribute empty → treated as missing → false
        Arguments.of(new NormalCase("converterClass attribute empty string", null, "", "dummyWord", false)), // valid class but missing conversionWord → false
        Arguments.of(new NormalCase("Missing conversionWord attribute", "com.example.MyConverter", null, null, false)), // all valid attributes present → true
        Arguments.of(new NormalCase("All required attributes present and valid", "com.example.MyConverter", null, "myWord", true)));
    }

    /**
     * Both the new {@code class} attribute and the deprecated {@code converterClass}
     * attribute are missing. The method should return {@code false}.
     */
    @Test
    void validPreconditions_missingBothAttributes_returnsFalse() {
        // Both attributes return null → considered missing.
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
        // Provide a dummy conversionWord to avoid a missing‑attribute error on that field.
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
        boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
        assertFalse(result, "When both class and converterClass are missing, validPreconditions should return false");
    }

    /**
     * Only the deprecated {@code converterClass} attribute is present.
     * The method should treat this as valid (returns {@code true}) and emit a warning
     * (the warning itself is not asserted here).
     */
    @Test
    void validPreconditions_onlyDeprecatedAttributePresent_returnsTrue() {
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.converter.Class");
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
        boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
        assertTrue(result, "When only converterClass is present, validPreconditions should return true");
    }

    /**
     * Only the new {@code class} attribute is present.
     * The method should return {@code true}.
     */
    @Test
    void validPreconditions_onlyClassAttributePresent_returnsTrue() {
        when(mockAttributes.getValue("class")).thenReturn("my.converter.Class");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
        boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
        assertTrue(result, "When only class attribute is present, validPreconditions should return true");
    }

    /**
     * Both the new {@code class} attribute and the deprecated {@code converterClass}
     * attribute are present. According to the implementation this is allowed (the
     * {@code class} attribute overrides) and the method should return {@code true}.
     */
    @Test
    void validPreconditions_bothAttributesPresent_returnsTrue() {
        when(mockAttributes.getValue("class")).thenReturn("my.converter.NewClass");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.converter.OldClass");
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
        boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
        assertTrue(result, "When both class and converterClass are present, validPreconditions should return true");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("normalCasesProvider")
    void validPreconditions_normalScenarios(NormalCase tc) {
        // -----------------------------------------------------------------
        // Configure the mock Attributes according to the test case.
        // -----------------------------------------------------------------
        when(mockAttributes.getValue("class")).thenReturn(tc.classAttr);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(tc.converterClassAttr);
        when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn(tc.conversionWord);
        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        boolean result = action.validPreconditions(mockSeic, "conversionRule", mockAttributes);
        // -----------------------------------------------------------------
        // Verify the result matches expectation.
        // -----------------------------------------------------------------
        assertEquals(tc.expectedResult, result, () -> "Unexpected result for case: " + tc.description);
    }

    @Test
    void validPreconditions_nullSeic_throwsNullPointerException() {
        // Attributes are irrelevant for this test – they will not be accessed
        // before the NPE is thrown.
        assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "conversionRule", mockAttributes), "Passing a null SaxEventInterpretationContext should throw NPE");
    }

    @Test
    void validPreconditions_nullName_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> action.validPreconditions(mockSeic, null, mockAttributes), "Passing a null element name should throw NPE");
    }

    @Test
    void validPreconditions_nullAttributes_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> action.validPreconditions(mockSeic, "conversionRule", null), "Passing a null Attributes object should throw NPE");
    }

    @Test
    void validPreconditions_attributesThrowsRuntimeException_propagates() {
        // Create a fresh mock that throws on any call to getLength()
        Attributes explodingAttributes = mock(Attributes.class);
        when(explodingAttributes.getLength()).thenThrow(new RuntimeException("boom"));
        // The validator may also call getValue; we let it return null to keep the focus
        when(explodingAttributes.getValue(anyString())).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockSeic, "conversionRule", explodingAttributes), "A RuntimeException from Attributes should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
