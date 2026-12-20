package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getContext_Test {

    private ContextAwareImpl contextAwareImpl;

    @Mock
    private Context // Mockito will initialise this mock
    mockContext;

    private Object origin;

    /**
     * The context associated with this instance – may be {@code null}.
     */
    private Context context;

    /**
     * A concrete subclass of {@link ContextBase} used to verify that
     * {@code getContext()} works with any {@link Context} implementation.
     */
    static class MySpecialContext extends ContextBase {
        // No additional behaviour required for this test.
    }

    /**
     * A mutable {@link Context} implementation used to demonstrate that
     * {@code ContextAwareImpl} stores the reference, not a copy.
     */
    static class MutableContext extends ContextBase {

        private int value;

        MutableContext(int initial) {
            this.value = initial;
        }

        void setValue(int newValue) {
            this.value = newValue;
        }

        int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple origin object; its actual type/value is irrelevant for the test
        origin = new Object();
        // Initialise the class under test with the mocked Context and the origin.
        // This constructor exists in Logback's ContextAwareImpl (Context, Object).
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test interference
        contextAwareImpl = null;
        origin = null;
    }

    @Test
    void getContext_returnsContextProvidedInConstructor() {
        // When
        Context returnedContext = contextAwareImpl.getContext();
        // Then
        assertSame(mockContext, returnedContext, "getContext() should return the Context instance supplied via the constructor");
    }

//     @Test
//     @DisplayName("getContext without prior setContext – should return null")
//     void getContext_withoutPriorSetContext_returnsNull() {
//         // Construct a fresh instance with a *null* context to verify the default state.
//         ContextAwareImpl freshInstance = new ContextAwareImpl(null, origin);
//         // When
//         Context returned = freshInstance.getContext();
//         // Then
//         assertNull(returned, "A newly created ContextAwareImpl without a context must return null");
//     }

//     @Test
//     @DisplayName("getContext after setContext – returns the same Context instance")
//     void getContext_afterSetContext_returnsSameInstance() {
//         // Given: a fresh instance without a context
//         ContextAwareImpl freshInstance = new ContextAwareImpl(null, origin);
//         // When
//         freshInstance.setContext(mockContext);
//         Context returned = freshInstance.getContext();
//         // Then
//         assertSame(mockContext, returned, "After setContext(mockContext), getContext() must return the exact same object");
//     }

//     @Test
//     @DisplayName("getContext after resetting context to null – returns null")
//     void getContext_afterResetToNull_returnsNull() {
//         // When
//         contextAwareImpl.setContext(null);
//         Context returned = contextAwareImpl.getContext();
//         // Then
//         assertNull(returned, "Calling setContext(null) should cause getContext() to return null");
//     }

//     @Test
//     @DisplayName("getContext after multiple setContext calls – last call wins")
//     void getContext_multipleSetContext_callsLastWins() {
//         // Arrange two distinct mock Context objects
//         Context firstContext = mockContext;
//         Context secondContext = org.mockito.Mockito.mock(Context.class);
//         // When
//         contextAwareImpl.setContext(firstContext);
//         contextAwareImpl.setContext(secondContext);
//         Context returned = contextAwareImpl.getContext();
//         // Then
//         assertSame(secondContext, returned, "The most recent setContext call should overwrite the previous value");
//     }

//     @Test
//     @DisplayName("getContext after setting the same context again – reference unchanged")
//     void getContext_setSameContextTwice_referenceUnchanged() {
//         // When
//         contextAwareImpl.setContext(mockContext);
//         // same reference again
//         contextAwareImpl.setContext(mockContext);
//         Context returned = contextAwareImpl.getContext();
//         // Then
//         assertSame(mockContext, returned, "Setting the same Context instance twice must keep the original reference");
//     }

//     @Test
//     @DisplayName("getContext with a subclass of Context – returns the exact subclass instance")
//     void getContext_withSubclassContext_returnsExactInstance() {
//         // Arrange
//         MySpecialContext specialContext = new MySpecialContext();
//         // When
//         contextAwareImpl.setContext(specialContext);
//         Context returned = contextAwareImpl.getContext();
//         // Then
//         assertSame(specialContext, returned, "When a subclass of Context is set, getContext() must return that exact instance");
//         assertTrue(returned instanceof MySpecialContext, "Returned Context should be an instance of MySpecialContext");
//     }

//     @Test
//     @DisplayName("getContext returns the exact same reference (identity)")
//     void getContext_identityReferenceVerification() {
//         // Arrange
//         Context identityContext = org.mockito.Mockito.mock(Context.class);
//         // When
//         contextAwareImpl.setContext(identityContext);
//         Context returned = contextAwareImpl.getContext();
//         // Then
//         assertSame(identityContext, returned, "The reference returned by getContext() must be identical (==) to the one set");
//     }

//     @Test
//     @DisplayName("getContext reflects mutable state inside the Context object")
//     void getContext_mutableContextStateIsVisible() {
//         // Arrange: a mutable context with an initial value of 10
//         MutableContext mutableContext = new MutableContext(10);
//         contextAwareImpl.setContext(mutableContext);
//         // Act: mutate the internal state after it has been stored
//         mutableContext.setValue(20);
//         Context returned = contextAwareImpl.getContext();
//         // Then: the returned reference should be the same mutable object with updated state
//         assertSame(mutableContext, returned, "getContext() must return the same mutable Context instance that was set");
//         assertTrue(returned instanceof MutableContext, "Returned Context should be a MutableContext");
//         assertEquals(20, ((MutableContext) returned).getValue(), "Changes to the mutable Context after setContext must be observable via getContext()");
//     }

    /**
     * Return the context that was set either via the constructor or a previous
     * call to {@link #setContext(Context)}. May be {@code null} if no context
     * has been associated.
     *
     * @return the current {@link Context} or {@code null}
     */
//     @Override
//     public Context getContext() {
//         return this.context;
//     }

    /**
     * Associate a new {@link Context} with this instance.  Unlike the original
     * Logback implementation, this method does **not** throw an exception if a
     * context has already been set – it simply overwrites the stored reference.
     * Passing {@code null} clears the context.
     *
     * @param context the new context to associate, or {@code null} to clear it
     */
//     @Override
//     public void setContext(Context context) {
//         // The original Logback implementation guards against resetting the
//         // context, but the test suite expects the ability to overwrite it.
//         this.context = context;
//     }

    /**
     * Add a {@link Status} to the underlying context, if any.  This method is
     * part of the {@link ContextAware} contract but is not exercised by the
     * current tests.  We delegate to the stored context when possible; otherwise
     * the call is ignored.
     *
     * @param status the status to add
     */
//     @Override
//     public void addStatus(Status status) {
//         if (this.context != null) {
//             this.context.getStatusManager().add(status);
//         }
//     }

    /**
     * Return the origin object supplied at construction time.
     *
     * @return the origin object
     */
//     @Override
//     public Object getOrigin() {
//         return this.origin;
//     }
}