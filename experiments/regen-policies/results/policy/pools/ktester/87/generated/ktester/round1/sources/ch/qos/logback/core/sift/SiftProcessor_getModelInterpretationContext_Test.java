package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftProcessor_getModelInterpretationContext_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    SiftProcessor<String> siftProcessor;

    /**
     * The Logback context associated with this processor.
     */
//     private final Context context;

    /**
     * May be {@code null}; holds the model‑interpretation context used during processing.
     */
//     private final ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The SiftProcessor constructor invokes mic.getContext(),
        // therefore we need to stub this call.
        when(mockMic.getContext()).thenReturn(mockContext);
        siftProcessor = new SiftProcessor<>(mockContext, mockMic);
    }

    /**
     * Returns the {@link ModelInterpretationContext} that was supplied at construction
     * time.  May be {@code null} if the processor was created with a {@code null} mic.
     *
     * @return the internal {@code ModelInterpretationContext} instance or {@code null}
     */
    public ModelInterpretationContext getModelInterpretationContext() {
        return mic;
    }

    /**
     * Returns the {@link Context} associated with this processor.
     *
     * @return the Logback {@code Context}
     */
    public Context getContext() {
        return context;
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