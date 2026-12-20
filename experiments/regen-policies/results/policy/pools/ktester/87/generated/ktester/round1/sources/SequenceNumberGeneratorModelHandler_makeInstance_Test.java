package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    @Test
    void makeInstance_returnsSequenceNumberGeneratorModelHandler() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The factory method should never return null");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "The returned handler should be an instance of SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextArgument() {
        // GIVEN
        // Pass a null ModelInterpretationContext – the method does not use it
        ModelInterpretationContext nullMic = null;
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, nullMic);
        // THEN
        assertNotNull(handler, "Even with a null ModelInterpretationContext the handler should be created");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "The returned handler should still be a SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SequenceNumberGeneratorModelHandler.makeInstance(nullContext, mic), "Passing a null Context should result in a NullPointerException");
    }

    @Test
    void newlyCreatedHandler_hasNullSequenceNumberGeneratorField() throws Exception {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handlerBase = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        assertTrue(handlerBase instanceof SequenceNumberGeneratorModelHandler, "Handler must be of the expected concrete type");
        SequenceNumberGeneratorModelHandler handler = (SequenceNumberGeneratorModelHandler) handlerBase;
        // THEN – use reflection to read the package‑private field
        Field seqGenField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        seqGenField.setAccessible(true);
        Object fieldValue = seqGenField.get(handler);
        assertNull(fieldValue, "The sequenceNumberGenerator field should be null immediately after construction");
    }
}
