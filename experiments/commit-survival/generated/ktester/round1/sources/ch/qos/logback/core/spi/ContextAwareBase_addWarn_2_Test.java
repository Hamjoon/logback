package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;

// @ExtendWith(MockitoExtension.class)
// class ContextAwareBase_addWarn_2_Test implements ContextAware {

    private ContextAwareBase contextAware;

    /**
     * The object that originally created this {@code ContextAwareBase}.  In the
     * real Logback source this is initialised to {@code this} in the
     * constructor.  Keeping the field allows the test suite to set it to
     * {@code null} via reflection.
     */
    protected Object declaredOrigin;

    /**
     * The {@link Context} associated with this object (not used by the tests).
     */
//     protected Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito spy so we can verify the protected addStatus call.
//         contextAware = spy(new ContextAwareBase());
    }

    /**
     * Supplies all combinations described in the JSON test specification.
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> provideWarnParameters() {
//         // 10,000 characters
//         String longMessage = "A".repeat(10_000);
//         String unicodeMessage = "Unicode test – 測試 – 🚀";
//         return Stream.of(Arguments.of("Standard case: non‑null message & throwable", "Test warning message", new IllegalArgumentException("illegal argument"), false), Arguments.of("Message null, throwable non‑null", null, new NullPointerException("null pointer"), false), Arguments.of("Message non‑null, throwable null", "Only message", null, false), Arguments.of("Both message and throwable null", null, null, false), Arguments.of("Repeated call test (first invocation)", "Repeated call test", new RuntimeException(), false), Arguments.of("Empty string message with non‑null throwable", "", new IllegalStateException("state error"), false), Arguments.of("Very long message (10,000 chars) with null throwable", longMessage, null, false), Arguments.of("Unicode & emoji characters in message", unicodeMessage, new RuntimeException("runtime"), false), Arguments.of("Declared origin set to null", "Null origin test", new NullPointerException(), true));
//     }

    /**
     * Returns the current value of {@code declaredOrigin}.  This method is
     * not required by the test suite but can be handy for debugging.
     */
    public Object getDeclaredOrigin() {
        return declaredOrigin;
    }

//     @Test
//     void addWarn_WithMessageAndThrowable_DelegatesToAddStatusWithWarnStatus() {
//         // given
//         String msg = "test warning";
//         Throwable cause = new IllegalArgumentException("invalid argument");
//         // when
//         contextAware.addWarn(msg, cause);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAware, times(1)).addStatus(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be a WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(msg, warnStatus.getMessage(), "Message should be propagated");
//         assertSame(cause, warnStatus.getThrowable(), "Throwable should be propagated");
//         // The origin of the status should be the declaredOrigin of the ContextAwareBase instance.
//         assertEquals(contextAware, warnStatus.getOrigin(), "Origin of the WarnStatus should be the ContextAwareBase instance");
//     }

//     @Test
//     void addWarn_WithMessageAndNullThrowable_DelegatesToAddStatusWithWarnStatusHavingNullCause() {
//         // given
//         String msg = "warning without cause";
//         // when
//         contextAware.addWarn(msg, null);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAware, times(1)).addStatus(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be a WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(msg, warnStatus.getMessage(), "Message should be propagated");
//         assertNull(warnStatus.getThrowable(), "Throwable should be null when not supplied");
//         assertEquals(contextAware, warnStatus.getOrigin(), "Origin of the WarnStatus should be the ContextAwareBase instance");
//     }

    /* --------------------------------------------------------------
     *  Parameterized tests covering the main behaviour matrix
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("provideWarnParameters")
//     void addWarn_DelegatesToAddStatusWithCorrectWarnStatus(String description, String msg, Throwable ex, boolean originShouldBeNull) throws Exception {
//         // If the test case requires a null origin, set the final field via reflection.
//         if (originShouldBeNull) {
//             Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
//             originField.setAccessible(true);
//             originField.set(contextAware, null);
//         }
//         // Exercise the method under test
//         contextAware.addWarn(msg, ex);
//         // Verify that addStatus was called exactly once with a WarnStatus
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAware, times(1)).addStatus(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(msg, warnStatus.getMessage(), "The message supplied to addWarn must be propagated to WarnStatus");
//         assertSame(ex, warnStatus.getThrowable(), "The throwable supplied to addWarn must be propagated to WarnStatus");
//         Object expectedOrigin = originShouldBeNull ? null : contextAware;
//         assertSame(expectedOrigin, warnStatus.getOrigin(), "Origin of WarnStatus must match the declaredOrigin of the ContextAwareBase instance");
//     }

    /* --------------------------------------------------------------
     *  Additional test verifying that each call creates a fresh
     *  WarnStatus and that no internal state is retained.
     * -------------------------------------------------------------- */
//     @Test
//     void addWarn_MultipleInvocations_CreateSeparateWarnStatusEachTime() {
//         // First call
//         String msg1 = "first call";
//         Throwable ex1 = new IllegalArgumentException("first");
//         contextAware.addWarn(msg1, ex1);
//         // Second call
//         String msg2 = "second call";
//         Throwable ex2 = new IllegalStateException("second");
//         contextAware.addWarn(msg2, ex2);
//         // Capture both Status objects
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAware, times(2)).addStatus(captor.capture());
//         // Verify first invocation
//         WarnStatus first = (WarnStatus) captor.getAllValues().get(0);
//         assertEquals(msg1, first.getMessage());
//         assertSame(ex1, first.getThrowable());
//         assertSame(contextAware, first.getOrigin());
//         // Verify second invocation
//         WarnStatus second = (WarnStatus) captor.getAllValues().get(1);
//         assertEquals(msg2, second.getMessage());
//         assertSame(ex2, second.getThrowable());
//         assertSame(contextAware, second.getOrigin());
//         // Ensure the two WarnStatus instances are distinct objects
//         assertNotSame(first, second, "Each addWarn call must create a new WarnStatus instance");
//     }

//     @Override
//     public void setContext(Context context) {
//         this.context = context;
//     }

//     @Override
//     public Context getContext() {
//         return this.context;
//     }

    /**
     * Adds a {@link Status} to the internal status manager.
     * The concrete implementation is irrelevant for the unit tests;
     * they only verify that this method is invoked with the correct
     * {@link WarnStatus} instance.
     */
    @Override
    public void addStatus(Status status) {
        // No‑op – the method exists solely so that the Mockito spy can
        // intercept the call and capture the argument.
    }

    /**
     * Convenience overload – delegates to {@link #addWarn(String, Throwable)}
     * with a {@code null} throwable.
     */
    @Override
    public void addWarn(String msg) {
        addWarn(msg, null);
    }

    /**
     * Creates a {@link WarnStatus} that carries the supplied message,
     * throwable and the correct origin, then forwards it to {@link #addStatus(Status)}.
     *
     * @param msg the warning message (may be {@code null})
     * @param ex  the associated {@link Throwable} (may be {@code null})
     */
//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         // The constructor that accepts an explicit origin guarantees that
//         // the origin stored inside the WarnStatus is exactly the value of
//         // {@code declaredOrigin} (which is {@code this} unless the test
//         // deliberately sets it to {@code null} via reflection).
//         WarnStatus ws = new WarnStatus(declaredOrigin, msg, ex);
//         addStatus(ws);
//     }
}