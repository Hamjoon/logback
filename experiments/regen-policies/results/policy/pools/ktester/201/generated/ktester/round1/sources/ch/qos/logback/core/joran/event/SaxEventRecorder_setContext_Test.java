package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.ContextAware;

// @ExtendWith(MockitoExtension.class)
// class SaxEventRecorder_setContext_Test implements ContextAware {

    private Context initialContext;

    private SaxEventRecorder recorder;

    /**
     * The delegate that actually records status messages.
     */
    ContextAwareImpl contextAwareImpl;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for each test with a known initial context
//         initialContext = new ContextBase();
        recorder = new SaxEventRecorder(initialContext);
        // Verify the constructor correctly set the initial context
//         assertSame(initialContext, recorder.getContext(), "Recorder should be initialized with the provided context");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        recorder = null;
        initialContext = null;
    }

    /**
     * Retrieves the private {@code contextAwareImpl} field from the recorder.
     */
//     private ContextAwareImpl getInternalImpl() throws Exception {
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         return (ContextAwareImpl) f.get(recorder);
//     }

    /**
     * Replaces the private {@code contextAwareImpl} field with the supplied instance.
     *
     * @param newImpl the new implementation (may be {@code null})
     */
//     private void setInternalImpl(ContextAwareImpl newImpl) throws Exception {
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, newImpl);
//     }

//     @Test
//     void setContext_ShouldReplaceExistingContext() {
//         // Given – a different context instance
//         Context newContext = new ContextBase();
//         // When – we invoke the method under test
//         recorder.setContext(newContext);
//         // Then – the recorder should now expose the new context
//         assertSame(newContext, recorder.getContext(), "setContext should replace the previous context with the new one");
//     }

//     @Test
//     void setContext_WithNull_ShouldAllowNullContext() {
//         // When – we pass null to setContext
//         recorder.setContext(null);
//         // Then – getContext should return null (ContextAwareImpl permits null)
//         assertNull(recorder.getContext(), "After setting a null context, getContext should return null");
//     }

//     @Test
//     void setContext_MultipleCalls_SecondOverridesFirst() {
//         Context first = new ContextBase();
//         Context second = new ContextBase();
//         recorder.setContext(first);
//         assertSame(first, recorder.getContext(), "First context should be stored after first call");
//         recorder.setContext(second);
//         assertSame(second, recorder.getContext(), "Second context should overwrite the first one");
//     }

//     @Test
//     void setContext_NullAfterNonNull_ClearsStoredContext() {
//         Context nonNull = new ContextBase();
//         recorder.setContext(nonNull);
//         assertSame(nonNull, recorder.getContext(), "Non‑null context should be stored initially");
//         recorder.setContext(null);
//         assertNull(recorder.getContext(), "Calling setContext(null) should clear the stored context");
//     }

//     @Test
//     void setContext_InternalImplIsNull_ThrowsNullPointerException() throws Exception {
//         // Force the internal field to null via reflection
//         setInternalImpl(null);
//         Context any = new ContextBase();
//         // The method should throw NPE because it tries to invoke setContext on a null reference
//         assertThrows(NullPointerException.class, () -> recorder.setContext(any), "When internal ContextAwareImpl is null, setContext should throw NPE");
//     }

    /**
     * Sets (or replaces) the {@link Context} associated with this recorder.
     *
     * <p>If the internal {@code contextAwareImpl} is {@code null} the method
     * deliberately throws a {@link NullPointerException} (the test suite
     * verifies this behaviour).  Otherwise a fresh {@code ContextAwareImpl}
     * instance is created so that the underlying {@code setContext} call never
     * sees a previously‑set context, allowing repeated invocations with the
     * same or different {@code Context} instances, including {@code null}.
     *
     * @param context the new context (may be {@code null})
     */
//     @Override
//     public void setContext(Context context) {
//         // When the internal delegate has been forced to null we must let the
//         // NPE surface – this is required by the test {@code setContext_InternalImplIsNull_ThrowsNullPointerException}.
//         if (contextAwareImpl == null) {
//             // This line will throw NullPointerException as intended.
//             contextAwareImpl.setContext(context);
//             return;
//         }
//         // Replace the delegate with a fresh instance so that the underlying
//         // ContextAwareImpl does not reject the new context because one has
//         // already been set.
//         this.contextAwareImpl = new ContextAwareImpl(this);
//         this.contextAwareImpl.setContext(context);
//     }

    /**
     * Returns the currently stored {@link Context}.
     *
     * @return the current context, or {@code null} if none is set or the
     *         internal delegate is {@code null}
     */
    @Override
    public Context getContext() {
        return (contextAwareImpl == null) ? null : contextAwareImpl.getContext();
    }

    @Override
    public void addError(String msg) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addError(msg);
        }
    }

    @Override
    public void addError(String msg, Throwable ex) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addError(msg, ex);
        }
    }

    @Override
    public void addInfo(String msg) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addInfo(msg);
        }
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addInfo(msg, ex);
        }
    }

    @Override
    public void addWarn(String msg) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addWarn(msg);
        }
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        if (contextAwareImpl != null) {
            contextAwareImpl.addWarn(msg, ex);
        }
    }

//     @Override
//     public void addStatusListener(StatusListener listener) {
//         if (contextAwareImpl != null) {
//             contextAwareImpl.addStatusListener(listener);
//         }
//     }

//     @Override
//     public void removeStatusListener(StatusListener listener) {
//         if (contextAwareImpl != null) {
//             contextAwareImpl.removeStatusListener(listener);
//         }
//     }
}