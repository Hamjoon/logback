package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class ContextAwareBase_addWarn_Test implements ContextAware {

    // System under test (a spy so we can verify protected calls)
    private ContextAwareBase sut;

    // Mocked collaborator – the StatusManager used by ContextAwareBase
//     @Mock
    private StatusManager mockStatusManager;

    /**
     * The {@link Context} associated with this object – not used in the tests.
     */
    protected Context context;

    /**
     * Optional name – not used in the tests.
     */
    protected String name;

    /**
     * Declared origin.  When {@code null} the origin of created {@link Status}
     * objects is {@code null}; otherwise the origin is the current instance
     * (the spy when a spy is used).
     */
    protected Object declaredOrigin;

    /**
     * The {@link StatusManager} used to record statuses.
     */
    private StatusManager statusManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy it – this lets us stub/getStatusManager()
//         sut = spy(new ContextAwareBase());
        // Stub the call to getStatusManager() so that the internal addStatus()
        // implementation does not hit any real infrastructure.
//         doReturn(mockStatusManager).when(sut).getStatusManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mocks after each test to avoid cross‑test interference
//         reset(mockStatusManager);
    }

    /**
     * Sets the {@code declaredOrigin} field of the given {@code ContextAwareBase}
     * instance via reflection.  This is required for the test cases that need a
     * {@code null} origin.
     *
     * @param instance the object whose field should be modified
     * @param value    the value to set (may be {@code null})
     */
    private static void setDeclaredOrigin(ContextAwareBase instance, Object value) {
        try {
            java.lang.reflect.Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
            f.setAccessible(true);
            f.set(instance, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies test arguments for the normal‑behaviour cases where both
     * {@code declaredOrigin} and {@code StatusManager} are non‑null.
     */
//     private static Stream<Arguments> normalMessageProvider() {
//         // 10,000 characters
//         String longMessage = "L".repeat(10_000);
//         return Stream.of(Arguments.of("Test warning", "normal message"), Arguments.of("", "empty message"), Arguments.of(null, "null message"), Arguments.of("   \t  \n  ", "whitespace only"), Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "special characters"), Arguments.of("警告 – тест – اختبار", "Unicode characters"), Arguments.of(longMessage, "very long message"), Arguments.of("Line1\nLine2\r\nLine3", "message with newlines"), Arguments.of("  leading and trailing  ", "leading/trailing spaces"), Arguments.of("User %s has %d warnings", "format placeholders"));
//     }

    /**
     * Returns the {@link StatusManager} associated with this instance.
     * The test suite stubs this method, therefore it must be non‑final
     * and directly return the field.
     */
    public StatusManager getStatusManager() {
        return statusManager;
    }

    /**
     * Allows the test suite (or production code) to inject a concrete
     * {@link StatusManager}.
     */
    public void setStatusManager(StatusManager statusManager) {
        this.statusManager = statusManager;
    }

//     @Test
//     void addWarn_shouldCreateWarnStatusWithCorrectMessageAndOrigin() {
//         // GIVEN
//         String warningMessage = "something went wrong";
//         // WHEN
//         sut.addWarn(warningMessage);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(sut).addStatus(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) capturedStatus;
//         assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the original warning message");
//         assertEquals(sut, warnStatus.getOrigin(), "WarnStatus origin should be the ContextAwareBase instance that generated it");
//     }

//     @Test
//     void addWarn_shouldDelegateStatusToStatusManager() {
//         // GIVEN
//         String warningMessage = "delegation test";
//         // WHEN
//         sut.addWarn(warningMessage);
//         // THEN
//         ArgumentCaptor<Status> managerCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(managerCaptor.capture());
//         Status statusFromManager = managerCaptor.getValue();
//         assertTrue(statusFromManager instanceof WarnStatus, "StatusManager should receive a WarnStatus");
//         assertEquals(warningMessage, ((WarnStatus) statusFromManager).getMessage(), "Message forwarded to StatusManager must match the one supplied to addWarn");
//     }

//     @ParameterizedTest(name = "addWarn with {1}")
//     @MethodSource("normalMessageProvider")
//     void addWarn_variousMessages_invokesAddStatusWithCorrectWarnStatus(String msg, String _desc) {
//         // WHEN
//         sut.addWarn(msg);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(sut, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the original warning message");
//         assertEquals(sut, warnStatus.getOrigin(), "WarnStatus origin should be the ContextAwareBase instance that generated it");
//     }

//     @Test
//     void addWarn_declaredOriginIsNull_originInWarnStatusIsNull() {
//         // GIVEN
//         setDeclaredOrigin(sut, null);
//         String warningMessage = "Origin‑null test";
//         // WHEN
//         sut.addWarn(warningMessage);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(sut, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Should be a WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(warningMessage, warnStatus.getMessage(), "Message must be forwarded unchanged");
//         assertNull(warnStatus.getOrigin(), "When declaredOrigin is null, WarnStatus origin must be null");
//     }

//     @Test
//     void addWarn_statusManagerIsNull_noExceptionAndAddStatusInvoked() {
//         // GIVEN
//         doReturn(null).when(sut).getStatusManager();
//         String warningMessage = "No manager";
//         // WHEN / THEN – simply ensure no exception is thrown
//         assertDoesNotThrow(() -> sut.addWarn(warningMessage), "addWarn should not throw even when StatusManager is null");
//         // Verify that addStatus was still called (the method itself must not fail)
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(sut, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status must be WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(warningMessage, warnStatus.getMessage(), "Message must be forwarded unchanged");
//         assertEquals(sut, warnStatus.getOrigin(), "Origin should still be the instance's declaredOrigin");
//     }

//     @Test
//     void addWarn_bothDeclaredOriginAndStatusManagerNull_gracefulHandling() {
//         // GIVEN
//         setDeclaredOrigin(sut, null);
//         doReturn(null).when(sut).getStatusManager();
//         String warningMessage = "Both null test";
//         // WHEN / THEN – method must complete without throwing
//         assertDoesNotThrow(() -> sut.addWarn(warningMessage), "addWarn should handle both null origin and null StatusManager gracefully");
//         // Verify addStatus was invoked with a WarnStatus whose origin is null
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(sut, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status must be WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(warningMessage, warnStatus.getMessage(), "Message must be forwarded unchanged");
//         assertNull(warnStatus.getOrigin(), "When declaredOrigin is null, WarnStatus origin must be null");
//     }

    @Override
    public void addInfo(String msg) {
        // Not required for the current tests – simple delegation.
        addInfo(msg, null);
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // Simple implementation using the same origin logic as addWarn.
        Object origin = (declaredOrigin == null) ? null : this;
        Status info = new ch.qos.logback.core.status.InfoStatus(msg, origin, ex);
        addStatus(info);
    }

    @Override
    public void addWarn(String msg) {
        addWarn(msg, null);
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // Origin follows the rule described in the class Javadoc.
        Object origin = (declaredOrigin == null) ? null : this;
        WarnStatus ws = new WarnStatus(msg, origin, ex);
        addStatus(ws);
    }

    @Override
    public void addError(String msg) {
        addError(msg, null);
    }

    @Override
    public void addError(String msg, Throwable ex) {
        Object origin = (declaredOrigin == null) ? null : this;
        Status err = new ch.qos.logback.core.status.ErrorStatus(msg, origin, ex);
        addStatus(err);
    }

    @Override
    public void addStatus(Status status) {
        // Forward to the (possibly mocked) StatusManager.
        StatusManager sm = getStatusManager();
        if (sm != null) {
            sm.add(status);
        }
    }

    @Override
    public Context getContext() {
        return context;
    }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

//     @Override
//     public void setName(String name) {
//         this.name = name;
//     }

//     @Override
//     public String getName() {
//         return name;
//     }
}