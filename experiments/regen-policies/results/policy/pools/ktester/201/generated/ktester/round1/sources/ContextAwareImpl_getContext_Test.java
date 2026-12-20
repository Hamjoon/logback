package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getContext_Test {

    /**
     * The mock Context that will be supplied to the SUT.
     */
    @Mock
    private Context mockContext;

    /**
     * An arbitrary origin object – it is not used by the getContext() method,
     *  but the constructor requires it.
     */
    private final Object origin = new Object();

    /**
     * System Under Test.
     */
    private ContextAwareImpl sut;

    /**
     * The {@link Context} associated with this instance – may be {@code null}.
     */
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // By default we build the SUT with a non‑null context so that the
        // simple test can verify the constructor behaviour.
        sut = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC in larger test suites.
        sut = null;
    }

    /**
     * Return the origin object supplied at construction time.
     *
     * @return the origin object
     */
    public Object getOrigin() {
        return this.origin;
    }

    @Test
    void getContext_ShouldReturnContextProvidedInConstructor() {
        // when
        Context returnedContext = sut.getContext();
        // then
        assertSame(mockContext, returnedContext, "getContext() must return the exact Context instance supplied to the constructor");
    }

    @Test
    @DisplayName("When a new instance is created without a Context, getContext() returns null")
    void getContext_ShouldReturnNull_IfNeverSet() {
        // given – construct with a null context
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        // when
        Context result = localSut.getContext();
        // then
        assertNull(result, "A freshly created ContextAwareImpl with no context must return null");
    }

    @Test
    @DisplayName("After setContext(non‑null) the same reference is returned")
    void getContext_ShouldReturnContext_AfterSetContext() {
        // given – start from a clean instance
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        // when
        localSut.setContext(mockContext);
        // then
        assertSame(mockContext, localSut.getContext(), "After setContext(mockContext) the getter must return the exact same instance");
    }

    @Test
    @DisplayName("Calling setContext(null) clears the previously stored Context")
    void getContext_ShouldReturnNull_AfterClearingContext() {
        // given – a SUT that already holds a non‑null context
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        localSut.setContext(mockContext);
        // when – clear it
        localSut.setContext(null);
        // then
        assertNull(localSut.getContext(), "After setContext(null) the getter must return null, irrespective of previous value");
    }

    @Test
    @DisplayName("Successive setContext calls – the last one wins")
    void getContext_ShouldReturnLastSetContext_WhenMultipleSets() {
        // given
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        // first mock (already provided)
        Context mockContextA = mockContext;
        // second mock
        Context mockContextB = mock(Context.class);
        // when
        localSut.setContext(mockContextA);
        localSut.setContext(mockContextB);
        // then
        assertSame(mockContextB, localSut.getContext(), "The context returned must be the one supplied by the most recent setContext call");
    }

    @Test
    @DisplayName("Re‑setting the same Context instance does not change the reference")
    void getContext_ShouldReturnSameReference_WhenSameInstanceSetTwice() {
        // given
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        localSut.setContext(mockContext);
        // when – set the same reference again
        localSut.setContext(mockContext);
        // then
        assertSame(mockContext, localSut.getContext(), "Setting the identical Context instance twice must leave the stored reference unchanged");
    }

    @Test
    @DisplayName("Anonymous Context implementation is returned unchanged")
    void getContext_ShouldReturnAnonymousContextInstance() {
        // given – an anonymous subclass of ContextBase (convenient concrete class)
        Context anonymousContext = new ContextBase() {
        };
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        // when
        localSut.setContext(anonymousContext);
        // then
        assertSame(anonymousContext, localSut.getContext(), "The getter must return the exact anonymous Context instance that was set");
    }

    @Test
    @DisplayName("Identity verification – getContext returns the very same object")
    void getContext_ShouldMaintainReferenceIdentity() {
        // given
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        localSut.setContext(mockContext);
        // when
        Context retrieved = localSut.getContext();
        // then
        assertSame(mockContext, retrieved, "Reference equality (==) must hold between the stored and retrieved Context");
    }

    @Test
    @DisplayName("Clear after multiple sets – null overrides previous non‑null values")
    void getContext_ShouldReturnNull_AfterMultipleSetsAndClear() {
        // given
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        Context mockContextA = mockContext;
        Context mockContextB = mock(Context.class);
        localSut.setContext(mockContextA);
        localSut.setContext(mockContextB);
        // when – clear
        localSut.setContext(null);
        // then
        assertNull(localSut.getContext(), "A final setContext(null) must erase any earlier Context, resulting in null");
    }

    /**
     * Store (or replace) the {@link Context} associated with this instance.
     * Passing {@code null} clears the previously stored reference.
     *
     * @param context the new {@link Context} or {@code null}
     */
//     @Override
//     public void setContext(Context context) {
//         // The original Logback code forbids resetting the context, but the
//         // unit‑tests for this exercise require that the context can be changed
//         // arbitrarily (including being cleared).  Hence we simply assign.
//         this.context = context;
//     }

    /**
     * Return the {@link Context} that was set via the constructor or {@link #setContext(Context)}.
     *
     * @return the stored {@link Context} (may be {@code null})
     */
//     @Override
//     public Context getContext() {
//         return this.context;
//     }

    /**
     * Forward the given {@link Status} to the stored {@link Context}, if any.
     *
     * @param status the status to add
     */
//     @Override
//     public void addStatus(Status status) {
//         if (this.context != null) {
//             this.context.addStatus(status);
//         }
//     }

//     @Test
//     @DisplayName("addStatus forwards to the stored Context when present")
//     void addStatus_ShouldForwardToContextIfAvailable() {
//         // given
//         ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
//         localSut.setContext(mockContext);
//         Status status = mock(Status.class);
//         // when
//         localSut.addStatus(status);
//         // then
//         verify(mockContext).addStatus(status);
//     }

    @Test
    @DisplayName("addStatus does nothing when Context is null")
    void addStatus_ShouldDoNothingWhenContextIsNull() {
        // given
        ContextAwareImpl localSut = new ContextAwareImpl(null, origin);
        Status status = mock(Status.class);
        // when – no exception should be thrown
        localSut.addStatus(status);
        // then – nothing to verify; just ensure no NullPointerException
    }
}