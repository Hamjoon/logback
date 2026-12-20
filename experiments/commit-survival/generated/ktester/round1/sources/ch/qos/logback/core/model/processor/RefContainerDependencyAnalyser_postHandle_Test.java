package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_postHandle_Test {

    // -----------------------------------------------------------------------
    private Context mockContext;

    private RefContainerDependencyAnalyser analyser;

    private Model mockModel;

    private Model mockPoppedModel;

    private ModelInterpretationContext mockMic;

    @BeforeEach
    void setupBeforeEach() {
        // Create mocks for all collaborators
        mockContext = mock(Context.class);
        mockModel = mock(Model.class);
        mockPoppedModel = mock(Model.class);
        mockMic = mock(ModelInterpretationContext.class);
        // Spy on the analyser so that we can verify protected addError calls
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, Object.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockContext, mockModel, mockPoppedModel, mockMic, analyser);
    }

    @Test
    void postHandle_whenPoppedModelEqualsGivenModel_thenNoErrorAdded() throws Exception {
        // GIVEN
        when(mockMic.popModel()).thenReturn(mockModel);
        // WHEN
        analyser.postHandle(mockMic, mockModel);
        // THEN
        // addError is defined in the superclass (ModelHandlerBase) and is protected.
        // Using a spy we can verify that it was never invoked.
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void postHandle_whenPoppedModelDiffersFromGivenModel_thenErrorAdded() throws Exception {
        // GIVEN
        when(mockMic.popModel()).thenReturn(mockPoppedModel);
        // WHEN
        analyser.postHandle(mockMic, mockModel);
        // THEN
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(analyser, times(1)).addError(captor.capture());
        String errorMessage = captor.getValue();
        assertNotNull(errorMessage, "Error message should not be null");
        assertTrue(errorMessage.contains("Popped model ["), "Error message should contain the phrase 'Popped model ['");
        assertTrue(errorMessage.contains("different than expected"), "Error message should indicate a mismatch");
        // The exact string representation of the mocked models is not important,
        // but they should appear in the message (toString of mocks is unique).
        assertTrue(errorMessage.contains(mockPoppedModel.toString()), "Error message should contain the popped model representation");
        assertTrue(errorMessage.contains(mockModel.toString()), "Error message should contain the expected model representation");
    }

    @Test
    void postHandle_whenPoppedModelIsNull_andModelIsNonNull_thenErrorAdded() throws Exception {
        // GIVEN
        when(mockMic.popModel()).thenReturn(null);
        // WHEN
        analyser.postHandle(mockMic, mockModel);
        // THEN
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(analyser, times(1)).addError(captor.capture());
        String msg = captor.getValue();
        assertTrue(msg.contains("Popped model [null]"));
        assertTrue(msg.contains(mockModel.toString()));
    }

    @Test
    void postHandle_whenPoppedModelIsNonNull_andModelIsNull_thenErrorAdded() throws Exception {
        // GIVEN
        when(mockMic.popModel()).thenReturn(mockPoppedModel);
        // WHEN
        analyser.postHandle(mockMic, null);
        // THEN
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(analyser, times(1)).addError(captor.capture());
        String msg = captor.getValue();
        assertTrue(msg.contains(mockPoppedModel.toString()));
        assertTrue(msg.contains("null"));
    }

    @Test
    void postHandle_whenBothPoppedAndSuppliedModelsAreNull_thenNoErrorAdded() throws Exception {
        // GIVEN
        when(mockMic.popModel()).thenReturn(null);
        // WHEN
        analyser.postHandle(mockMic, null);
        // THEN
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void postHandle_whenMicIsNull_thenNullPointerExceptionIsThrown() {
        // GIVEN
        Model anyModel = mock(Model.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.postHandle(null, anyModel));
    }

    @Test
    void postHandle_whenPopModelThrowsRuntimeException_thenItPropagates() {
        // GIVEN
        IllegalStateException ise = new IllegalStateException("pop failed");
        when(mockMic.popModel()).thenThrow(ise);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> analyser.postHandle(mockMic, mockModel));
        assertSame(ise, thrown);
    }

    @Test
    void postHandle_whenAddErrorThrows_thenExceptionPropagates() {
        // GIVEN: a subclass that deliberately throws from addError
        RefContainerDependencyAnalyser throwingAnalyser = new RefContainerDependencyAnalyser(mockContext, Object.class) {

            @Override
            public void addError(String msg) {
                // <-- changed to public to match supertype
                throw new RuntimeException("addError failed");
            }
        };
        // spy is not needed – we want the overridden behaviour
        // ensure inequality
        when(mockMic.popModel()).thenReturn(mockPoppedModel);
        // Ensure the models are different (they are different mocks)
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingAnalyser.postHandle(mockMic, mockModel));
        assertEquals("addError failed", ex.getMessage());
    }
}
