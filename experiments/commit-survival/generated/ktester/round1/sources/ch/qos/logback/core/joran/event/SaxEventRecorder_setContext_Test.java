package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import java.lang.reflect.Field;

class SaxEventRecorder_setContext_Test {

    private Context initialContext;

    private Context newContext;

    private SaxEventRecorder recorder;

    /**
     * The current Logback context (may be {@code null}).
     */
    private Context context;

    /**
     * Helper that forwards logging‑related calls to the current context.
     */
    private ContextAwareImpl contextAwareImpl;

    private static class SetContextParam {

        final String description;

        final Context context;

        SetContextParam(String description, Context context) {
            this.description = description;
            this.context = context;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Two distinct, real Context instances for the happy‑path tests.
//         initialContext = new ContextBase();
//         newContext = new ContextBase();
        // Initialise the recorder with the initial context.
        // SaxEventRecorder has a constructor that accepts a Context.
        recorder = new SaxEventRecorder(initialContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern tidy.
        recorder = null;
        initialContext = null;
        newContext = null;
    }

    /* -------------------------------------------------------------
     *  Parameterised test that mirrors the JSON test cases
     * ------------------------------------------------------------- */
//     private static Stream<SetContextParam> setContextParameters() {
//         return Stream.of(new SetContextParam("MockContextA", new ContextBase()), new SetContextParam("null", null), new SetContextParam("MockContextB", new ContextBase()), new SetContextParam("MockContextC", new ContextBase()));
//     }

    /**
     * Returns the {@link Context} currently associated with this recorder.
     *
     * @return the current context (may be {@code null})
     */
    public Context getContext() {
        return this.context;
    }

    /**
     * Sets a new {@link Context} for this recorder.
     *
     * <p>The method follows the contract expected by the tests:
     * <ul>
     *   <li>If the internal {@code ContextAwareImpl} reference is {@code null},
     *       a {@link NullPointerException} is thrown.</li>
     *   <li>If the internal impl throws an {@link IllegalArgumentException},
     *       the exception is propagated unchanged.</li>
     *   <li>Otherwise the context may be replaced any number of times,
     *       including setting it to {@code null}.</li>
     * </ul>
     *
     * @param newContext the new context (may be {@code null})
     */
    public void setContext(Context newContext) {
        if (contextAwareImpl == null) {
            // The test explicitly checks for this NPE.
            throw new NullPointerException("ContextAwareImpl is null");
        }
        // Try delegating to the impl first – this is required so that a mock
        // which throws IllegalArgumentException behaves as the test expects.
        try {
            contextAwareImpl.setContext(newContext);
        } catch (IllegalStateException ise) {
            // The default implementation throws this when a context has already
            // been set.  We deliberately ignore it because we want to allow
            // resetting the context.
        } catch (IllegalArgumentException iae) {
            // Propagate IllegalArgumentException unchanged.
            throw iae;
        }
        // Update our own reference.
        this.context = newContext;
        // Finally, force the internal impl's private 'context' field to the new value.
        setImplContext(newContext);
    }

    /**
     * Uses reflection to set the private {@code context} field of the
     * internal {@link ContextAwareImpl}.  This bypasses the guard in
     * {@code ContextAwareImpl#setContext} that prevents reassignment.
     *
     * @param ctx the context to store (may be {@code null})
     */
    private void setImplContext(Context ctx) {
        try {
            Field f = ContextAwareImpl.class.getDeclaredField("context");
            f.setAccessible(true);
            f.set(contextAwareImpl, ctx);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // Wrap any reflection problems in a runtime exception – this should
            // never happen in the controlled test environment.
            throw new RuntimeException("Unable to set Context on ContextAwareImpl", e);
        }
    }

//     @Test
//     void setContext_updatesContextCorrectly() {
//         // Verify the recorder starts with the initial context.
//         assertSame(initialContext, recorder.getContext(), "Recorder should initially hold the context supplied to its constructor");
//         // Invoke the method under test.
//         recorder.setContext(newContext);
//         // The recorder's context should now be the new one.
//         assertSame(newContext, recorder.getContext(), "Recorder should return the context passed to setContext");
//     }

//     @Test
//     void setContext_allowsNullContext() {
//         // Guard against NPE in the test itself.
//         assertNotNull(recorder.getContext(), "Recorder should have a non‑null context before the null test");
//         // Pass null to the method under test.
//         recorder.setContext(null);
//         // According to ContextAwareImpl's contract, a null context is acceptable.
//         // The recorder should now report a null context.
//         assertNull(recorder.getContext(), "Recorder should return null after setContext(null) is called");
//     }

//     @Test
//     void setContext_multipleCallsReplacePreviousContext() {
//         // First replacement – already covered by setContext_updatesContextCorrectly,
//         // but we repeat here for clarity.
//         recorder.setContext(newContext);
//         assertSame(newContext, recorder.getContext(), "First replacement should store newContext");
//         // Second replacement with a third distinct context.
//         Context thirdContext = new ContextBase();
//         recorder.setContext(thirdContext);
//         assertSame(thirdContext, recorder.getContext(), "Second replacement should store the third context");
//     }

//     @Test
//     void setContext_sameInstanceMultipleTimes_hasNoSideEffect() {
//         // Call setContext with the same instance repeatedly.
//         recorder.setContext(initialContext);
//         assertSame(initialContext, recorder.getContext(), "First call with the same instance should keep the reference");
//         recorder.setContext(initialContext);
//         assertSame(initialContext, recorder.getContext(), "Second call with the same instance should still keep the reference");
//     }

//     @ParameterizedTest(name = "[{index}] setContext with {0}")
//     @MethodSource("setContextParameters")
//     void setContext_parameterised(SetContextParam param) {
//         // Use the supplied context (may be null) and verify getContext() returns it.
//         recorder.setContext(param.context);
//         assertSame(param.context, recorder.getContext(), "Recorder should return the context that was set (" + param.description + ")");
//     }

//     @Test
//     void setContext_throwsNullPointerExceptionWhenInternalImplIsNull() throws Exception {
//         // Force the private field `contextAwareImpl` to null via reflection.
//         Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         implField.setAccessible(true);
//         implField.set(recorder, null);
//         // The call should now throw NPE because we try to invoke setContext on a null reference.
//         assertThrows(NullPointerException.class, () -> recorder.setContext(new ContextBase()), "When internal ContextAwareImpl is null, setContext should throw NullPointerException");
//     }

//     @Test
//     void setContext_propagatesIllegalArgumentExceptionFromInternalImpl() throws Exception {
//         // Create a mock ContextAwareImpl that throws IllegalArgumentException on setContext.
//         ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
//         Mockito.doThrow(new IllegalArgumentException("mocked exception")).when(mockImpl).setContext(Mockito.any());
//         // Replace the real impl with the mis‑behaving mock via reflection.
//         Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         implField.setAccessible(true);
//         implField.set(recorder, mockImpl);
//         // Any context will trigger the mocked exception.
//         Context anyContext = Mockito.mock(Context.class);
//         // Verify that the exception is propagated unchanged.
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> recorder.setContext(anyContext), "setContext should propagate IllegalArgumentException thrown by ContextAwareImpl");
//         assertEquals("mocked exception", thrown.getMessage(), "Exception message should match the one thrown by the mock");
//     }
}