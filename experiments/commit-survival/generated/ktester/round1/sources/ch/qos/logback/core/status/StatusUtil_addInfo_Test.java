package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class StatusUtil_addInfo_Test {

    /**
     * Mocked {@link StatusManager} that receives the created {@link Status}.
     */
//     @Mock
    StatusManager mockStatusManager;

    /**
     * Instance under test – created with the mocked {@link StatusManager}.
     */
    StatusUtil statusUtil;

    /**
     * A simple caller object used in the tests.
     */
    private final Object caller = this;

    /**
     * The {@link StatusManager} that receives the created {@link Status} objects.
     */
    private final StatusManager sm;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with the mock.
//         verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Supplies combinations of caller / message for the basic functionality
     * tests.  The expected values are derived directly from the input.
     */
//     private static Stream<Arguments> basicInfoProvider() {
//         return Stream.of(Arguments.of(new Object(), "Normal message", "Normal message", false), Arguments.of(null, "Message with null caller", "Message with null caller", true), Arguments.of(new Object(), null, null, false), Arguments.of(null, null, null, true));
//     }

    /**
     * Supplies caller / message pairs for the exception‑scenario tests.
     * The expected outcome for every combination is a {@link NullPointerException}
     * because the internal {@code sm} field is deliberately set to {@code null}
     * before invoking {@code addInfo}.
     */
//     private static Stream<Arguments> nullManagerProvider() {
//         return Stream.of(Arguments.of(new Object(), "Sample message"), Arguments.of(null, "Message with null caller"), Arguments.of(new Object(), null));
//     }

    /**
     * Create an {@link InfoStatus} and forward it to the {@link StatusManager}.
     *
     * @param origin the object that originated the status (may be {@code null})
     * @param msg    the message (may be {@code null})
     *
     * @throws NullPointerException if the internal {@link StatusManager} is {@code null}
     */
    public void addInfo(Object origin, String msg) {
        // No defensive null‑check – we want an NPE when {@code sm} is null,
        // as required by the unit tests.
        sm.add(new InfoStatus(msg, origin));
    }

    /**
     * Create a {@link WarnStatus} and forward it to the {@link StatusManager}.
     *
     * @param origin the object that originated the status (may be {@code null})
     * @param msg    the message (may be {@code null})
     *
     * @throws NullPointerException if the internal {@link StatusManager} is {@code null}
     */
    public void addWarn(Object origin, String msg) {
        sm.add(new WarnStatus(msg, origin));
    }

    /**
     * Create an {@link ErrorStatus} and forward it to the {@link StatusManager}.
     *
     * @param origin the object that originated the status (may be {@code null})
     * @param msg    the message (may be {@code null})
     *
     * @throws NullPointerException if the internal {@link StatusManager} is {@code null}
     */
    public void addError(Object origin, String msg) {
        sm.add(new ErrorStatus(msg, origin));
    }

    /**
     * Create an {@link ErrorStatus} that also contains a {@link Throwable}
     * and forward it to the {@link StatusManager}.
     *
     * @param origin    the object that originated the status (may be {@code null})
     * @param msg       the message (may be {@code null})
     * @param throwable the throwable to be attached (may be {@code null})
     *
     * @throws NullPointerException if the internal {@link StatusManager} is {@code null}
     */
    public void addError(Object origin, String msg, Throwable throwable) {
        sm.add(new ErrorStatus(msg, origin, throwable));
    }

    /**
     * Return the underlying {@link StatusManager}.  Mainly useful for testing
     * or advanced usage.
     *
     * @return the {@link StatusManager} supplied at construction time
     */
    public StatusManager getStatusManager() {
        return sm;
    }

//     @Test
//     void addInfoShouldCreateInfoStatusAndDelegateToStatusManager() {
//         // GIVEN
//         String message = "sample info message";
//         // WHEN
//         statusUtil.addInfo(caller, message);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertNotNull(captured, "StatusManager should receive a non‑null Status");
//         assertTrue(captured instanceof InfoStatus, "The created status should be an instance of InfoStatus");
//         InfoStatus infoStatus = (InfoStatus) captured;
//         assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the message passed to addInfo");
//         // The origin (caller) is stored in the InfoStatus; verify it matches.
//         assertEquals(caller, infoStatus.getOrigin(), "InfoStatus should retain the caller object");
//     }

//     @Test
//     void addInfoWithNullMessageShouldStillCreateInfoStatus() {
//         // GIVEN
//         String message = null;
//         // WHEN
//         statusUtil.addInfo(caller, message);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof InfoStatus, "Even a null message should result in an InfoStatus");
//         InfoStatus infoStatus = (InfoStatus) captured;
//         assertNull(infoStatus.getMessage(), "InfoStatus.getMessage() should be null when a null message is supplied");
//     }

//     @Test
//     void addInfoWithNullCallerShouldCreateInfoStatusWithNullOrigin() {
//         // GIVEN
//         String message = "msg with null caller";
//         // WHEN
//         statusUtil.addInfo(null, message);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         InfoStatus infoStatus = (InfoStatus) captor.getValue();
//         assertEquals(message, infoStatus.getMessage(), "Message must be preserved even when caller is null");
//         assertNull(infoStatus.getOrigin(), "Origin should be null when caller argument is null");
//     }

//     @ParameterizedTest(name = "[{index}] caller={0}, message={1}")
//     @MethodSource("basicInfoProvider")
//     void addInfoBasicFunctionality(Object caller, String message, String expectedMessage, boolean expectNullCaller) {
//         // WHEN
//         statusUtil.addInfo(caller, message);
//         // THEN – capture the Status passed to the mock StatusManager
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertNotNull(captured, "StatusManager should receive a non‑null Status");
//         assertTrue(captured instanceof InfoStatus, "The created status should be an instance of InfoStatus");
//         InfoStatus infoStatus = (InfoStatus) captured;
//         assertEquals(expectedMessage, infoStatus.getMessage(), "InfoStatus should contain the expected message");
//         if (expectNullCaller) {
//             assertNull(infoStatus.getOrigin(), "InfoStatus origin should be null when caller argument is null");
//         } else {
//             assertEquals(caller, infoStatus.getOrigin(), "InfoStatus should retain the supplied caller object");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] caller={0}, message={1} → NPE")
//     @MethodSource("nullManagerProvider")
//     void addInfoThrowsWhenStatusManagerIsNull(Object caller, String message) throws Exception {
//         // Arrange – create a StatusUtil with a mock, then null‑ify the internal field.
//         StatusUtil suWithNullManager = new StatusUtil(mockStatusManager);
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         // force the internal StatusManager to null
//         smField.set(suWithNullManager, null);
//         // Act & Assert – a NullPointerException must be thrown.
//         assertThrows(NullPointerException.class, () -> suWithNullManager.addInfo(caller, message), "When internal StatusManager is null, addInfo should throw NPE");
//     }
}