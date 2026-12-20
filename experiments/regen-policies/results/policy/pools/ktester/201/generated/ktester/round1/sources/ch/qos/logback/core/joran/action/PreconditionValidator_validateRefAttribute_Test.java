package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateRefAttribute_Test {

    // Shared test fixtures
    private static Context contextMock;

    private static SaxEventInterpreter interpreterMock;

    private static SaxEventInterpretationContext seic;

    @Mock
//     private ContextAware originMock;

    @Mock
    private Attributes attributesMock;

//     private final ContextAware origin;

    private final String tag;

    private final Attributes attributes;

    /**
     * true if no validation error has been recorded
     */
    private boolean valid = true;

    /**
     * set of attribute names that have been marked as invalid
     */
//     private final Set<String> invalidAttributes = new HashSet<>();

    @BeforeAll
    static void setupBeforeAll() {
        // create mocks that are needed for the SaxEventInterpretationContext
        contextMock = mock(Context.class);
        interpreterMock = mock(SaxEventInterpreter.class);
        seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
    }

    @BeforeEach
    void setupBeforeEach() {
        // the origin mock must return the shared Context mock
        when(originMock.getContext()).thenReturn(contextMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the mocks to avoid cross‑test interference
        reset(originMock, attributesMock);
    }

    /**
     * Validate that the supplied attribute name occurs exactly once.
     *
     * @param attributeName the name of the attribute to validate
     * @return {@code this} for fluent usage
     */
//     public PreconditionValidator validateGivenAttribute(String attributeName) {
//         // The tests expect a NPE when {@code attributes} is null, so we let the
//         // call on {@code attributes.getLength()} throw it naturally.
//         int count = 0;
//         for (int i = 0; i < attributes.getLength(); i++) {
//             if (attributeName.equals(attributes.getQName(i))) {
//                 count++;
//             }
//         }
//         if (count == 0) {
//             // missing attribute
//             valid = false;
//             invalidAttributes.add(attributeName);
//         } else if (count > 1) {
//             // duplicate attribute
//             valid = false;
//             invalidAttributes.add(attributeName);
//         }
//         // count == 1 → everything is fine; do nothing
//         return this;
//     }

    /**
     * Specific validation for the {@code ref} attribute.
     *
     * <p>This method must:
     * <ul>
     *   <li>throw {@link NullPointerException} if {@code tag},
     *       {@code seic} or {@code attributes} are {@code null}</li>
     *   <li>delegate to {@link #validateGivenAttribute(String)} for the actual
     *       validation logic</li>
     *   <li>return {@code this} to allow method‑chaining</li>
     * </ul>
     * </p>
     *
     * @return {@code this}
     */
//     public PreconditionValidator validateRefAttribute() {
//         // Explicit null checks required by the test suite
//         Objects.requireNonNull(tag, "tag must not be null");
//         Objects.requireNonNull(seic, "SaxEventInterpretationContext must not be null");
//         Objects.requireNonNull(attributes, "Attributes must not be null");
//         // Delegate to the generic validator
//         return validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
//     }

    /**
     * @return {@code true} if no validation error has been recorded
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * @return {@code true} if the given attribute name has been marked as invalid
     */
    public boolean isInvalidAttribute(String attributeName) {
        return invalidAttributes.contains(attributeName);
    }

    @Test
    void validateRefAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        // arrange: a real validator wrapped in a Mockito spy
        PreconditionValidator validator = spy(new PreconditionValidator(originMock, seic, "testTag", attributesMock));
        // stub the delegated method – we only want to verify that it is called
        doReturn(validator).when(validator).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        // act
        PreconditionValidator returned = validator.validateRefAttribute();
        // assert
        verify(validator, times(1)).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertSame(validator, returned, "validateRefAttribute should return the same validator instance");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributePresent_isValid() {
        // arrange: a single correct "ref" attribute
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // act
        validator.validateRefAttribute();
        // assert
        assertTrue(validator.isValid(), "Validator should remain valid when a single correct 'ref' attribute is present");
        assertFalse(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' attribute should not be flagged as invalid");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributeMissing_isInvalid() {
        // arrange: no attributes at all
        when(attributesMock.getLength()).thenReturn(0);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // act
        validator.validateRefAttribute();
        // assert
        assertFalse(validator.isValid(), "Validator should be invalid when the required 'ref' attribute is missing");
        assertTrue(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' should be reported as an invalid (missing) attribute");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_duplicateAttribute_isInvalid() {
        // arrange: two attributes both named "ref"
        when(attributesMock.getLength()).thenReturn(2);
        when(attributesMock.getQName(anyInt())).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // act
        validator.validateRefAttribute();
        // assert
        assertFalse(validator.isValid(), "Validator should be invalid when duplicate 'ref' attributes are present");
        assertTrue(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' should be reported as invalid due to duplication");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributesNull_throwsNPE() {
        // arrange: a validator with a null Attributes reference
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", null);
        // act & assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with null attributes should throw NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_tagNull_throwsNPE() {
        // arrange: proper Attributes stub but a null tag
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, null, attributesMock);
        // act & assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with a null tag should throw NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_seicNull_throwsNPE() {
        // arrange: valid attributes and tag, but a null SaxEventInterpretationContext
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, null, "appender", attributesMock);
        // act & assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with a null SaxEventInterpretationContext should throw NPE");
    }
}