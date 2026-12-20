package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelUtil_resetForReuse_Test {

    // Mock instance used for the non‑null test case
    @Mock
    Model mockModel;

    /**
     * Mock that throws {@link IllegalStateException} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingException;

    /**
     * Mock that throws {@link NullPointerException} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingNullPointerException;

    /**
     * Mock that throws {@link IllegalArgumentException} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingIllegalArgumentException;

    /**
     * Mock that throws a user‑defined {@link CustomRuntimeException} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingCustomRuntimeException;

    /**
     * Mock that throws {@link AssertionError} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingAssertionError;

    /**
     * Mock that throws {@link OutOfMemoryError} when resetForReuse() is called.
     */
    @Mock
    Model mockModelThrowingOutOfMemoryError;

    /**
     * Simple concrete implementation of {@link Model} that records whether
     * {@code resetForReuse()} has been invoked.
     */
    private static class SimpleModel extends Model {

        boolean resetFlag = false;

        @Override
        public void resetForReuse() {
            resetFlag = true;
        }
    }

    /**
     * User‑defined runtime exception for testing propagation of custom exceptions.
     */
    private static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure exception‑throwing mocks before each test.
        // This ensures each test starts with a fresh stubbed behaviour.
        doThrow(new IllegalStateException("mock exception")).when(mockModelThrowingException).resetForReuse();
        doThrow(new NullPointerException("NPE from model")).when(mockModelThrowingNullPointerException).resetForReuse();
        doThrow(new IllegalArgumentException("IAE from model")).when(mockModelThrowingIllegalArgumentException).resetForReuse();
        doThrow(new CustomRuntimeException("custom runtime")).when(mockModelThrowingCustomRuntimeException).resetForReuse();
        doThrow(new AssertionError("assertion error from model")).when(mockModelThrowingAssertionError).resetForReuse();
        doThrow(new OutOfMemoryError("OOM error from model")).when(mockModelThrowingOutOfMemoryError).resetForReuse();
    }

    @AfterEach
    void teardownAfterEach() {
        // Defensive reset of all mocks – prevents interaction bleed‑over.
        reset(mockModel, mockModelThrowingException, mockModelThrowingNullPointerException, mockModelThrowingIllegalArgumentException, mockModelThrowingCustomRuntimeException, mockModelThrowingAssertionError, mockModelThrowingOutOfMemoryError);
    }

    private static Stream<Arguments> runtimeExceptionProvider() {
        // Create fresh mocks for each argument to avoid cross‑test interference.
        Model npeMock = mock(Model.class);
        doThrow(new NullPointerException("NPE from model")).when(npeMock).resetForReuse();
        Model iaeMock = mock(Model.class);
        doThrow(new IllegalArgumentException("IAE from model")).when(iaeMock).resetForReuse();
        Model customMock = mock(Model.class);
        doThrow(new CustomRuntimeException("custom runtime")).when(customMock).resetForReuse();
        return Stream.of(Arguments.of(new NullPointerException("NPE from model"), npeMock), Arguments.of(new IllegalArgumentException("IAE from model"), iaeMock), Arguments.of(new CustomRuntimeException("custom runtime"), customMock));
    }

    private static Stream<Arguments> errorProvider() {
        Model assertionErrorMock = mock(Model.class);
        doThrow(new AssertionError("assertion error from model")).when(assertionErrorMock).resetForReuse();
        Model oomErrorMock = mock(Model.class);
        doThrow(new OutOfMemoryError("OOM error from model")).when(oomErrorMock).resetForReuse();
        return Stream.of(Arguments.of(new AssertionError("assertion error from model"), assertionErrorMock), Arguments.of(new OutOfMemoryError("OOM error from model"), oomErrorMock));
    }

    @Test
    void resetForReuse_givenNullModel_shouldDoNothing() {
        // given
        Model nullModel = null;
        // when / then
        // The method should simply return without throwing any exception.
        assertDoesNotThrow(() -> ModelUtil.resetForReuse(nullModel));
    }

    @Test
    void resetForReuse_givenNonNullModel_shouldInvokeResetForReuse() {
        // given
        // mockModel is already injected by Mockito
        // when
        ModelUtil.resetForReuse(mockModel);
        // then
        // Verify that the model's resetForReuse method was called exactly once.
        verify(mockModel, times(1)).resetForReuse();
        // Ensure no other interactions occurred.
        verifyNoMoreInteractions(mockModel);
    }

    @Test
    void resetForReuse_whenModelThrowsIllegalStateException_propagatesException() {
        // given: mockModelThrowingException is configured to throw IllegalStateException
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ModelUtil.resetForReuse(mockModelThrowingException));
        assertEquals("mock exception", ex.getMessage());
        // Verify that the method was indeed called on the mock.
        verify(mockModelThrowingException, times(1)).resetForReuse();
    }

    @ParameterizedTest(name = "[{index}] Model throws {0}")
    @MethodSource("runtimeExceptionProvider")
    void resetForReuse_whenModelThrowsRuntimeException_propagates(RuntimeException exception, Model offendingMock) {
        // when / then
        RuntimeException thrown = assertThrows(exception.getClass(), () -> ModelUtil.resetForReuse(offendingMock));
        assertEquals(exception.getMessage(), thrown.getMessage());
        verify(offendingMock, times(1)).resetForReuse();
    }

    @ParameterizedTest(name = "[{index}] Model throws {0}")
    @MethodSource("errorProvider")
    void resetForReuse_whenModelThrowsError_propagates(Error error, Model offendingMock) {
        // when / then
        Error thrown = assertThrows(error.getClass(), () -> ModelUtil.resetForReuse(offendingMock));
        assertEquals(error.getMessage(), thrown.getMessage());
        verify(offendingMock, times(1)).resetForReuse();
    }

    @Test
    void resetForReuse_withConcreteModel_changesState() {
        // given
        SimpleModel simpleModel = new SimpleModel();
        assertFalse(simpleModel.resetFlag, "Pre‑condition: reset flag must be false");
        // when
        ModelUtil.resetForReuse(simpleModel);
        // then
        assertTrue(simpleModel.resetFlag, "resetForReuse should set the internal flag to true");
    }
}
