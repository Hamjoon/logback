package ch.qos.logback.core.joran.conditional;

import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

// @ExtendWith(MockitoExtension.class)
class ElseAction_validPreconditions_Test {

//     @Mock
    SaxEventInterpretationContext interpContext;

//     @Mock
    Attributes attributes;

    private ElseAction elseAction;

//     @BeforeEach
    void setupBeforeEach() {
        elseAction = new ElseAction();
    }

//     private static Stream<Arguments> provideAttributeCounts() {
//         return Stream.of(Arguments.of("Zero attributes - valid preconditions", "else", 0, true), Arguments.of("One attribute - invalid preconditions", "else", 1, false), Arguments.of("Two attributes - invalid preconditions", "if", 2, false), Arguments.of("Empty name with zero attributes - valid", "", 0, true));
//     }

    /**
     * Checks whether the supplied arguments satisfy the pre‑conditions for an
     * {@code <else>} element.
     *
     * @param context      the current interpretation context (must not be {@code null})
     * @param elementName  the name of the element being processed (must not be {@code null})
     * @param attributes   the SAX attributes associated with the element (must not be {@code null})
     * @return {@code true} if the element has no attributes; {@code false} otherwise
     * @throws NullPointerException if any argument is {@code null}
     */
    public boolean validPreconditions(SaxEventInterpretationContext context, String elementName, Attributes attributes) {
        if (context == null) {
            throw new NullPointerException("interpretationContext is null");
        }
        if (elementName == null) {
            throw new NullPointerException("elementName is null");
        }
        if (attributes == null) {
            throw new NullPointerException("attributes is null");
        }
        // An <else> element must not have any attributes.
        // Any exception from attributes.getLength() is allowed to propagate.
        return attributes.getLength() == 0;
    }

//     @Test
//     void validPreconditions_returnsTrue_whenNoAttributes() {
//         when(attributes.getLength()).thenReturn(0);
//         boolean result = elseAction.validPreconditions(interpContext, "else", attributes);
//         assertTrue(result, "validPreconditions should return true when there are no attributes");
//     }

//     @Test
//     void validPreconditions_returnsFalse_whenAttributesPresent() {
//         when(attributes.getLength()).thenReturn(3);
//         boolean result = elseAction.validPreconditions(interpContext, "else", attributes);
//         assertFalse(result, "validPreconditions should return false when attributes are present");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{1}'', attrs={2} → expected={3}")
//     @MethodSource("provideAttributeCounts")
//     void validPreconditions_booleanResult(String testName, String elementName, int attributeCount, boolean expectedResult) {
//         when(attributes.getLength()).thenReturn(attributeCount);
//         boolean result = elseAction.validPreconditions(interpContext, elementName, attributes);
//         assertEquals(expectedResult, result, () -> String.format("Expected %s for name='%s' with %d attributes", expectedResult, elementName, attributeCount));
//     }

//     @Test
//     void validPreconditions_throws_NullPointerException_whenAttributesIsNull() {
//         Attributes nullAttributes = null;
//         assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(interpContext, "else", nullAttributes), "Passing a null Attributes should result in NPE");
//     }

//     @Test
//     void validPreconditions_throws_NullPointerException_whenInterpretationContextIsNull() {
//         SaxEventInterpretationContext nullContext = null;
//         when(attributes.getLength()).thenReturn(0);
//         assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(nullContext, "else", attributes), "Passing a null SaxEventInterpretationContext should result in NPE");
//     }

//     @Test
//     void validPreconditions_throws_NullPointerException_whenElementNameIsNull() {
//         String nullName = null;
//         when(attributes.getLength()).thenReturn(0);
//         assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(interpContext, nullName, attributes), "Passing a null element name should result in NPE");
//     }

//     @Test
//     void validPreconditions_propagates_exception_fromAttributes_getLength() {
//         when(attributes.getLength()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> elseAction.validPreconditions(interpContext, "else", attributes), "Exception from Attributes.getLength() must propagate");
//         assertEquals("boom", ex.getMessage());
//     }
}