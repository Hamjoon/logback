package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_setContext_Test {

    private ContextAwareBase contextAware;

    @Mock
    private Context // injected by Mockito
    firstContext;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh instance for every test
        contextAware = new ContextAwareBase();
    }

    @Test
    @DisplayName("setContext assigns the context when it has not been set yet")
    void setContextWhenNullShouldAssign() {
        // given – contextAware is freshly created, firstContext is a mock
        // when
        contextAware.setContext(firstContext);
        // then
        assertSame(firstContext, contextAware.getContext(), "The context should be stored after the first call to setContext");
    }

    @Test
    @DisplayName("setContext with the same instance does not change state nor throw")
    void setContextWhenSameInstanceShouldBeIdempotent() {
        // given
        contextAware.setContext(firstContext);
        // when / then
        assertDoesNotThrow(() -> contextAware.setContext(firstContext), "Calling setContext with the same Context instance must not throw");
        assertSame(firstContext, contextAware.getContext(), "The stored context must remain unchanged");
    }

    @Test
    @DisplayName("setContext with a different instance throws IllegalStateException")
    void setContextWhenDifferentInstanceShouldThrow() {
        // given
        contextAware.setContext(firstContext);
        Context secondContext = mock(Context.class);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(secondContext), "Setting a different Context after one has already been set must fail");
        assertEquals("Context has been already set", ex.getMessage());
        // the original context must still be the one stored
        assertSame(firstContext, contextAware.getContext(), "The original context should remain unchanged after the exception");
    }

    @Test
    @DisplayName("setContext accepts null when internal context is null")
    void setContextWhenArgumentIsNullAndInternalIsNull_ShouldStoreNull() {
        // given – fresh instance, internal context == null
        // when
        assertDoesNotThrow(() -> contextAware.setContext(null), "Setting a null Context for the first time must not throw");
        // then
        assertNull(contextAware.getContext(), "After setting null the stored context should be null");
    }

    @Test
    @DisplayName("setContext throws when trying to replace a previously set null with a non‑null Context")
    void setContextWhenNullAlreadySetThenNonNull_ShouldThrow() {
        // given – first set null
        contextAware.setContext(null);
        Context nonNullContext = mock(Context.class);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(nonNullContext), "Replacing a previously stored null Context with a non‑null one must fail");
        assertEquals("Context has been already set", ex.getMessage());
        // the stored reference must still be null
        assertNull(contextAware.getContext(), "The original null context must remain unchanged after the exception");
    }

    @Test
    @DisplayName("setContext throws when trying to replace a non‑null Context with null")
    void setContextWhenNonNullAlreadySetThenNull_ShouldThrow() {
        // given – first set a non‑null Context
        Context initial = mock(Context.class);
        contextAware.setContext(initial);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(null), "Replacing a non‑null Context with null must fail");
        assertEquals("Context has been already set", ex.getMessage());
        // the original non‑null context must stay intact
        assertSame(initial, contextAware.getContext(), "The originally stored Context must remain unchanged after the exception");
    }

    @Test
    @DisplayName("setContext with a fresh non‑null Context works (baseline for null‑replacement tests)")
    void setContextInitialNonNullBaseline() {
        // given – a distinct mock Context
        Context baseline = mock(Context.class);
        // when
        assertDoesNotThrow(() -> contextAware.setContext(baseline), "Initial setting of a non‑null Context must not throw");
        // then
        assertSame(baseline, contextAware.getContext(), "The stored context should be the one supplied on the first call");
    }
}
