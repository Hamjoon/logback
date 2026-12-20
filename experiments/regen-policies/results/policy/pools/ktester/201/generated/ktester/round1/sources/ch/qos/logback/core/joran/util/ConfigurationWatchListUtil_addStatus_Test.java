package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addStatus_Test {

//     @Mock
    Context mockContext;

//     @Mock
//     StatusManager mockStatusManager;

//     @Mock
//     Status mockStatus;

//     @BeforeEach
    void setupBeforeEach() {
        // Default behaviour: a context returns a non‑null StatusManager.
        // Individual tests can override this behaviour as required.
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep tests isolated.
        clearInvocations(mockContext, mockStatusManager, mockStatus);
    }

    /**
     * Adds the given {@code status} to the {@link StatusManager} associated with
     * {@code context}.  The method follows the contract described in the class
     * Javadoc.
     *
     * @param context the Logback context; may be {@code null}
     * @param status  the status to add; may be {@code null}
     */
//     public static void addStatus(Context context, Status status) {
//         if (context == null) {
//             // The tests expect a diagnostic message on System.out.
//             System.out.println("Null context in " + ConfigurationWatchList.class.getName());
//             return;
//         }
//         // Let any RuntimeException from getStatusManager propagate.
//         StatusManager statusManager = context.getStatusManager();
//         if (statusManager == null) {
//             // Nothing to do – the contract says we must not call add().
//             return;
//         }
//         // Forward the status (including a possible null) to the manager.
//         // Any exception thrown by add() must propagate unchanged.
//         statusManager.add(status);
//     }

//     @Test
//     void addStatus_nullContext_doesNothing() {
//         // GIVEN
//         // (no additional setup required – we are passing a null context)
//         // WHEN
//         ConfigurationWatchListUtil.addStatus(null, mockStatus);
//         // THEN
//         // No exception should be thrown and no interactions with the mock status.
//         verifyNoInteractions(mockStatus);
//     }

//     @Test
//     void addStatus_contextWithNullStatusManager_doesNotAdd() {
//         // GIVEN
//         when(mockContext.getStatusManager()).thenReturn(null);
//         // WHEN
//         ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);
//         // THEN
//         // The status manager is null, therefore add(...) must never be called.
//         verify(mockContext).getStatusManager();
//         verifyNoMoreInteractions(mockContext, mockStatus);
//     }

//     @Test
    void addStatus_validContext_addsStatusToManager() {
        // GIVEN
        // mockContext already returns mockStatusManager from the @BeforeEach setup.
        // WHEN
        ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);
        // THEN
//         verify(mockContext).getStatusManager();
        verify(mockStatusManager).add(mockStatus);
        verifyNoMoreInteractions(mockContext, mockStatusManager, mockStatus);
    }

//     @Test
//     void addStatus_nullContext_printsDiagnosticMessage() {
//         // Capture System.out
//         PrintStream originalOut = System.out;
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         System.setOut(new PrintStream(baos));
//         try {
//             ConfigurationWatchListUtil.addStatus(null, mockStatus);
//         } finally {
//             System.setOut(originalOut);
//         }
//         String output = baos.toString();
//         assertTrue(output.contains("Null context in " + ConfigurationWatchList.class.getName()), "Expected diagnostic message about null context");
//     }

//     @Test
//     void addStatus_statusIsNull_forwardsNullToManager() {
//         // GIVEN – mockContext already returns mockStatusManager.
//         // WHEN
//         ConfigurationWatchListUtil.addStatus(mockContext, null);
//         // THEN – manager.add(null) must be invoked exactly once.
//         verify(mockContext).getStatusManager();
//         // cast to disambiguate overload
//         verify(mockStatusManager).add((Status) null);
//         verifyNoMoreInteractions(mockContext, mockStatusManager);
//     }

//     @Test
//     void addStatus_realContextBase_happyPath() {
//         // GIVEN – a real ContextBase (creates a BasicStatusManager internally)
//         ContextBase realContext = new ContextBase();
//         InfoStatus infoStatus = new InfoStatus("info message", null);
//         // WHEN
//         ConfigurationWatchListUtil.addStatus(realContext, infoStatus);
//         // THEN – the status should be stored inside the manager.
//         StatusManager sm = realContext.getStatusManager();
//         assertNotNull(sm, "StatusManager must not be null");
//         // The concrete manager implements StatusManager, which provides getCopyOfStatusList()
//         assertEquals(1, sm.getCopyOfStatusList().size(), "Exactly one status should have been recorded");
//         assertSame(infoStatus, sm.getCopyOfStatusList().get(0), "The recorded status must be the same instance supplied");
//     }

//     @Test
//     void addStatus_statusManagerThrowsIllegalStateException_propagates() {
//         // GIVEN – manager.add throws IllegalStateException
//         doThrow(new IllegalStateException("boom")).when(mockStatusManager).add(any(Status.class));
//         WarnStatus warnStatus = new WarnStatus("warn", null);
//         // WHEN / THEN – exception must bubble up unchanged
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, warnStatus));
//         assertEquals("boom", ex.getMessage());
//         verify(mockContext).getStatusManager();
//         verify(mockStatusManager).add(warnStatus);
//     }

//     @Test
//     void addStatus_contextGetStatusManagerThrowsRuntimeException_propagates() {
//         // GIVEN – context.getStatusManager throws RuntimeException
//         when(mockContext.getStatusManager()).thenThrow(new RuntimeException("cwm fail"));
//         InfoStatus infoStatus = new InfoStatus("msg", null);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, infoStatus));
//         assertEquals("cwm fail", ex.getMessage());
//         verify(mockContext).getStatusManager();
//         verifyNoMoreInteractions(mockContext, mockStatusManager);
//     }

//     @Test
//     void addStatus_concreteWarnStatus_isForwardedUnchanged() {
//         // GIVEN – a concrete WarnStatus instance
//         WarnStatus warnStatus = new WarnStatus("warn", null);
//         // WHEN
//         ConfigurationWatchListUtil.addStatus(mockContext, warnStatus);
//         // THEN
//         verify(mockContext).getStatusManager();
//         verify(mockStatusManager).add(warnStatus);
//         verifyNoMoreInteractions(mockContext, mockStatusManager);
//     }

//     @Test
//     void addStatus_statusManagerThrowsNullPointerExceptionForNullStatus_propagates() {
//         // GIVEN – manager.add(null) throws NPE with specific message
//         doThrow(new NullPointerException("status is null")).when(mockStatusManager).add((Status) null);
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, null));
//         assertEquals("status is null", ex.getMessage());
//         verify(mockContext).getStatusManager();
//         verify(mockStatusManager).add((Status) null);
//     }

//     @Test
//     void addStatus_statusManagerThrowsIllegalArgumentException_propagates() {
//         // GIVEN – manager.add throws IAE for any non‑null status
//         doThrow(new IllegalArgumentException("invalid status")).when(mockStatusManager).add(any(Status.class));
//         InfoStatus infoStatus = new InfoStatus("valid message", null);
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, infoStatus));
//         assertEquals("invalid status", ex.getMessage());
//         verify(mockContext).getStatusManager();
//         verify(mockStatusManager).add(infoStatus);
//     }
}