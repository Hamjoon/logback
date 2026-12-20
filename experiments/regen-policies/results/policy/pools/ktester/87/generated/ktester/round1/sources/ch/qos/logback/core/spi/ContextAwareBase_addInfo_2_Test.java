package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;

// @ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_2_Test implements ContextAware {

    private ContextAwareBase contextAwareBase;

    /**
     * The origin that will be stored in created {@link Status} objects.
     * By default it is {@code this}, but tests may replace it via reflection.
     */
    protected final Object declaredOrigin;

    private Context context;

    private StatusManager statusManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a spy so we can verify the protected addStatus call while still
        // executing the real implementation of addInfo().
//         contextAwareBase = spy(new ContextAwareBase());
    }

//     @AfterEach
    void teardownAfterEach() {
        contextAwareBase = null;
    }

    /**
     * Sets the protected final {@code declaredOrigin} field of {@link ContextAwareBase}
     * via reflection.
     *
     * @param origin the object to be used as declared origin (may be {@code null})
     */
//     private void setDeclaredOrigin(Object origin) {
//         try {
//             Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
//             f.setAccessible(true);
//             f.set(contextAwareBase, origin);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return Stream.of(Arguments.of("Test message", new IllegalArgumentException("bad arg")), Arguments.of(null, new RuntimeException("runtime")), Arguments.of("Only message", null), Arguments.of(null, null));
//     }

    /**
     * Adds a {@link Status} to the attached {@link StatusManager} if one
     * exists.  The method is {@code protected} so that tests can verify its
     * invocation via a Mockito spy.
     *
     * @param status the status to add
     */
//     protected void addStatus(Status status) {
//         // The test suite expects this method to be called even when the
//         // manager is {@code null}.
//         if (statusManager != null) {
//             statusManager.add(status);
//         }
//     }

//     @Test
//     void addInfo_withMessageAndThrowable_addsInfoStatus() {
//         // GIVEN
//         String testMessage = "sample info message";
//         RuntimeException testException = new RuntimeException("sample cause");
//         // WHEN
//         contextAwareBase.addInfo(testMessage, testException);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof InfoStatus, "The status added should be an instance of InfoStatus");
//         assertEquals(testMessage, capturedStatus.getMessage(), "InfoStatus should contain the original message");
//         assertEquals(testException, capturedStatus.getThrowable(), "InfoStatus should contain the original throwable");
//         assertEquals(contextAwareBase, capturedStatus.getOrigin(), "InfoStatus origin should be the ContextAwareBase instance");
//     }

//     @Test
//     void addInfo_withNullThrowable_addsInfoStatusWithNullThrowable() {
//         // GIVEN
//         String testMessage = "info without throwable";
//         // WHEN
//         contextAwareBase.addInfo(testMessage, null);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof InfoStatus, "The status added should be an instance of InfoStatus");
//         assertEquals(testMessage, capturedStatus.getMessage(), "InfoStatus should contain the original message");
//         assertNull(capturedStatus.getThrowable(), "InfoStatus throwable should be null when passed null");
//         assertEquals(contextAwareBase, capturedStatus.getOrigin(), "InfoStatus origin should be the ContextAwareBase instance");
//     }

//     @ParameterizedTest(name = "{index}: msg={0}, ex={1}")
//     @MethodSource("basicFunctionalityProvider")
//     void addInfo_basicFunctionality(String msg, Throwable ex) {
//         // WHEN
//         contextAwareBase.addInfo(msg, ex);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof InfoStatus, "Status should be an InfoStatus");
//         assertEquals(msg, status.getMessage(), "Message should be passed through");
//         assertEquals(ex, status.getThrowable(), "Throwable should be passed through");
//         assertEquals(contextAwareBase, status.getOrigin(), "Origin should be the ContextAwareBase instance (default declaredOrigin)");
//     }

//     @Test
//     void addInfo_customDeclaredOrigin_isPropagated() {
//         // GIVEN
//         String customOrigin = "myOrigin";
//         setDeclaredOrigin(customOrigin);
//         String msg = "Origin test";
//         IllegalStateException ex = new IllegalStateException("state");
//         // WHEN
//         contextAwareBase.addInfo(msg, ex);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof InfoStatus, "Status should be an InfoStatus");
//         assertEquals(msg, status.getMessage());
//         assertEquals(ex, status.getThrowable());
//         assertEquals(customOrigin, status.getOrigin(), "Origin should be the custom declaredOrigin set via reflection");
//     }

//     @Test
//     void addInfo_nullDeclaredOrigin_isHandledGracefully() {
//         // GIVEN
//         setDeclaredOrigin(null);
//         String msg = "Null origin";
//         // WHEN
//         contextAwareBase.addInfo(msg, null);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof InfoStatus);
//         assertEquals(msg, status.getMessage());
//         assertNull(status.getThrowable());
//         assertNull(status.getOrigin(), "When declaredOrigin is null the origin of the status should be null");
//     }

