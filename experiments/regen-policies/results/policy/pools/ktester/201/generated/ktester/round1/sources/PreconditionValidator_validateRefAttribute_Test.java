package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateRefAttribute_Test {

    // Shared test fixtures
    private static Context contextMock;

    private static SaxEventInterpreter interpreterMock;

    private static SaxEventInterpretationContext seic;

    @Mock
    private ContextAware originMock;

    @Mock
    private Attributes attributesMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock the Context that will be returned by the ContextAware mock
        contextMock = mock(Context.class);
        // Mock the interpreter required by SaxEventInterpretationContext
        interpreterMock = mock(SaxEventInterpreter.class);
        // Create a real SaxEventInterpretationContext using the mocked collaborators
        seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the ContextAware mock to return the shared Context mock
        when(originMock.getContext()).thenReturn(contextMock);
        // No specific behavior is required for the Attributes mock in this test
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage
        reset(originMock, attributesMock);
    }

    @Test
    void validateRefAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        // Arrange: create a spy of a real PreconditionValidator instance
        PreconditionValidator validator = spy(new PreconditionValidator(originMock, seic, "testTag", attributesMock));
        // Stub the delegated method so that we can verify the call without executing its logic
        doReturn(validator).when(validator).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        // Act: invoke the method under test
        PreconditionValidator returned = validator.validateRefAttribute();
        // Assert: verify delegation and fluent return
        verify(validator, times(1)).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertSame(validator, returned, "validateRefAttribute should return the same validator instance");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributePresent_isValid() {
        // Arrange: a single, correct "ref" attribute
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // Act
        validator.validateRefAttribute();
        // Assert: validator stays valid and the attribute is not marked invalid
        assertTrue(validator.isValid(), "Validator should remain valid when a single correct 'ref' attribute is present");
        assertFalse(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' attribute should not be flagged as invalid");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributeMissing_isInvalid() {
        // Arrange: no attributes at all
        when(attributesMock.getLength()).thenReturn(0);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // Act
        validator.validateRefAttribute();
        // Assert: validator becomes invalid and the missing attribute is recorded
        assertFalse(validator.isValid(), "Validator should be invalid when the required 'ref' attribute is missing");
        assertTrue(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' should be reported as an invalid (missing) attribute");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_duplicateAttribute_isInvalid() {
        // Arrange: two attributes both named "ref"
        when(attributesMock.getLength()).thenReturn(2);
        // Both indices return the same attribute name
        when(attributesMock.getQName(anyInt())).thenReturn(JoranConstants.REF_ATTRIBUTE);
        // The value is present (the validator may still flag duplicate)
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // Act
        validator.validateRefAttribute();
        // Assert: duplicate is treated as an error
        assertFalse(validator.isValid(), "Validator should be invalid when duplicate 'ref' attributes are present");
        assertTrue(validator.isInvalidAttribute(JoranConstants.REF_ATTRIBUTE), "'ref' should be reported as invalid due to duplication");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_attributesNull_throwsNPE() {
        // Arrange: create validator with a null Attributes reference
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", null);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with null attributes should throw NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_tagNull_throwsNPE() {
        // Arrange: a proper Attributes stub but a null tag
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, null, attributesMock);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with a null tag should throw NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void validateRefAttribute_seicNull_throwsNPE() {
        // Arrange: valid attributes and tag, but a null SaxEventInterpretationContext
        when(attributesMock.getLength()).thenReturn(1);
        when(attributesMock.getQName(0)).thenReturn(JoranConstants.REF_ATTRIBUTE);
        when(attributesMock.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        PreconditionValidator validator = new PreconditionValidator(originMock, null, "appender", attributesMock);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::validateRefAttribute, "Calling validateRefAttribute with a null SaxEventInterpretationContext should throw NPE");
    }
}
