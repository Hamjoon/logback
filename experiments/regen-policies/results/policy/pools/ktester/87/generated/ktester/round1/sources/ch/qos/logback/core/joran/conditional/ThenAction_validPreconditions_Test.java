package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThenAction_validPreconditions_Test {

    private ThenAction thenAction;

    private SaxEventInterpretationContext interpContext;

    private Attributes zeroAttributes;

    private Attributes nonZeroAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Instance under test
        thenAction = new ThenAction();
        // The interpretation context is not exercised by the method, so a simple mock suffices
        interpContext = mock(SaxEventInterpretationContext.class);
        // Mock Attributes – no stubbing required for the tests
        zeroAttributes = mock(Attributes.class);
        nonZeroAttributes = mock(Attributes.class);
    }

    @Test
    void validPreconditions_zeroAttributes_returnsTrue() {
        // Intercept construction of PreconditionValidator and stub its behaviour
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // For the zero‑attributes case we want the validator to consider the precondition valid
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = thenAction.validPreconditions(interpContext, "then", zeroAttributes);
            // Verify exactly one validator was created
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be constructed exactly once");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            // Ensure the validator was asked to validate the zero‑attributes rule
            verify(createdValidator).validateZeroAttributes();
            // Ensure the validator's isValid() result was consulted
            verify(createdValidator).isValid();
            assertTrue(result, "validPreconditions should return true when there are zero attributes");
        }
    }

    @Test
    void validPreconditions_nonZeroAttributes_returnsFalse() {
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Simulate a validation failure when attributes are present
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = thenAction.validPreconditions(interpContext, "then", nonZeroAttributes);
            // Verify exactly one validator was created
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be constructed exactly once");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            // Ensure the validator attempted the zero‑attributes check
            verify(createdValidator).validateZeroAttributes();
            // Ensure the validator's isValid() result was consulted
            verify(createdValidator).isValid();
            assertFalse(result, "validPreconditions should return false when attributes are not zero");
        }
    }
}
