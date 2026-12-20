package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConversionRuleAction_finish_Test {

    /**
     * Instance under test.
     */
    private ConversionRuleAction action;

    /**
     * Mocked interpretation context required by the {@code finish} method.
     */
    @Mock
    private SaxEventInterpretationContext mockContext;

    /**
     * Holds the {@code AutoCloseable} returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh instance of the class under test before each test.
        action = new ConversionRuleAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        // Nullify fields to help GC and avoid accidental reuse.
        action = null;
        mockContext = null;
    }

    @Test
    @DisplayName("finish() executes without throwing and does not change inError flag")
    void testFinishDoesNotThrowAndPreservesState() {
        // Given: a fresh ConversionRuleAction (inError defaults to false)
        assertFalse(action.inError, "Pre‑condition: inError should be false before calling finish()");
        // When: finish is invoked with a mocked context
        assertDoesNotThrow(() -> action.finish(mockContext), "finish() should not throw any exception even when the context is a mock");
        // Then: the observable state remains unchanged
        assertFalse(action.inError, "finish() must not modify the inError flag");
    }

    /**
     * Verify that {@code finish()} does not throw and does not modify the {@code inError}
     * flag when the flag starts as {@code false}.
     */
    @Test
    @DisplayName("finish() executes without throwing and does not change inError flag (initial false)")
    void testFinishDoesNotThrowAndPreservesStateWhenFalse() {
        // Given: a fresh ConversionRuleAction (inError defaults to false)
        assertFalse(action.inError, "Pre‑condition: inError should be false before calling finish()");
        // When: finish is invoked with a mocked context
        assertDoesNotThrow(() -> action.finish(mockContext), "finish() should not throw any exception even when the context is a mock");
        // Then: the observable state remains unchanged
        assertFalse(action.inError, "finish() must not modify the inError flag");
    }

    /**
     * Verify that {@code finish()} does not alter the {@code inError} flag when it is
     * already {@code true}. This ensures the method does not unintentionally reset state.
     */
    @Test
    @DisplayName("finish() preserves inError flag when it is true")
    void testFinishPreservesStateWhenTrue() {
        // Given: manually set inError to true
        action.inError = true;
        assertTrue(action.inError, "Pre‑condition: inError should be true before calling finish()");
        // When: finish is invoked
        assertDoesNotThrow(() -> action.finish(mockContext), "finish() should not throw even when inError is true");
        // Then: the flag stays true
        assertTrue(action.inError, "finish() must not change the inError flag when it is true");
    }

    /**
     * The method signature accepts a {@link SaxEventInterpretationContext}. The current
     * implementation does not use the argument, therefore passing {@code null} must also
     * succeed without throwing an exception.
     */
    @Test
    @DisplayName("finish() accepts a null context without throwing")
    void testFinishAcceptsNullContext() {
        // When/Then: calling finish with null should not throw
        assertDoesNotThrow(() -> action.finish(null), "finish() should tolerate a null SaxEventInterpretationContext");
    }

    /**
     * Parameterized version that checks the preservation of the {@code inError} flag
     * for both possible initial values (false and true). This reduces duplication and
     * demonstrates the method's idempotent behaviour.
     */
    @ParameterizedTest(name = "finish() preserves inError={0}")
    @ValueSource(booleans = { false, true })
    @DisplayName("finish() preserves inError flag for both boolean values")
    void testFinishPreservesInErrorFlagParameterized(boolean initialInError) {
        // Given: set the flag to the supplied initial value
        action.inError = initialInError;
        assertEquals(initialInError, action.inError, "Pre‑condition: inError should match the parameter value before calling finish()");
        // When: invoke finish with a mock context
        assertDoesNotThrow(() -> action.finish(mockContext));
        // Then: the flag must remain unchanged
        assertEquals(initialInError, action.inError, "finish() must not modify the inError flag regardless of its initial value");
    }
}
