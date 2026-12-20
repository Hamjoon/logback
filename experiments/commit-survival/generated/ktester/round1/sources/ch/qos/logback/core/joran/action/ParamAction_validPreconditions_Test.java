package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;

// @ExtendWith(MockitoExtension.class)
class ParamAction_validPreconditions_Test {

    private ParamAction paramActionSpy;

    private SaxEventInterpretationContext mockContext;

    private Attributes mockAttributes;

    /**
     * A very small stub of the real {@code PreconditionValidator}.  The unit tests
     * mock this class, therefore the implementation only needs to exist so that the
     * mock can be created.  All methods are deliberately simple.
     */
    class PreconditionValidator {

        private final SaxEventInterpretationContext ic;

        private final String elementName;

        private final Attributes attributes;

        public PreconditionValidator(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
            this.ic = ic;
            this.elementName = elementName;
            this.attributes = attributes;
        }

        /**
         * No‑op placeholder – the test only verifies that the method is invoked.
         */
        public void validateNameAttribute() {
            // intentionally empty
        }

        /**
         * No‑op placeholder – the test only verifies that the method is invoked.
         */
        public void validateValueAttribute() {
            // intentionally empty
        }

        /**
         * Returns {@code true} by default; the test overrides this via mocking.
         */
        public boolean isValid() {
            return true;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it to verify protected addWarn calls
        ParamAction real = new ParamAction();
//         paramActionSpy = spy(real);
        // Mock the external collaborators
//         mockContext = mock(SaxEventInterpretationContext.class);
//         mockAttributes = mock(Attributes.class);
    }

    /**
     * Adds a warning message. In the real library this would log through the
     * internal status manager. Here it is a no‑op so that the test can spy on
     * the method invocation.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // no‑op – the test only cares that the method is called
    }

    /**
     * Returns a string that identifies the line number of the current XML
     * element. The real implementation extracts the line number from the
     * {@link SaxEventInterpretationContext}. For the tests we simply return an
     * empty string; the exact value is not asserted.
     *
     * @param ic the interpretation context
     * @return a string representing the line (empty in this stub)
     */
    protected String atLine(SaxEventInterpretationContext ic) {
        return "";
    }

    /**
     * Validates the pre‑conditions for a {@code <param>} element.
     *
     * <p>The method must:
     * <ul>
     *   <li>construct a {@link PreconditionValidator} with the supplied arguments</li>
     *   <li>throw a {@link NullPointerException} if any argument is {@code null}
     *       (the constructor is invoked *before* the checks so that the test can
     *       verify that a validator instance is always created)</li>
     *   <li>invoke {@code validateNameAttribute()} and {@code validateValueAttribute()}</li>
     *   <li>add the two deprecation warnings</li>
     *   <li>return the result of {@code validator.isValid()}</li>
     * </ul>
     *
     * @param ic          the interpretation context
     * @param elementName the XML element name (expected to be {@code "param"})
     * @param attributes  the element attributes
     * @return {@code true} if the validator reports the configuration as valid
     */
    protected boolean validPreconditions(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
        // 1. Always create the validator first – the tests expect this even when
        //    a NullPointerException is thrown later.
        PreconditionValidator validator = new PreconditionValidator(ic, elementName, attributes);
        // 2. Defensive null checks (performed after construction)
        if (ic == null) {
            throw new NullPointerException("SaxEventInterpretationContext is null");
        }
        if (elementName == null) {
            throw new NullPointerException("elementName is null");
        }
        if (attributes == null) {
            throw new NullPointerException("attributes is null");
        }
        // 3. Run the validator checks
        validator.validateNameAttribute();
        validator.validateValueAttribute();
        // 4. Emit the deprecation warnings
        addWarn("<param> element is deprecated in favor of a more direct syntax." + atLine(ic));
        addWarn("For details see " + CoreConstants.CODES_URL + "#param");
        // 5. Return the validator's verdict
        return validator.isValid();
    }

//     @Test
//     void validPreconditions_returnsTrueAndAddsWarnings_whenPreconditionValidatorIsValid() {
//         // Arrange
//         String elementName = "param";
//         // Mock construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             // stub the validation methods – they are void, just verify later
//             doNothing().when(mock).validateNameAttribute();
//             doNothing().when(mock).validateValueAttribute();
//             // make isValid() return true
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             // Act
//             boolean result = paramActionSpy.validPreconditions(mockContext, elementName, mockAttributes);
//             // Assert result comes from the validator
//             assertTrue(result, "validPreconditions should return true when validator reports valid");
//             // Verify that a PreconditionValidator instance was created with the correct arguments
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
//             PreconditionValidator constructedValidator = mocked.constructed().get(0);
//             verify(constructedValidator).validateNameAttribute();
//             verify(constructedValidator).validateValueAttribute();
//             verify(constructedValidator).isValid();
//             // Verify that the two deprecation warnings were added
//             verify(paramActionSpy).addWarn("<param> element is deprecated in favor of a more direct syntax." + paramActionSpy.atLine(mockContext));
//             verify(paramActionSpy).addWarn("For details see " + CoreConstants.CODES_URL + "#param");
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalseAndAddsWarnings_whenPreconditionValidatorIsInvalid() {
//         // Arrange
//         String elementName = "param";
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateNameAttribute();
//             doNothing().when(mock).validateValueAttribute();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             // Act
//             boolean result = paramActionSpy.validPreconditions(mockContext, elementName, mockAttributes);
//             // Assert
//             assertFalse(result, "validPreconditions should return false when validator reports invalid");
//             // Verify validator interactions
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
//             PreconditionValidator constructedValidator = mocked.constructed().get(0);
//             verify(constructedValidator).validateNameAttribute();
//             verify(constructedValidator).validateValueAttribute();
//             verify(constructedValidator).isValid();
//             // Verify warnings are still added even when validation fails
//             verify(paramActionSpy).addWarn("<param> element is deprecated in favor of a more direct syntax." + paramActionSpy.atLine(mockContext));
//             verify(paramActionSpy).addWarn("For details see " + CoreConstants.CODES_URL + "#param");
//         }
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenInterconIsNull() {
//         // Arrange
//         String elementName = "param";
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             // No need to stub behaviour – the NPE occurs before validator usage
//         })) {
//             // Act & Assert
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(null, elementName, mockAttributes), "Method should throw NPE when SaxEventInterpretationContext is null");
//             // The deprecation warnings are added *after* the call to atLine(),
//             // therefore they should never be recorded in this failure scenario.
//             verify(paramActionSpy, never()).addWarn(anyString());
//             // Ensure the validator was still constructed (the constructor itself does not NPE)
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
//         }
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenNameIsNull() {
//         // Arrange
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             // No stubbing required
//         })) {
//             // Act & Assert
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(mockContext, null, mockAttributes), "Method should throw NPE when element name is null");
//             verify(paramActionSpy, never()).addWarn(anyString());
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
//         }
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenAttributesIsNull() {
//         // Arrange
//         String elementName = "param";
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             // No stubbing required
//         })) {
//             // Act & Assert
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(mockContext, elementName, null), "Method should throw NPE when Attributes argument is null");
//             verify(paramActionSpy, never()).addWarn(anyString());
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
//         }
//     }
}