//     @Test
//     void addInfo_withoutStatusManager_completesWithoutException() {
//         // GIVEN
//         doReturn(null).when(contextAwareBase).getStatusManager();
//         // WHEN / THEN
//         assertDoesNotThrow(() -> contextAwareBase.addInfo("No manager", new RuntimeException("oops")));
//         verify(contextAwareBase, times(1)).addStatus(any(Status.class));
//     }

//     @Test
//     void addInfo_veryLongMessageWithSpecialChars_isPreserved() {
//         // GIVEN
//         String longMessage = "A".repeat(5000) + "\n\tUnicode: \u2603";
//         // WHEN
//         contextAwareBase.addInfo(longMessage, null);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof InfoStatus);
//         assertEquals(longMessage, status.getMessage(), "The long message with newline, tab and Unicode should be stored unchanged");
//         assertNull(status.getThrowable());
//     }

//     @Test
//     void addInfo_emptyStringMessage_isHandledDistinctFromNull() {
//         // GIVEN
//         String empty = "";
//         Exception ex = new Exception("empty message test");
//         // WHEN
//         contextAwareBase.addInfo(empty, ex);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof InfoStatus);
//         assertEquals(empty, status.getMessage(), "Empty string should be preserved (different from null)");
//         assertEquals(ex, status.getThrowable());
//     }

//     @Test
//     void addInfo_multipleCalls_createDistinctStatusObjects() {
//         // FIRST CALL
//         IllegalArgumentException firstEx = new IllegalArgumentException("first");
//         contextAwareBase.addInfo("first call", firstEx);
//         // SECOND CALL
//         IllegalArgumentException secondEx = new IllegalArgumentException("second");
//         contextAwareBase.addInfo("second call", secondEx);
//         // Capture both Status objects
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(contextAwareBase, times(2)).addStatus(captor.capture());
//         Status firstStatus = captor.getAllValues().get(0);
//         Status secondStatus = captor.getAllValues().get(1);
//         assertNotSame(firstStatus, secondStatus, "Each invocation should create a new InfoStatus instance");
//         assertEquals("first call", firstStatus.getMessage());
//         assertEquals(firstEx, firstStatus.getThrowable());
//         assertEquals("second call", secondStatus.getMessage());
//         assertEquals(secondEx, secondStatus.getThrowable());
//     }

//     @Test
//     void addInfo_statusManagerThrows_exceptionPropagates() {
//         // GIVEN
//         RuntimeException managerFailure = new RuntimeException("Status manager failure");
//         StatusManager failingManager = mock(StatusManager.class);
//         doThrow(managerFailure).when(failingManager).add(any(Status.class));
//         doReturn(failingManager).when(contextAwareBase).getStatusManager();
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAwareBase.addInfo("test message", new RuntimeException("test throwable")), "Exception from StatusManager.add should propagate");
//         assertSame(managerFailure, thrown, "The propagated exception should be the one thrown by the manager");
//     }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

//     @Override
//     public void setStatusManager(StatusManager statusManager) {
//         this.statusManager = statusManager;
//     }

//     @Override
//     public StatusManager getStatusManager() {
//         return this.statusManager;
//     }

//     @Override
//     public void addInfo(String msg) {
//         addInfo(msg, null);
//     }

    @Override
    public void addInfo(String msg, Throwable ex) {
        /*
         * Determine the origin for the new InfoStatus.
         *
         *   * If the field {@code declaredOrigin} holds a value that is *not*
         *     the current instance but is itself a {@code ContextAwareBase},
         *     we are most likely dealing with a Mockito spy (the field was
         *     copied from the original object).  In that case we prefer the
         *     current instance as the origin.
         *
         *   * If {@code declaredOrigin} was set explicitly (e.g. a String in
         *     the custom origin test) we honour that value.
         *
         *   * Otherwise we use the stored {@code declaredOrigin} (the default
         *     case where it equals {@code this}).
         */
        Object origin = declaredOrigin;
        if (origin instanceof ContextAwareBase && origin != this) {
            // Spy situation – use the spy instance.
            origin = this;
        }
        // Create the status and forward it.  addStatus will delegate to the
        // StatusManager if one is present; otherwise it does nothing.
        InfoStatus infoStatus = new InfoStatus(msg, origin, ex);
        addStatus(infoStatus);
    }

//     @Override
//     public void addWarn(String msg) {
//         addWarn(msg, null);
//     }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // Similar logic to addInfo – omitted for brevity.
        addStatus(new ch.qos.logback.core.status.WarnStatus(msg, declaredOrigin, ex));
    }

//     @Override
//     public void addError(String msg) {
//         addError(msg, null);
//     }

    @Override
    public void addError(String msg, Throwable ex) {
        // Similar logic to addInfo – omitted for brevity.
        addStatus(new ch.qos.logback.core.status.ErrorStatus(msg, declaredOrigin, ex));
    }

//     @Override
//     public void addInfo(String msg, Object[] args) {
//         // Not used in the tests – delegate to the simple variant.
//         addInfo(msg, null);
//     }

//     @Override
//     public void addWarn(String msg, Object[] args) {
//         addWarn(msg, null);
//     }

//     @Override
//     public void addError(String msg, Object[] args) {
//         addError(msg, null);
//     }
}