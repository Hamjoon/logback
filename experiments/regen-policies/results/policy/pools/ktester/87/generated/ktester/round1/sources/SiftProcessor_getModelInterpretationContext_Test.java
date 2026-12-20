package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftProcessor_getModelInterpretationContext_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    SiftProcessor<String> siftProcessor;

    @BeforeEach
    void setupBeforeEach() {
        // The SiftProcessor constructor invokes mic.getContext(),
        // therefore we need to stub this call.
        when(mockMic.getContext()).thenReturn(mockContext);
        siftProcessor = new SiftProcessor<>(mockContext, mockMic);
    }

    @Test
    void getModelInterpretationContext_returnsProvidedMic() {
        // When
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // Then
        assertSame(mockMic, result, "The returned ModelInterpretationContext should be the same instance supplied to the constructor");
    }

    /**
     * Verify that if the {@code mic} field is left uninitialised (i.e. {@code null}),
     * {@code getModelInterpretationContext()} correctly returns {@code null}.
     *
     * <p>This test creates its own {@link SiftProcessor} instance with a {@code null}
     * {@code mic} argument, bypassing the default {@code @BeforeEach} initialisation.</p>
     */
    @Test
    void getModelInterpretationContext_returnsNullWhenMicNotInitialized() {
        // Arrange: create a processor with a null ModelInterpretationContext
        SiftProcessor<String> processorWithNullMic = new SiftProcessor<>(mockContext, null);
        // When
        ModelInterpretationContext result = processorWithNullMic.getModelInterpretationContext();
        // Then
        assertNull(result, "When the internal mic field is null, getModelInterpretationContext() should return null");
    }
}
