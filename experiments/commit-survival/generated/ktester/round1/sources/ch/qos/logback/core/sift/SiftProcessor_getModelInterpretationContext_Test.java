package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;

@ExtendWith(MockitoExtension.class)
class SiftProcessor_getModelInterpretationContext_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context // dependency for ModelInterpretationContext
    mockContext;

    // the MIC we will pass to the SiftProcessor
    ModelInterpretationContext mic;

    // the class under test (generic type is irrelevant)
    SiftProcessor<String> siftProcessor;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ModelInterpretationContext using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the SiftProcessor with the mocked Context and the MIC.
        // The constructor exists in the superclass (DefaultProcessor) and stores the MIC.
        siftProcessor = new SiftProcessor<>(mockContext, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern tidy.
        siftProcessor = null;
        mic = null;
    }

    // -------------------------------------------------------------------------
    @Test
    void getModelInterpretationContext_returnsTheMicProvidedInConstructor() {
        // GIVEN – the SiftProcessor has been constructed in @BeforeEach with a known MIC
        // WHEN
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // THEN
        assertNotNull(result, "The returned ModelInterpretationContext should not be null");
        assertSame(mic, result, "The returned ModelInterpretationContext must be the same instance supplied to the constructor");
    }

    /**
     * When the inherited {@code mic} field has not been initialised (i.e. is {@code null}),
     * the getter must return {@code null}.
     *
     * The field is set to {@code null} via reflection after construction because the
     * default constructor of {@code SiftProcessor} (inherited from {@code DefaultProcessor})
     * always stores a MIC.
     */
    @Test
    void getModelInterpretationContext_returnsNullWhenMicIsNotInitialised() throws Exception {
        // GIVEN – force the protected 'mic' field of the superclass to null
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(siftProcessor, null);
        // WHEN
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // THEN
        assertNull(result, "When the internal MIC is null, the getter should return null");
    }

    /**
     * After the processor has been created, we replace the internal {@code mic}
     * with a mock instance. The getter must return exactly that mock.
     */
    @Test
    void getModelInterpretationContext_returnsMicSetViaReflection() throws Exception {
        // GIVEN – a mock ModelInterpretationContext that we inject into the processor
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(siftProcessor, mockMic);
        // WHEN
        ModelInterpretationContext result = siftProcessor.getModelInterpretationContext();
        // THEN
        assertNotNull(result, "The getter should return the injected mock MIC");
        assertSame(mockMic, result, "The returned ModelInterpretationContext must be the exact instance that was set via reflection");
    }
}