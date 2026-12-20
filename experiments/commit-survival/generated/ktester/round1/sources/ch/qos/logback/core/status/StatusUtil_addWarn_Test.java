package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addWarn_Test {

    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialize the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(statusManager);
    }

    /**
     * Supplies a matrix of caller / message combinations covering normal and edge cases.
     */
    private static Stream<Arguments> provideCallerAndMessage() {
        return Stream.of(// normal case
        Arguments.of(new Object(), "Normal warning message"), // null caller
        Arguments.of(null, "Warning with null caller"), // null message
        Arguments.of(new Object(), null), // both null
        Arguments.of(null, null));
    }

    @Test
    void addWarnShouldDelegateToStatusManagerWithWarnStatus() {
        // given
        Object caller = this;
        String warningMessage = "test warning";
        // when
        statusUtil.addWarn(caller, warningMessage);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        Status capturedStatus = captor.getValue();
        assertTrue(capturedStatus instanceof WarnStatus, "Status added by addWarn should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) capturedStatus;
        assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the message passed to addWarn");
        assertEquals(caller, warnStatus.getOrigin(), "WarnStatus should contain the caller object passed to addWarn");
    }

    /**
     * Verify that {@code addWarn} creates a {@link WarnStatus} with the supplied
     * caller and message and forwards it to {@link StatusManager#add(Status)}.
     */
    @ParameterizedTest(name = "[{index}] caller={0}, msg={1}")
    @MethodSource("provideCallerAndMessage")
    void addWarnDelegatesCorrectly(Object caller, String msg) {
        // when
        statusUtil.addWarn(caller, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof WarnStatus, "Status added by addWarn should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) captured;
        assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the exact message passed to addWarn");
        assertEquals(caller, warnStatus.getOrigin(), "WarnStatus should contain the exact caller object passed to addWarn");
    }

    /**
     * Empty‑string message should be stored unchanged.
     */
    @Test
    void addWarnWithEmptyMessage() {
        Object caller = new Object();
        String emptyMsg = "";
        statusUtil.addWarn(caller, emptyMsg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(emptyMsg, ws.getMessage(), "WarnStatus should preserve an empty string message");
        assertEquals(caller, ws.getOrigin(), "Origin should be the provided caller");
    }

    /**
     * Message containing a variety of special characters must be preserved verbatim.
     */
    @Test
    void addWarnWithSpecialCharacters() {
        String caller = "StringCaller";
        String specialMsg = "Message with special chars !@#$%^&*()_+[]{}|;:',.<>/?`~";
        statusUtil.addWarn(caller, specialMsg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(specialMsg, ws.getMessage(), "WarnStatus should retain all special characters");
        assertEquals(caller, ws.getOrigin(), "Origin should be the provided String caller");
    }

    /**
     * Very long message (10,000 'a' characters) must be handled without truncation.
     */
    @Test
    void addWarnWithVeryLongMessage() {
        Object caller = new Object();
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longMsg = sb.toString();
        statusUtil.addWarn(caller, longMsg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(10_000, ws.getMessage().length(), "WarnStatus should contain a message of length 10,000");
        assertTrue(ws.getMessage().chars().allMatch(ch -> ch == 'a'), "All characters in the message should be 'a'");
        assertEquals(caller, ws.getOrigin(), "Origin should be the provided caller");
    }

    /**
     * Verify that {@code addWarn} delegates to the protected {@code addStatus}
     * method exactly once. This uses a spy on {@link StatusUtil}.
     */
    @Test
    void addWarnInvokesAddStatusExactlyOnce() {
        // Create a real instance but spy on it
        StatusUtil real = new StatusUtil(statusManager);
        StatusUtil spy = spy(real);
        // Stub out addStatus to avoid calling the real StatusManager
        doNothing().when(spy).addStatus(any(Status.class));
        Object caller = new Object();
        String msg = "Normal warning for spy verification";
        // when
        spy.addWarn(caller, msg);
        // then
        verify(spy, times(1)).addStatus(argThat(status -> status instanceof WarnStatus && ((WarnStatus) status).getMessage().equals(msg) && ((WarnStatus) status).getOrigin() == caller));
    }

    /**
     * Negative test: when the internal {@link StatusManager} reference is {@code null},
     * calling {@code addWarn} should result in a {@link NullPointerException}.
     */
    @Test
    void addWarnThrowsNPEWhenStatusManagerIsNull() throws Exception {
        // Construct a StatusUtil with a non‑null manager, then replace it with null via reflection
        StatusUtil su = new StatusUtil(statusManager);
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        // inject null
        smField.set(su, null);
        Object caller = new Object();
        String msg = "Warning when StatusManager is null";
        assertThrows(NullPointerException.class, () -> su.addWarn(caller, msg), "Calling addWarn with a null internal StatusManager should throw NPE");
    }
}