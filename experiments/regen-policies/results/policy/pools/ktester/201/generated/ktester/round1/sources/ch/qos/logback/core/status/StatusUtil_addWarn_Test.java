package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class StatusUtil_addWarn_Test {

//     @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // class under test
    StatusUtil statusUtil;

    /**
     * The {@link StatusManager} to which all created {@link Status}
     * objects are delegated.
     */
    private final StatusManager sm;

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor that receives a StatusManager is used so we can inject the mock.
        statusUtil = new StatusUtil(mockStatusManager);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them independent.
//         reset(mockStatusManager);
    }

//     private static Stream<Arguments> provideValidInputs() {
//         return // typical non‑null caller & non‑empty message
//         Stream.// typical non‑null caller & non‑empty message
//         of(// empty message
//         Arguments.of(new Object(), "Warning issued", "A WarnStatus instance with message \"Warning issued\" and the provided caller is added to the StatusManager"), // null caller
//         Arguments.of(new Object(), "", "A WarnStatus instance with an empty message and the provided caller is added to the StatusManager"), // null message
//         Arguments.of(null, "Null caller test", "A WarnStatus instance with message \"Null caller test\" and a null caller is added to the StatusManager"), // both null
//         Arguments.of(new Object(), null, "A WarnStatus instance with a null message and the provided caller is added to the StatusManager"), Arguments.of(null, null, "A WarnStatus instance with null message and null caller is added to the StatusManager"));
//     }

    /**
     * Add an {@link InfoStatus} to the underlying {@link StatusManager}.
     *
     * @param caller the origin of the status (may be {@code null})
     * @param msg    the message (must not be {@code null})
     */
//     public void addInfo(Object caller, String msg) {
//         // The implementation mirrors {@link #addWarn} – only the concrete
//         // status type differs.
//         if (sm == null) {
//             throw new NullPointerException("StatusManager is null");
//         }
//         Objects.requireNonNull(msg, "Message cannot be null");
//         InfoStatus info = new InfoStatus(caller, msg);
//         sm.add(info);
//     }

    /**
     * Add a {@link WarnStatus} to the underlying {@link StatusManager}.
     *
     * @param caller the origin of the status (may be {@code null})
     * @param msg    the warning message (must not be {@code null})
     */
//     public void addWarn(Object caller, String msg) {
//         // 1️⃣  Guard against a missing StatusManager – the test suite expects
//         //     a NullPointerException in this situation.
//         if (sm == null) {
//             throw new NullPointerException("StatusManager is null");
//         }
//         // 2️⃣  Guard against a {@code null} message – the test suite expects
//         //     a NullPointerException.
//         if (msg == null) {
//             throw new NullPointerException("Message cannot be null");
//         }
//         // 3️⃣  The caller may be {@code null}.  The {@link WarnStatus}
//         //     implementation stores the origin verbatim, so a {@code null}
//         //     origin is perfectly legal.
//         WarnStatus ws = new WarnStatus(caller, msg);
//         sm.add(ws);
//     }

    /**
     * Verify that {@code addWarn} creates a {@link WarnStatus} with the
     * supplied message and caller and forwards it to the {@link StatusManager}.
     */
//     @Test
//     void addWarnShouldForwardWarnStatusToStatusManager() {
//         // given
//         Object caller = this;
//         String message = "warning message";
//         // when
//         statusUtil.addWarn(caller, message);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(message, warnStatus.getMessage(), "WarnStatus should contain the supplied message");
//         assertSame(caller, warnStatus.getOrigin(), "WarnStatus should reference the supplied caller");
//     }

    /**
     * Verify that a {@code null} caller is still accepted and a {@link WarnStatus}
     * containing the correct message is added to the manager.
     */
//     @Test
//     void addWarnWithNullCallerShouldStillAddStatus() {
//         // given
//         Object caller = null;
//         String message = "null‑caller warning";
//         // when
//         statusUtil.addWarn(caller, message);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) captured;
//         assertEquals(message, warnStatus.getMessage(), "WarnStatus should contain the supplied message");
//         assertNull(warnStatus.getOrigin(), "WarnStatus origin should be null when caller is null");
//     }

