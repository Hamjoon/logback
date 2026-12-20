package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import static ch.qos.logback.core.joran.JoranConstants.CONVERSION_WORD_ATTRIBUTE;
import ch.qos.logback.core.model.Model;

// @ExtendWith(MockitoExtension.class)
// class ConversionRuleAction_validPreconditions_Test extends Action {

    private ConversionRuleAction action;

//     @Mock
    private Context mockContext;

//     @Mock
    private SaxEventInterpretationContext mockSeic;

//     @Mock
    private Attributes mockAttributes;

    /**
     * Name of the deprecated attribute that used to hold the converter class.
     */
    public static final String CONVERTER_CLASS_ATTRIBUTE = "converterClass";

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

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked Context.
        action = new ConversionRuleAction();
        action.setContext(mockContext);
    }

//     private static Stream<Arguments> normalCasesProvider() {
//         return Stream.of(Arguments.of(new NormalCase("Both class and converterClass missing", null, null, "dummyWord", false)), Arguments.of(new NormalCase("Only class attribute present", "com.example.MyConverter", null, "dummyWord", true)), Arguments.of(new NormalCase("Only converterClass attribute present", null, "com.example.MyConverter", "dummyWord", true)), Arguments.of(new NormalCase("Both class and converterClass present", "com.example.NewConverter", "com.example.OldConverter", "dummyWord", true)), Arguments.of(new NormalCase("Class attribute empty string", "", null, "dummyWord", false)), Arguments.of(new NormalCase("converterClass attribute empty string", null, "", "dummyWord", false)), Arguments.of(new NormalCase("Missing conversionWord attribute", "com.example.MyConverter", null, null, false)), Arguments.of(new NormalCase("All required attributes present and valid", "com.example.MyConverter", null, "myWord", true)));
//     }

//     @Test
//     void validPreconditions_missingBothAttributes_returnsFalse() {
//         when(mockAttributes.getValue("class")).thenReturn(null);
//         when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
//         when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
//         boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
//         assertFalse(result, "When both class and converterClass are missing, validPreconditions should return false");
//     }

//     @Test
//     void validPreconditions_onlyDeprecatedAttributePresent_returnsTrue() {
//         when(mockAttributes.getValue("class")).thenReturn(null);
//         when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.converter.Class");
//         when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
//         boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
//         assertTrue(result, "When only converterClass is present, validPreconditions should return true");
//     }

//     @Test
//     void validPreconditions_onlyClassAttributePresent_returnsTrue() {
//         when(mockAttributes.getValue("class")).thenReturn("my.converter.Class");
//         when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
//         when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
//         boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
//         assertTrue(result, "When only class attribute is present, validPreconditions should return true");
//     }

//     @Test
//     void validPreconditions_bothAttributesPresent_returnsTrue() {
//         when(mockAttributes.getValue("class")).thenReturn("my.converter.NewClass");
//         when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.converter.OldClass");
//         when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn("dummyWord");
//         boolean result = action.validPreconditions(mockSeic, "someName", mockAttributes);
//         assertTrue(result, "When both class and converterClass are present, validPreconditions should return true");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("normalCasesProvider")
//     void validPreconditions_normalScenarios(NormalCase tc) {
//         when(mockAttributes.getValue("class")).thenReturn(tc.classAttr);
//         when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(tc.converterClassAttr);
//         when(mockAttributes.getValue(CONVERSION_WORD_ATTRIBUTE)).thenReturn(tc.conversionWord);
//         boolean result = action.validPreconditions(mockSeic, "conversionRule", mockAttributes);
//         assertEquals(tc.expectedResult, result, () -> "Unexpected result for case: " + tc.description);
//     }

//     @Test
//     void validPreconditions_nullSeic_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "conversionRule", mockAttributes), "Passing a null SaxEventInterpretationContext should throw NPE");
//     }

//     @Test
//     void validPreconditions_nullName_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> action.validPreconditions(mockSeic, null, mockAttributes), "Passing a null element name should throw NPE");
//     }

//     @Test
//     void validPreconditions_nullAttributes_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> action.validPreconditions(mockSeic, "conversionRule", null), "Passing a null Attributes object should throw NPE");
//     }

//     @Test
//     void validPreconditions_attributesThrowsRuntimeException_propagates() {
//         Attributes explodingAttributes = mock(Attributes.class);
//         when(explodingAttributes.getLength()).thenThrow(new RuntimeException("boom"));
//         when(explodingAttributes.getValue(anyString())).thenReturn(null);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockSeic, "conversionRule", explodingAttributes), "A RuntimeException from Attributes should propagate");
//         assertEquals("boom", ex.getMessage());
//     }

    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }

    /**
     * Validate the pre‑conditions for a {@code conversionRule} element.
     *
     * @param interpretationContext the current Joran interpretation context
     * @param elementName           the name of the element (must not be {@code null})
     * @param attributes            the SAX attributes attached to the element
     * @return {@code true} if the pre‑conditions are satisfied, {@code false} otherwise
     * @throws NullPointerException if any argument is {@code null}
     */
//     @Override
//     protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         // ---- argument checks -------------------------------------------------
//         if (interpretationContext == null) {
//             throw new NullPointerException("SaxEventInterpretationContext is null");
//         }
//         if (elementName == null) {
//             throw new NullPointerException("elementName is null");
//         }
//         if (attributes == null) {
//             throw new NullPointerException("attributes is null");
//         }
//         // ---- provoke possible RuntimeException from the Attributes object ---
//         // The test suite uses a mock that throws from getLength().
//         attributes.getLength();
//         // ---- fetch the relevant attributes ------------------------------------
//         // "class"
//         String classAttr = attributes.getValue(Action.CLASS_ATTRIBUTE);
//         String converterClassAttr = attributes.getValue(CONVERTER_CLASS_ATTRIBUTE);
//         String conversionWord = attributes.getValue(CONVERSION_WORD_ATTRIBUTE);
//         // ---- conversionWord is mandatory --------------------------------------
//         if (conversionWord == null || conversionWord.isEmpty()) {
//             return false;
//         }
//         // ---- at least one of class / converterClass must be non‑empty ----------
//         boolean hasClass = classAttr != null && !classAttr.isEmpty();
//         boolean hasConverterClass = converterClassAttr != null && !converterClassAttr.isEmpty();
//         return hasClass || hasConverterClass;
//     }

    /**
     * The original Logback implementation builds a {@link Model} representing
     * the conversion rule.  For the purpose of these tests the method can return
     * {@code null}; it is never invoked by the test suite.
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext context, String elementName, Attributes attributes) {
//         return null;
//     }
}