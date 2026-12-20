package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_makeInstance_Test{

    @Mock
    Context mockContext; // mock for the Context dependency

    // No static resources are required for this test class
    @BeforeAll
    static void setupBeforeAll() {
        // nothing to do
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mock automatically; nothing else needed
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing to clean up
    }

    @Test
    void makeInstance_returnsHandlerWithProvidedContext() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // WHEN
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mic);

        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof NOPSiftModelHandler,
                "Returned object should be an instance of NOPSiftModelHandler");
        // ModelHandlerBase (superclass) ultimately extends ContextAwareBase which provides getContext()
        assertSame(mockContext, handler.getContext(),
                "The handler's context should be the same instance that was passed to makeInstance");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextArgument() {
        // GIVEN
        // Pass null for the ModelInterpretationContext – the method does not use it
        ModelInterpretationContext mic = null;

        // WHEN
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mic);

        // THEN
        assertNotNull(handler, "makeInstance should still create a handler when ModelInterpretationContext is null");
        assertSame(mockContext, handler.getContext(),
                "Even when ModelInterpretationContext is null, the handler's context must be the provided Context");
    }
}