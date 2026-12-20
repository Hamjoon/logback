package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Test
    void makeInstance_returnsAppenderRefModelHandlerInstance() {
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull(handler, "The factory method should not return null");
        assertTrue(handler instanceof AppenderRefModelHandler, "The returned handler should be an instance of AppenderRefModelHandler");
    }

    @Test
    void makeInstance_returnsNewInstanceOnEachCall() {
        ModelHandlerBase first = AppenderRefModelHandler.makeInstance(mockContext, mockMic);
        ModelHandlerBase second = AppenderRefModelHandler.makeInstance(mockContext, mockMic);
        assertNotSame(first, second, "Each invocation should produce a distinct handler instance");
    }

    /* --------------------------------------------------------------------- *
     *  Normal (both arguments non‑null)                                    *
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_normal_returnsAppenderRefModelHandler() {
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull(handler, "Factory method must not return null for valid arguments");
        assertTrue(handler instanceof AppenderRefModelHandler, "Returned instance should be of type AppenderRefModelHandler");
    }

    /* --------------------------------------------------------------------- *
     *  Null Context (Context argument is null)                              *
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // According to Logback's typical contract, a null Context is not acceptable.
        // The constructor of AppenderRefModelHandler is expected to propagate a NPE.
        assertThrows(NullPointerException.class, () -> AppenderRefModelHandler.makeInstance(null, mockMic), "Passing a null Context should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Null ModelInterpretationContext (ic argument is null)                *
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_nullInterpretationContext_returnsAppenderRefModelHandler() {
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, null);
        assertNotNull(handler, "Factory method must not return null when ic is null");
        assertTrue(handler instanceof AppenderRefModelHandler, "Returned instance should still be of type AppenderRefModelHandler");
    }

    /* --------------------------------------------------------------------- *
     *  Both arguments null                                                   *
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_bothNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> AppenderRefModelHandler.makeInstance(null, null), "When both arguments are null, a NullPointerException is expected");
    }

    /* --------------------------------------------------------------------- *
     *  InterpretationContext is ignored (different ic values)               *
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_ignoresInterpretationContext() {
        ModelInterpretationContext anotherMic = mock(ModelInterpretationContext.class);
        ModelHandlerBase handler1 = AppenderRefModelHandler.makeInstance(mockContext, mockMic);
        ModelHandlerBase handler2 = AppenderRefModelHandler.makeInstance(mockContext, anotherMic);
        assertNotNull(handler1, "First handler must not be null");
        assertNotNull(handler2, "Second handler must not be null");
        assertTrue(handler1 instanceof AppenderRefModelHandler, "First handler should be of type AppenderRefModelHandler");
        assertTrue(handler2 instanceof AppenderRefModelHandler, "Second handler should be of type AppenderRefModelHandler");
        // The two handlers are independent objects; they do not share state.
        assertNotSame(handler1, handler2, "Handlers created with different ic values must be distinct");
    }
}
