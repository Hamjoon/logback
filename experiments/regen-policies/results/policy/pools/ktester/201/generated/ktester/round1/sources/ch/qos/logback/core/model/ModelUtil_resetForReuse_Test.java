package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ModelUtil_resetForReuse_Test {

    /**
     * Mocked Model used in the non‑null test case.
     */
    @Mock
    Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid interaction bleed‑through.
        reset(model);
    }

    @Test
    void whenModelIsNull_thenMethodReturnsSilently() {
        // given – a null reference
        Model nullModel = null;
        // when – invoke the utility method
        ModelUtil.resetForReuse(nullModel);
        // then – the call completes without exception; nothing to verify on a null reference
        // (JUnit will automatically fail the test if an unexpected exception propagates)
    }

    @Test
    void whenModelIsNotNull_thenResetForReuseIsInvoked() {
        // given – a mocked Model (already injected by @Mock)
        // when
        ModelUtil.resetForReuse(model);
        // then – verify that the Model's resetForReuse() method was called exactly once
        verify(model, times(1)).resetForReuse();
        // Ensure no other interactions happened
        verifyNoMoreInteractions(model);
    }
}