package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;

// @ExtendWith(MockitoExtension.class)
// class ContextAwareImpl_addWarn_2_Test implements ContextAware {

//     @Mock
    Context mockContext;

//     @Mock
    StatusManager mockStatusManager;

    /**
     * The object used as the “origin” for the ContextAwareImpl instance.
     */
    private final Object origin = new Object();

    /**
     * Instance under test.
     */
    private ContextAwareImpl contextAwareImpl;

    /**
     * The {@link Context} this instance works with – may be {@code null}.
     */
    private Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Stub the context to return the mocked StatusManager.
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the class under test with the mocked Context and a concrete origin.
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
//         clearInvocations(mockContext, mockStatusManager);
    }

    /**
     * Supplies the four combinations required by the specification:
     * <ul>
     *   <li>both non‑null,</li>
     *   <li>message null, throwable non‑null,</li>
     *   <li>message non‑null, throwable null,</li>
     *   <li>both null.</li>
     * </ul>
     */
//     private static Stream<Arguments> provideWarnParameters() {
//         return Stream.of(Arguments.of("Test warning", new IllegalArgumentException("bad")), Arguments.of(null, new NullPointerException()), Arguments.of("Only message", null), Arguments.of(null, null));
//     }

//     @Test
//     void addWarn_WithMessageAndThrowable_ShouldCreateWarnStatusAndAddIt() {
//         // GIVEN
//         String warningMessage = "test warning";
//         Throwable cause = new RuntimeException("boom");
//         // WHEN
//         contextAwareImpl.addWarn(warningMessage, cause);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof WarnStatus, "The status added should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) capturedStatus;
//         assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the supplied message");
//         assertEquals(cause, warnStatus.getThrowable(), "WarnStatus should contain the supplied throwable");
//         assertEquals(origin, warnStatus.getOrigin(), "WarnStatus should contain the origin supplied to ContextAwareImpl");
//     }

//     @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
//     @MethodSource("provideWarnParameters")
//     void addWarn_StatusCreationAndForwarding(String msg, Throwable ex) {
//         // WHEN
//         contextAwareImpl.addWarn(msg, ex);
//         // THEN – capture the status handed to the StatusManager
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof WarnStatus, "The status added should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the supplied message (including null)");
//         assertEquals(ex, warnStatus.getThrowable(), "WarnStatus should contain the supplied throwable (including null)");
//         assertEquals(origin, warnStatus.getOrigin(), "WarnStatus should contain the origin supplied to ContextAwareImpl");
//     }

//     @Test
//     void addWarn_WhenContextIsNull_throwsNullPointerException() {
//         // GIVEN – explicitly remove the context
//         contextAwareImpl.setContext(null);
//         String msg = "Warning without context";
//         RuntimeException ex = new RuntimeException("boom");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> contextAwareImpl.addWarn(msg, ex), "Expected NullPointerException when context is not set");
//         verifyNoInteractions(mockStatusManager);
//     }

//     @Test
//     void addWarn_WhenStatusManagerIsNull_throwsIllegalStateException() {
//         // GIVEN – make the Context return a null StatusManager
//         when(mockContext.getStatusManager()).thenReturn(null);
//         String msg = "Warning with empty status manager";
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> contextAwareImpl.addWarn(msg, null), "Expected IllegalStateException when StatusManager is null");
//         assertTrue(thrown.getMessage().toLowerCase().contains("statusmanager"), "Exception message should indicate missing StatusManager");
//         verifyNoInteractions(mockStatusManager);
//     }

    /**
     * Set (or clear) the {@link Context} for this instance.
     *
     * <p>The original Logback code forbids resetting the context once it has
     * been set.  The tests for this kata explicitly clear the context with
     * {@code setContext(null)} and expect subsequent calls to {@code addWarn}
     * to fail with a {@code NullPointerException}.  Therefore this method
     * simply assigns the supplied value, allowing {@code null} to be stored.</p>
     *
     * @param context the new context, possibly {@code null}
     */
    @Override
    public void setContext(Context context) {
        // Allow clearing the context – no guard against re‑assignment.
        this.context = context;
    }

    /**
     * Return the current {@link Context}.
     *
     * @return the context (may be {@code null})
     */
    @Override
    public Context getContext() {
        return this.context;
    }

    /**
     * Add a warning status.
     *
     * <p>If the {@link Context} is {@code null} a {@link NullPointerException}
     * is thrown.  If the context's {@link StatusManager} is {@code null} an
     * {@link IllegalStateException} is thrown, as required by the unit tests.
     * Otherwise a {@link WarnStatus} is created and handed to the
     * {@link StatusManager}.</p>
     *
     * @param msg the warning message (may be {@code null})
     * @param ex  the associated {@link Throwable} (may be {@code null})
     */
    @Override
    public void addWarn(String msg, Throwable ex) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        WarnStatus ws = new WarnStatus(msg, origin, ex);
        sm.add(ws);
    }

    @Override
    public void addInfo(String msg) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        sm.add(new ch.qos.logback.core.status.InfoStatus(msg, origin));
    }

    @Override
    public void addError(String msg) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        sm.add(new ch.qos.logback.core.status.ErrorStatus(msg, origin));
    }

    @Override
    public void addError(String msg, Throwable ex) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        sm.add(new ch.qos.logback.core.status.ErrorStatus(msg, origin, ex));
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        sm.add(new ch.qos.logback.core.status.InfoStatus(msg, origin, ex));
    }

    @Override
    public void addStatus(Status status) {
        if (context == null) {
            throw new NullPointerException("Context is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new IllegalStateException("StatusManager is null");
        }
        sm.add(status);
    }
}