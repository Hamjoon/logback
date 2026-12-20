package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_handle_Test {

    // Mocks / collaborators
    @Mock
    private Context mockContext;

    @Mock
    private Model mockModel;

    // Objects under test
    private ModelInterpretationContext mic;

    private NOPModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed because we use @Mock fields)
        MockitoAnnotations.openMocks(this);
        // Real ModelInterpretationContext – it only needs a Context instance.
        mic = new ModelInterpretationContext(mockContext);
        // Instance of the class under test.
        handler = new NOPModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the handler did not interact with any of the mocks.
        verifyNoInteractions(mockContext, mockModel);
        // No other resources to clean up.
    }

    @Test
    void handle_shouldDoNothing_andNotThrow() {
        assertDoesNotThrow(() -> handler.handle(mic, mockModel), "NOPModelHandler.handle(...) should not throw any exception");
        // No further assertions are required because the method is a no‑op.
    }

    @Test
    void handle_withBothParametersNull_shouldNotThrow() {
        // Both arguments are null – the method body is empty, so no exception is expected.
        assertDoesNotThrow(() -> handler.handle(null, null), "Calling handle(null, null) must not throw");
    }

    @Test
    void handle_withNullInterpretationContext_shouldNotThrow() {
        // Only the interpretation context is null.
        assertDoesNotThrow(() -> handler.handle(null, mockModel), "Calling handle(null, model) must not throw");
    }

    @Test
    void handle_withNullModel_shouldNotThrow() {
        // Only the model argument is null.
        assertDoesNotThrow(() -> handler.handle(mic, null), "Calling handle(interpretationContext, null) must not throw");
    }

    @Test
    void handle_withValidParameters_hasNoSideEffects() {
        // When both parameters are non‑null, the method must not interact with them.
        assertDoesNotThrow(() -> handler.handle(mic, mockModel), "handle should not throw with valid arguments");
        // Verify that the mock model was never touched.
        verifyNoInteractions(mockModel);
        // The Context mock is verified in @AfterEach.
    }

    @Test
    void makeInstance_returnsNonNullHandler() {
        // The factory should create a usable NOPModelHandler instance.
        NOPModelHandler created = NOPModelHandler.makeInstance(mockContext, mic);
        assertNotNull(created, "makeInstance should return a non‑null NOPModelHandler");
        // The newly created handler must also be a no‑op – invoke handle to be sure it does nothing.
        assertDoesNotThrow(() -> created.handle(mic, mockModel), "Handler returned by makeInstance must not throw when handle is called");
    }
}
