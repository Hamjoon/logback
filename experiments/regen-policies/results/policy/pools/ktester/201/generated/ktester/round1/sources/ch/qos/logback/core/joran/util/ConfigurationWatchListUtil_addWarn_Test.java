package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

//     @Mock
    Context mockContext;

//     @Mock
//     StatusManager mockStatusManager;

    /**
     * Origin string used for all statuses created by this utility.
     */
    public static final String ORIGIN = ConfigurationWatchListUtil.class.getName();

//     @BeforeEach
    void setupBeforeEach() {
        // Default behaviour – return a mock StatusManager.
        // Individual tests that need a real manager will override this stubbing.
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mocks to keep each test isolated
        clearInvocations(mockContext, mockStatusManager);
    }

//     private static Stream<Arguments> basicMessageProvider() {
//         return Stream.of(Arguments.of("Configuration file not found"), Arguments.of(""), Arguments.of((String) null));
//     }

    /**
     * Adds an {@link WarnStatus} to the {@link StatusManager} of the supplied
     * {@code context}.  If {@code context} is {@code null} a
     * {@link NullPointerException} is thrown.
     *
     * @param context the Logback context, must not be {@code null}
     * @param msg     the warning message, may be {@code null}
     */
//     public static void addWarn(Context context, String msg) {
//         if (context == null) {
//             // The test suite expects an NPE for a null context.
//             throw new NullPointerException("Context must not be null");
//         }
//         // The contract of Context guarantees a non‑null StatusManager, but we
//         // defensively guard against a possible null to avoid a secondary NPE.
//         StatusManager sm = context.getStatusManager();
//         if (sm != null) {
//             Status status = new WarnStatus(msg, ORIGIN);
//             sm.add(status);
//         }
//     }

    /**
     * Adds an informational status to the {@link StatusManager} of the
     * supplied {@code context}.  This method mirrors {@link #addWarn} and also
     * validates the {@code context} argument.
     *
     * @param context the Logback context, must not be {@code null}
     * @param msg     the informational message, may be {@code null}
     */
//     public static void addInfo(Context context, String msg) {
//         if (context == null) {
//             throw new NullPointerException("Context must not be null");
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm != null) {
//             Status status = new ch.qos.logback.core.status.InfoStatus(msg, ORIGIN);
//             sm.add(status);
//         }
//     }

//     @Test
//     void addWarnAddsWarnStatusToContextStatusManager() {
//         // GIVEN
//         String warningMessage = "test warning";
//         // WHEN
//         ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertNotNull(capturedStatus, "A Status should have been added");
//         assertTrue(capturedStatus instanceof WarnStatus, "The added Status should be an instance of WarnStatus");
//         assertEquals(warningMessage, capturedStatus.getMessage(), "The WarnStatus message should match the supplied message");
//         assertSame(ConfigurationWatchListUtil.ORIGIN, capturedStatus.getOrigin(), "The origin of the WarnStatus should be ConfigurationWatchListUtil.ORIGIN");
//     }

    /* ------------------------------------------------------------
     *  Null Context handling – should throw NullPointerException
     * ------------------------------------------------------------ */
//     @Test
//     void addWarnWithNullContextThrowsNPE() {
//         // GIVEN
//         Context nullContext = null;
//         String anyMessage = "any";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(nullContext, anyMessage), "Calling addWarn with a null Context must raise NullPointerException");
//     }
}