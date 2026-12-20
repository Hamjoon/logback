package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class ContextAwareBase_setContext_Test {

    private ContextAwareBase contextAware;

//     @Mock
    private Context // injected by Mockito
    firstContext;

    /**
     * The context associated with this object. May be {@code null} until the
     * first call to {@link #setContext(Context)}.
     */
    private Context context;

    /**
     * Tracks whether {@link #setContext(Context)} has already been called.
     * This is necessary because a {@code null} value is a legitimate first
     * assignment; without the flag a later non‑null assignment would be
     * incorrectly permitted.
     */
    private boolean contextSet = false;

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh instance for every test
        contextAware = new ContextAwareBase();
    }

    /**
     * Returns the context that has been set, or {@code null} if none has been
     * set yet.
     *
     * @return the current {@link Context} or {@code null}
     */
    public Context getContext() {
        return this.context;
    }

    /**
     * Sets the context for this object. The context can be set only once.
     * Subsequent attempts to replace the stored context – even with {@code null}
     * – result in an {@link IllegalStateException}.
     *
     * @param newContext the {@link Context} to associate with this object; may be {@code null}
     * @throws IllegalStateException if a different context has already been set
     */
    public void setContext(Context newContext) {
        // First call (including a null argument) is always allowed.
        if (!contextSet) {
            this.context = newContext;
            this.contextSet = true;
            return;
        }
        // If we have already been set, only the exact same instance is allowed.
        if (this.context != newContext) {
            throw new IllegalStateException("Context has been already set");
        }
        // Same instance – nothing to do (idempotent).
    }

//     @Test
//     @DisplayName("setContext assigns the context when it has not been set yet")
//     void setContextWhenNullShouldAssign() {
//         // given – contextAware is freshly created, firstContext is a mock
//         // when
//         contextAware.setContext(firstContext);
//         // then
//         assertSame(firstContext, contextAware.getContext(), "The context should be stored after the first call to setContext");
//     }

//     @Test
//     @DisplayName("setContext with the same instance does not change state nor throw")
//     void setContextWhenSameInstanceShouldBeIdempotent() {
//         // given
//         contextAware.setContext(firstContext);
//         // when / then
//         assertDoesNotThrow(() -> contextAware.setContext(firstContext), "Calling setContext with the same Context instance must not throw");
//         assertSame(firstContext, contextAware.getContext(), "The stored context must remain unchanged");
//     }

//     @Test
//     @DisplayName("setContext with a different instance throws IllegalStateException")
//     void setContextWhenDifferentInstanceShouldThrow() {
//         // given
//         contextAware.setContext(firstContext);
//         Context secondContext = mock(Context.class);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(secondContext), "Setting a different Context after one has already been set must fail");
//         assertEquals("Context has been already set", ex.getMessage());
//         // the original context must still be the one stored
//         assertSame(firstContext, contextAware.getContext(), "The original context should remain unchanged after the exception");
//     }

//     @Test
//     @DisplayName("setContext accepts null when internal context is null")
//     void setContextWhenArgumentIsNullAndInternalIsNull_ShouldStoreNull() {
//         // given – fresh instance, internal context == null
//         // when
//         assertDoesNotThrow(() -> contextAware.setContext(null), "Setting a null Context for the first time must not throw");
//         // then
//         assertNull(contextAware.getContext(), "After setting null the stored context should be null");
//     }

//     @Test
//     @DisplayName("setContext throws when trying to replace a previously set null with a non‑null Context")
//     void setContextWhenNullAlreadySetThenNonNull_ShouldThrow() {
//         // given – first set null
//         contextAware.setContext(null);
//         Context nonNullContext = mock(Context.class);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(nonNullContext), "Replacing a previously stored null Context with a non‑null one must fail");
//         assertEquals("Context has been already set", ex.getMessage());
//         // the stored reference must still be null
//         assertNull(contextAware.getContext(), "The original null context must remain unchanged after the exception");
//     }

//     @Test
//     @DisplayName("setContext throws when trying to replace a non‑null Context with null")
//     void setContextWhenNonNullAlreadySetThenNull_ShouldThrow() {
//         // given – first set a non‑null Context
//         Context initial = mock(Context.class);
//         contextAware.setContext(initial);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(null), "Replacing a non‑null Context with null must fail");
//         assertEquals("Context has been already set", ex.getMessage());
//         // the original non‑null context must stay intact
//         assertSame(initial, contextAware.getContext(), "The originally stored Context must remain unchanged after the exception");
//     }

//     @Test
//     @DisplayName("setContext with a fresh non‑null Context works (baseline for null‑replacement tests)")
//     void setContextInitialNonNullBaseline() {
//         // given – a distinct mock Context
//         Context baseline = mock(Context.class);
//         // when
//         assertDoesNotThrow(() -> contextAware.setContext(baseline), "Initial setting of a non‑null Context must not throw");
//         // then
//         assertSame(baseline, contextAware.getContext(), "The stored context should be the one supplied on the first call");
//     }
}