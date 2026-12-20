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
class RefContainerDependencyAnalyser_handle_Test {

    // collaborators
    @Mock
    Context mockContext;

    // objects under test
    RefContainerDependencyAnalyser analyser;

    // test data
    Model mockModel;

    ModelInterpretationContext micSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real MIC and spy on it – this gives us a real object with the ability
        // to verify method calls and to stub exceptions for particular arguments.
        ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
        micSpy = spy(realMic);
        // Mock a Model – the implementation details are not important for the handle() method.
        mockModel = mock(Model.class);
        // Initialise the analyser with the mock Context and the Model class we are interested in.
        analyser = new RefContainerDependencyAnalyser(mockContext, Model.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockModel);
    }

    @Test
    void handle_ShouldPushModelOntoMic() throws ModelHandlerException {
        // WHEN
        analyser.handle(micSpy, mockModel);
        // THEN
        // Verify that ModelInterpretationContext.pushModel was invoked exactly once with the supplied model
        verify(micSpy, times(1)).pushModel(mockModel);
    }

    /**
     * Group: handle_nullMic
     * When the {@code ModelInterpretationContext} argument is {@code null},
     * a {@link NullPointerException} should be thrown because the method attempts
     * to call {@code pushModel} on a null reference.
     */
    @Test
    void handle_NullMic_ThrowsNullPointerException() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.handle(nullMic, mockModel), "Expected NullPointerException when mic is null");
    }

    /**
     * Group: handle_nullModel
     * If the {@code Model} argument is {@code null}, the underlying MIC will receive a
     * {@code null} value. Most implementations of {@code pushModel} reject null and throw
     * {@link NullPointerException}. We stub the spy to throw NPE for a null argument
     * to emulate this behaviour.
     */
    @Test
    void handle_NullModel_PropagatesNullPointerException() throws ModelHandlerException {
        // GIVEN: configure the spy to throw NPE when pushModel(null) is called
        doThrow(new NullPointerException("model is null")).when(micSpy).pushModel(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.handle(micSpy, null), "Expected NullPointerException when model is null");
    }

    /**
     * Group: handle_micThrowsModelHandlerException
     * Simulates a MIC that throws a checked {@link ModelHandlerException} during
     * {@code pushModel}. The analyser does not catch this exception, so it should
     * propagate unchanged.
     */
    @Test
    void handle_MicThrowsModelHandlerException_PropagatesException() throws ModelHandlerException {
        // GIVEN: stub pushModel to throw ModelHandlerException
        ModelHandlerException mhe = new ModelHandlerException(new Exception("simulated failure"));
        doThrow(mhe).when(micSpy).pushModel(any(Model.class));
        // WHEN / THEN
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> analyser.handle(micSpy, mockModel), "Expected ModelHandlerException to propagate");
        assertSame(mhe, thrown, "The same exception instance should be propagated");
    }

    /**
     * Group: handle_micThrowsRuntimeException
     * Simulates a MIC that throws an unchecked {@link RuntimeException} during
     * {@code pushModel}. The analyser should let the exception bubble up unchanged.
     */
    @Test
    void handle_MicThrowsRuntimeException_PropagatesRuntimeException() throws ModelHandlerException {
        // GIVEN: stub pushModel to throw RuntimeException
        RuntimeException rte = new RuntimeException("runtime failure");
        doThrow(rte).when(micSpy).pushModel(any(Model.class));
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> analyser.handle(micSpy, mockModel), "Expected RuntimeException to propagate");
        assertSame(rte, thrown, "The same RuntimeException instance should be propagated");
    }
}
