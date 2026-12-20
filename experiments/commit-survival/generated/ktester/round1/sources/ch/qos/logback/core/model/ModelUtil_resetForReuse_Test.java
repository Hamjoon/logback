package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ModelUtil_resetForReuse_Test {

    /**
     * Mocked {@link Model} used in the non‑null test case.
     */
    @Mock
    Model mockModel;

    /**
     * Simple concrete implementation of {@link Model} that records whether
     * {@code resetForReuse()} has been called.
     *
     * <p>We extend {@link Model} (which is a class, not an interface) and
     * override {@code resetForReuse()} to flip an internal flag.  The rest of
     * the {@link Model} contract is irrelevant for these tests.</p>
     */
    private static class FlagModel extends Model {

        boolean resetCalled = false;

        @Override
        public void resetForReuse() {
            resetCalled = true;
        }
        // No other methods are required for the purpose of these tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that there are no unexpected interactions after each test.
        // This helps catch accidental calls that were not part of the test's expectations.
        verifyNoMoreInteractions(mockModel);
    }

    @Test
    @DisplayName("resetForReuse(null) should do nothing and not throw")
    void resetForReuse_withNullModel_doesNothing() {
        // When: the utility method is invoked with null
        assertDoesNotThrow(() -> ModelUtil.resetForReuse(null));
        // Then: nothing to verify – the method should simply return.
    }

    @Test
    @DisplayName("resetForReuse(non‑null) should delegate to model.resetForReuse()")
    void resetForReuse_withNonNullModel_delegatesCall() {
        // When: the utility method is invoked with the mock
        ModelUtil.resetForReuse(mockModel);
        // Then: verify that resetForReuse() was called exactly once on the model.
        verify(mockModel, times(1)).resetForReuse();
    }

    @Test
    @DisplayName("resetForReuse propagates RuntimeException from model")
    void resetForReuse_whenModelThrowsRuntimeException_propagates() {
        // Given: a mock that throws when resetForReuse() is called
        doThrow(new RuntimeException("model failure")).when(mockModel).resetForReuse();
        // When / Then: the exception is propagated unchanged
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ModelUtil.resetForReuse(mockModel));
        assertEquals("model failure", ex.getMessage());
        // Verify that the method was indeed invoked once before the exception.
        verify(mockModel, times(1)).resetForReuse();
    }

    @Test
    @DisplayName("resetForReuse on real model flips internal flag")
    void resetForReuse_withRealModel_flipsFlag() {
        // Given: a concrete model with a mutable flag
        FlagModel realModel = new FlagModel();
        assertFalse(realModel.resetCalled, "pre‑condition: flag must be false");
        // When: the utility method is invoked
        ModelUtil.resetForReuse(realModel);
        // Then: the flag should be true, proving the delegate was executed.
        assertTrue(realModel.resetCalled, "resetForReuse should have set the flag to true");
    }

    @Test
    @DisplayName("resetForReuse called twice invokes model twice")
    void resetForReuse_multipleCalls_invokesModelEachTime() {
        // When: call the utility twice with the same mock
        ModelUtil.resetForReuse(mockModel);
        ModelUtil.resetForReuse(mockModel);
        // Then: verify two separate invocations on the mock.
        verify(mockModel, times(2)).resetForReuse();
    }
}
