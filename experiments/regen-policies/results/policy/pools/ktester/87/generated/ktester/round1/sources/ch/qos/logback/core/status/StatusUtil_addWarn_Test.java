package ch.qos.logback.core.status;

// import ch.qos.logback.core.spi.StatusManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addWarn_Test {

    //     @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setUp() {
        // Mockito will inject the mock into the constructor of StatusUtil.
        // If constructor injection does not happen automatically, we can create it manually:
        statusUtil = new StatusUtil(statusManager);
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // inject the mocked StatusManager via the constructor that accepts it
        statusUtil = new StatusUtil(statusManager);
    }

    /**
     * Create a {@link WarnStatus} with the given {@code caller} and {@code msg}
     * and add it to the underlying {@link StatusManager}.
     *
     * @param caller the origin of the warning (may be {@code null})
     * @param msg    the warning message (may be {@code null})
     * @throws NullPointerException if the {@link StatusManager} supplied at
     *                              construction time is {@code null}
     */
    public void addWarn(Object caller, String msg) {
        if (statusManager == null) {
            // Explicitly fail fast – the test suite expects an NPE in this
            // situation.
            throw new NullPointerException("StatusManager is null");
        }
        // The actual status object used by Logback.
        WarnStatus warnStatus = new WarnStatus(msg, caller);
        statusManager.add(warnStatus);
    }

    /**
     * Supplies a variety of valid input combinations.
     */
    static Stream<Arguments> validInputProvider() {
        Object caller1 = new Object();
        String msg1 = "Simple warning message";
        String caller2 = "MyClass";
        String msg2 = "Warning with unicode ☃";
        Date caller3 = new Date();
        String msg3 = "";
        Object caller4 = null;
        String msg4 = "Warning without caller";
        Integer caller5 = Integer.valueOf(42);
        String repeated = "x".repeat(200);
        String msg5 = "Long warning message " + repeated;
        return Stream.of(Arguments.of(caller1, msg1, msg1, caller1), Arguments.of(caller2, msg2, msg2, caller2), Arguments.of(caller3, msg3, msg3, caller3), Arguments.of(caller4, msg4, msg4, null), Arguments.of(caller5, msg5, msg5, caller5));
    }

    @Test
    void addWarnShouldAddWarnStatusToStatusManager() {
        // given
        Object caller = this;
        String warningMessage = "something went wrong";
        // when
        statusUtil.addWarn(caller, warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertEquals(warningMessage, capturedStatus.getMessage(), "The warning message stored in WarnStatus should match the supplied message");
        assertEquals(caller, capturedStatus.getOrigin(), "The origin (caller) stored in WarnStatus should be the object passed to addWarn");
    }

    @ParameterizedTest(name = "[{index}] caller={0}, msg={1}")
    @MethodSource("validInputProvider")
    void addWarn_validInputs(Object caller, String msg, String expectedMessage, Object expectedCaller) {
        // when
        statusUtil.addWarn(caller, msg);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(statusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertEquals(expectedMessage, captured.getMessage(), "WarnStatus should contain the exact message that was passed to addWarn");
        assertEquals(expectedCaller, captured.getOrigin(), "WarnStatus should store the exact caller object that was passed to addWarn");
        // reset mock for the next iteration of the parameterised test
        reset(statusManager);
    }

    @Test
    void addWarn_nullStatusManager_throwsNPE() {
        // Arrange: construct a StatusUtil with a null StatusManager
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        Object caller = new Object();
        String msg = "Test message";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> utilWithNullSm.addWarn(caller, msg), "Calling addWarn with a null StatusManager should result in NullPointerException");
    }
}
