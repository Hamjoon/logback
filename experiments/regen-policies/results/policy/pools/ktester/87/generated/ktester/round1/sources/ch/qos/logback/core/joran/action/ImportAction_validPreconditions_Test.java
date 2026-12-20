package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class ImportAction_validPreconditions_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    SaxEventInterpretationContext interpretationContext;

    ImportAction importAction;

    //     @BeforeEach
    void setupBeforeEach() {
        // Build a real SaxEventInterpretationContext using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // ImportAction has a no‑arg constructor (inherited from BaseModelAction).
        importAction = new ImportAction();
    }

    @ParameterizedTest
    @CsvSource({ "true", "false" })
    void validPreconditions_returnsValidatorResult(boolean validatorResult) {
        // Arrange: mock the construction of PreconditionValidator.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(validatorResult);
        })) {
            // Act
            boolean result = importAction.validPreconditions(interpretationContext, "import", mockAttributes);
            // Assert: the method should return exactly what the validator reports.
            assertEquals(validatorResult, result, "validPreconditions should return the same value as PreconditionValidator.isValid()");
            // Verify that a validator instance was created exactly once.
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed per call");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            // Verify that validateClassAttribute() and isValid() were invoked.
            verify(createdValidator).validateClassAttribute();
            verify(createdValidator).isValid();
        }
    }
}
