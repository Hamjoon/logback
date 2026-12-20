package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.action.Action;

// @ExtendWith(MockitoExtension.class)
// class ThenAction_validPreconditions_Test extends Action {

    private ThenAction thenAction;

    private SaxEventInterpretationContext interpretationContext;

//     @Mock
//     private Context mockContext;

//     @Mock
    private SaxEventInterpretationContext // Note: using the same type for simplicity
    mockInterpreter;

//     @Mock
    private Attributes mockAttributes;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks created by @Mock annotations
//         MockitoAnnotations.openMocks(this);
        // Create a real instance of the class under test
        thenAction = new ThenAction();
        // Build a real SaxEventInterpretationContext using mocked collaborators
        //         interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

//     private static Stream<String> zeroAttributesNameProvider() {
//         return Stream.of(null, "", "customThen");
//     }

//     @Test
//     void validPreconditions_returnsTrueWhenNoAttributes() {
//         // GIVEN – an Attributes mock that reports zero attributes
//         when(mockAttributes.getLength()).thenReturn(0);
//         // WHEN
//         boolean result = thenAction.validPreconditions(interpretationContext, "someName", mockAttributes);
//         // THEN
//         assertTrue(result, "validPreconditions should return true when there are no attributes");
//     }

//     @Test
//     void validPreconditions_returnsFalseWhenAttributesPresent() {
//         // GIVEN – an Attributes mock that reports at least one attribute
//         when(mockAttributes.getLength()).thenReturn(2);
//         // The actual attribute values are irrelevant for the validator; we just need a non‑zero length
//         when(mockAttributes.getQName(anyInt())).thenReturn("attrName");
//         when(mockAttributes.getValue(anyInt())).thenReturn("attrValue");
//         // WHEN
//         boolean result = thenAction.validPreconditions(interpretationContext, "someName", mockAttributes);
//         // THEN
//         assertFalse(result, "validPreconditions should return false when attributes are present");
//     }

    /**
     * The {@code name} argument is not used by the validation logic.
     * Verify that {@code null}, empty and custom names all behave the same
     * when there are zero attributes.
     */
//     @ParameterizedTest
//     @MethodSource("zeroAttributesNameProvider")
//     void validPreconditions_zeroAttributes_variousNames(String name) {
//         when(mockAttributes.getLength()).thenReturn(0);
//         boolean result = thenAction.validPreconditions(interpretationContext, name, mockAttributes);
//         assertTrue(result, () -> "Expected true for name [" + name + "] with zero attributes");
//     }

//     @Test
//     void validPreconditions_returnsFalseWhenAttributesPresent_andNameIsNull() {
//         when(mockAttributes.getLength()).thenReturn(3);
//         when(mockAttributes.getQName(anyInt())).thenReturn("attr");
//         when(mockAttributes.getValue(anyInt())).thenReturn("val");
//         boolean result = thenAction.validPreconditions(interpretationContext, null, mockAttributes);
//         assertFalse(result, "Even with a null name, non‑zero attributes must make pre‑conditions invalid");
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenAttributesIsNull() {
//         // No stubbing needed – the method will dereference the null Attributes
//         assertThrows(NullPointerException.class, () -> thenAction.validPreconditions(interpretationContext, "then", null), "Passing null Attributes should result in NPE");
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenInterpretationContextIsNull() {
//         when(mockAttributes.getLength()).thenReturn(0);
//         assertThrows(NullPointerException.class, () -> thenAction.validPreconditions(null, "then", mockAttributes), "Passing null SaxEventInterpretationContext should result in NPE");
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenBothContextAndAttributesAreNull() {
//         assertThrows(NullPointerException.class, () -> thenAction.validPreconditions(null, "then", null), "Both null arguments should cause NPE");
//     }

//     @Test
//     void validPreconditions_propagatesException_whenAttributesGetLengthThrows() {
//         when(mockAttributes.getLength()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> thenAction.validPreconditions(interpretationContext, "then", mockAttributes), "Exception from getLength() must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void validPreconditions_propagatesException_whenAttributesGetLocalNameThrows() {
//         // The validator will call getLength() first, then iterate over indices.
//         when(mockAttributes.getLength()).thenReturn(1);
//         when(mockAttributes.getLocalName(0)).thenThrow(new IllegalStateException("localName failure"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> thenAction.validPreconditions(interpretationContext, "then", mockAttributes), "Exception from getLocalName() must propagate");
//         assertEquals("localName failure", ex.getMessage());
//     }

//     @Override
//     protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
//         // The contract of the tests requires a NPE when attributes is null.
//         // Accessing it immediately guarantees that behaviour.
//         int length = attributes.getLength();
//         // No attributes – the pre‑condition is satisfied.
//         // We deliberately dereference the interpretation context so that a null
//         // context triggers a NullPointerException (as asserted by one of the tests).
//         if (length == 0) {
//             // The returned value is irrelevant; the call simply forces a dereference.
//             interpretationContext.getSaxEventInterpreter();
//             return true;
//         }
//         // One or more attributes – the pre‑condition fails.
//         // Iterate over the attributes to ensure that any exception thrown by
//         // getLocalName or getValue propagates to the caller.
//         for (int i = 0; i < length; i++) {
//             attributes.getLocalName(i);
//             attributes.getValue(i);
//         }
//         return false;
//     }
}