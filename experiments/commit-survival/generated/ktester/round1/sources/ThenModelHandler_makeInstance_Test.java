package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_makeInstance_Test {

    @Mock
    Context // Mockito will provide a mock Context instance
    mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test.
        // It requires a real Context, but the constructor only stores the reference,
        // so the mock is sufficient.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void makeInstance_returnsThenModelHandlerInstance() {
        // GIVEN: a mock Context and a ModelInterpretationContext (already created in @BeforeEach)
        // WHEN: the static factory method is invoked
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mic);
        // THEN: a non‑null instance of ThenModelHandler is returned
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ThenModelHandler, "makeInstance should return an instance of ThenModelHandler");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextParameter() {
        // GIVEN: a different ModelInterpretationContext (null is also acceptable)
        ModelInterpretationContext anotherMic = null;
        // WHEN: the static factory method is invoked with a null MIC
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, anotherMic);
        // THEN: the method still returns a valid ThenModelHandler instance
        assertNotNull(handler, "Handler should be created even when MIC is null");
        assertTrue(handler instanceof ThenModelHandler, "Returned handler must be of type ThenModelHandler");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN: a null Context reference
        Context nullContext = null;
        // WHEN / THEN: invoking makeInstance with a null Context should throw NPE
        assertThrows(NullPointerException.class, () -> ThenModelHandler.makeInstance(nullContext, mic), "makeInstance should throw NullPointerException when Context is null");
    }

    /**
     * Case: both {@code Context} and {@code ModelInterpretationContext} are {@code null}.
     * Expected: {@link NullPointerException} (the null {@code Context} is checked before the
     * second argument is considered).
     */
    @Test
    void makeInstance_bothNull_throwsNullPointerException() {
        // GIVEN
        Context nullContext = null;
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ThenModelHandler.makeInstance(nullContext, nullMic), "makeInstance should throw NullPointerException when both arguments are null");
    }
}
