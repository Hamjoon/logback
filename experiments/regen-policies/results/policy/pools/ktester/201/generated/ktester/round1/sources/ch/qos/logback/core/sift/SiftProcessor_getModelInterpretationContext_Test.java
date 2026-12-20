package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;

@ExtendWith(MockitoExtension.class)
class SiftProcessor_getModelInterpretationContext_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    private SiftProcessor<Object> siftProcessor;

    @BeforeEach
    void setupBeforeEach() {
        // The SiftProcessor constructor (Context, ModelInterpretationContext) stores the
        // supplied mic. The mic is expected to call getContext() during construction,
        // therefore we stub that interaction.
        when(mockMic.getContext()).thenReturn(mockContext);
        siftProcessor = new SiftProcessor<>(mockContext, mockMic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mocks to keep each test isolated
        reset(mockContext, mockMic);
    }

    /**
     * Returns the {@link ModelInterpretationContext} that was supplied to the
     * constructor (or {@code null} if none was supplied).
     *
     * @return the stored mic or {@code null}
     */
//     public ModelInterpretationContext getModelInterpretationContext() {
//         return this.mic;
//     }

    @Test
    void getModelInterpretationContext_returnsTheProvidedMic() {
        // when
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // then
        assertSame(mockMic, result, "The returned ModelInterpretationContext should be the same instance supplied to the constructor");
    }

    /**
     * Group: Default state (mic is null)
     *
     * Creates a processor whose internal {@code mic} field is {@code null}
     * (either by passing {@code null} to the constructor or by clearing the field
     * via reflection) and asserts that the getter returns {@code null}.
     */
    @Test
    void getModelInterpretationContext_returnsNullWhenMicNotInitialized() throws Exception {
        // Arrange: build a processor with a null mic.
        SiftProcessor<Object> processorWithNullMic = new SiftProcessor<>(mockContext, null);
        // Act
        ModelInterpretationContext result = processorWithNullMic.getModelInterpretationContext();
        // Assert
        assertNull(result, "When the internal ModelInterpretationContext (mic) is not set, getModelInterpretationContext() should return null");
    }

    /**
     * Additional safety net: ensure that even if the processor is constructed
     * with a non‑null mic, we can replace it with {@code null} via reflection
     * and the getter reflects the change.
     *
     * This demonstrates the use of reflection for accessing the inherited
     * {@code mic} field without exposing a public setter.
     */
    @Test
    void getModelInterpretationContext_reflectionCanNullifyMic() throws Exception {
        // Arrange: start from the processor created in @BeforeEach (mic is non‑null)
        // Use reflection to set the protected field 'mic' in the superclass to null.
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(siftProcessor, null);
        // Act
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // Assert
        assertNull(result, "After nullifying the internal mic field via reflection, getModelInterpretationContext() must return null");
    }
}