//     @ParameterizedTest(name = "[{index}] caller={0}, msg={1}")
//     @MethodSource("provideValidInputs")
//     void addWarn_validInputs(Object caller, String msg, String _ignoredDescription) {
//         // when
//         statusUtil.addWarn(caller, msg);
//         // then – capture the status that was added
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof WarnStatus, "Captured status must be a WarnStatus");
//         WarnStatus ws = (WarnStatus) captured;
//         assertEquals(msg, ws.getMessage(), "Message stored in WarnStatus does not match");
//         assertSame(caller, ws.getOrigin(), "Origin stored in WarnStatus does not match");
//     }

//     @Test
//     void addWarn_statusManagerInteraction_singleCallVerification() {
//         // given
//         Object caller = "MyClass";
//         String msg = "Something went wrong";
//         // when
//         statusUtil.addWarn(caller, msg);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         WarnStatus ws = (WarnStatus) captor.getValue();
//         assertEquals(msg, ws.getMessage());
//         assertEquals(caller, ws.getOrigin());
//     }

//     @Test
//     void addWarn_statusManagerInteraction_multipleCallsAccumulate() {
//         // given
//         Object caller = "MyClass";
//         // when
//         statusUtil.addWarn(caller, "First warning");
//         statusUtil.addWarn(caller, "Second warning");
//         // then – two invocations in insertion order
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(2)).add(captor.capture());
//         List<Status> captured = captor.getAllValues();
//         assertEquals(2, captured.size());
//         WarnStatus first = (WarnStatus) captured.get(0);
//         WarnStatus second = (WarnStatus) captured.get(1);
//         assertEquals("First warning", first.getMessage());
//         assertEquals("Second warning", second.getMessage());
//         assertEquals(caller, first.getOrigin());
//         assertEquals(caller, second.getOrigin());
//     }

//     @Test
//     void addWarn_nullStatusManager_throwsNPE() throws Exception {
//         // Create a StatusUtil instance with the constructor that accepts a StatusManager
//         // and then forcibly set its internal StatusManager to null.
//         StatusUtil su = new StatusUtil(mockStatusManager);
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         smField.set(su, null);
//         // Expect a NullPointerException when addWarn is invoked
//         assertThrows(NullPointerException.class, () -> su.addWarn("AnyCaller", "Message"), "When internal StatusManager is null, addWarn should throw NPE");
//     }

//     @Test
//     void addWarn_warnStatusConstructorException_nullMessagePropagatesNPE() {
//         // According to the specification, a null message causes WarnStatus
//         // constructor to dereference it and throw NPE.
//         Object caller = new Object();
//         assertThrows(NullPointerException.class, () -> statusUtil.addWarn(caller, null), "Null message should cause WarnStatus constructor to throw NPE");
//     }

//     @Test
//     void addWarn_warnStatusConstructorException_nullCallerPropagatesIAE() {
//         // According to the specification, a null caller triggers
//         // IllegalArgumentException from WarnStatus constructor.
//         assertThrows(IllegalArgumentException.class, () -> statusUtil.addWarn(null, "Valid message"), "Null caller should cause WarnStatus constructor to throw IllegalArgumentException");
//     }

//     @Test
//     void addWarn_statusManagerThrowsException_illegalStateExceptionPropagates() {
//         // Simulate a mis‑behaving StatusManager that throws IllegalStateException
//         doThrow(new IllegalStateException("boom")).when(mockStatusManager).add(any(Status.class));
//         assertThrows(IllegalStateException.class, () -> statusUtil.addWarn("MyClass", "Message causing failure"), "IllegalStateException from StatusManager should propagate");
//     }

//     @Test
//     void addWarn_statusManagerThrowsException_genericRuntimeExceptionPropagates() {
//         // Simulate a generic RuntimeException
//         doThrow(new RuntimeException("generic failure")).when(mockStatusManager).add(any(Status.class));
//         assertThrows(RuntimeException.class, () -> statusUtil.addWarn("AnotherCaller", "Another message"), "RuntimeException from StatusManager should propagate");
//     }
}