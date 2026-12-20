package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_setContext_Test {

    private ContextAwareBase contextAwareBase;

    @Mock
    private Context firstContext;

    @Mock
    private Context secondContext;

    /**
     * Helper class that extends {@link ContextBase} and overrides {@code equals}
     * so that two distinct instances with the same {@code id} are considered equal.
     */
    private static final class EqualContext extends ContextBase {

        private final String id;

        EqualContext(String id) {
            this.id = id;
            // just to give the context a name; not required for the test
            setName(id);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof EqualContext))
                return false;
            EqualContext that = (EqualContext) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; declaredOrigin will be set to "this"
        contextAwareBase = new ContextAwareBase();
    }

    @Test
    void setContext_whenContextIsNull_assignsContext() {
        // given – contextAwareBase is freshly created (its internal context is null)
        // when
        contextAwareBase.setContext(firstContext);
        // then
        assertSame(firstContext, contextAwareBase.getContext(), "The context should be stored after the first setContext call");
    }

    @Test
    void setContext_whenSameContextIsProvided_twice_isIdempotent() {
        // given
        contextAwareBase.setContext(firstContext);
        // when / then – calling again with the same instance must not throw
        assertDoesNotThrow(() -> contextAwareBase.setContext(firstContext), "Setting the same context again should be a no‑op");
        // and the stored context must still be the original one
        assertSame(firstContext, contextAwareBase.getContext(), "The stored context must remain unchanged after re‑setting the same instance");
    }

    @Test
    void setContext_whenDifferentContextIsProvidedAfterInitialSet_throwsIllegalStateException() {
        // given
        contextAwareBase.setContext(firstContext);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareBase.setContext(secondContext), "Setting a different Context after one has already been set must fail");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message should match the contract");
    }

    @Test
    void setContext_whenNullIsProvided_andInternalContextIsNull_assignsNull() {
        // given – a freshly created instance (internal context == null)
        // when
        contextAwareBase.setContext(null);
        // then – no exception and the stored context is null
        assertNull(contextAwareBase.getContext(), "Calling setContext(null) on a fresh instance should store null without throwing");
    }

    @Test
    void setContext_whenDifferentButEqualContextIsProvided_throwsIllegalStateException() {
        // given – two different objects that are equal according to equals()
        Context equalContext1 = new EqualContext("shared-id");
        Context equalContext2 = new EqualContext("shared-id");
        // first assignment should succeed
        contextAwareBase.setContext(equalContext1);
        assertSame(equalContext1, contextAwareBase.getContext(), "Initial context should be stored correctly");
        // when / then – a second assignment with a *different* instance (even though equals() == true)
        // must still fail because the implementation uses reference identity.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareBase.setContext(equalContext2), "Setting a different instance that is equal should still raise IllegalStateException");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message must match the contract");
    }
}
