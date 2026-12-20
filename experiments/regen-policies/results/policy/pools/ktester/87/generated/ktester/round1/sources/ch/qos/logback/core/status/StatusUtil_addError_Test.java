package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addError_Test {

    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    /**
     * Subclass of {@link StatusUtil} that deliberately throws from {@code addStatus}.
     */
    private static class ThrowingStatusUtil extends StatusUtil {

        ThrowingStatusUtil(StatusManager sm) {
            super(sm);
        }

        @Override
        public void addStatus(Status status) {
            throw new RuntimeException("addStatus failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the StatusUtil with the mocked StatusManager.
        // The constructor is assumed to exist (as used in the original scaffold).
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        clearInvocations(statusManager);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// fully populated arguments
        Arguments.of(new Object(), "Error occurred", new RuntimeException("root cause"), "non‑null caller, message and throwable"), // null caller
        Arguments.of(null, "Null caller test", new IllegalStateException("illegal state"), "null caller"), // null message
        Arguments.of(new Object(), null, new NullPointerException(), "null message"), // null throwable
        Arguments.of(new Object(), "Throwable is null", null, "null throwable"), // all null
        Arguments.of(null, null, null, "all arguments null"));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        // large 10 KB string consisting of 'a'
        StringBuilder sb = new StringBuilder(10000);
        for (int i = 0; i < 10000; i++) sb.append('a');
        String largeString = sb.toString();
        // multi‑line string with tabs and escaped quotes
        String multiLine = "Line1\nLine2\tTabbed \"quoted\"";
        // anonymous object with custom toString()
        Object customToString = new Object() {

            @Override
            public String toString() {
                return "CustomToString";
            }
        };
        // functional interface (lambda) as caller
        Supplier<String> supplierCaller = () -> "supplied";
        return Stream.of(// empty string message
        Arguments.of(new Object(), "", new IllegalArgumentException("empty message test"), "empty string message"), // special characters (newline, tab, quotes)
        Arguments.of(new Object(), multiLine, new RuntimeException("special chars"), "message with newline, tab and quotes"), // very long message (10 KB)
        Arguments.of(new Object(), largeString, new IllegalStateException("large payload"), "very long message (10 KB)"), // exception chain
        Arguments.of(new Object(), "Exception chain test", new Exception("top level", new IllegalArgumentException("root cause")), "exception with nested cause"), // caller is AtomicInteger
        Arguments.of(new AtomicInteger(5), "Caller is AtomicInteger", null, "AtomicInteger as caller"), // caller is anonymous object with overridden toString()
        Arguments.of(customToString, "Custom caller object", new NullPointerException(), "anonymous object with custom toString"), // caller is a functional interface instance
        Arguments.of(supplierCaller, "Functional interface caller", new IllegalArgumentException("func iface"), "functional interface as caller"), // Unicode character in message
        Arguments.of(null, "Message with Unicode \u2603", new Exception("unicode test"), "Unicode snowman in message"));
    }

    @Test
    void addErrorShouldCreateErrorStatusAndDelegateToStatusManager() {
        // given
        Object caller = new Object();
        String message = "something went wrong";
        Throwable throwable = new IllegalStateException("boom");
        // when
        statusUtil.addError(caller, message, throwable);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage(), "Message should be preserved");
        assertEquals(caller, errorStatus.getOrigin(), "Caller (origin) should be preserved");
        assertEquals(throwable, errorStatus.getThrowable(), "Throwable should be preserved");
    }

    @Test
    void addErrorWithNullThrowableShouldStillDelegateErrorStatus() {
        // given
        Object caller = new Object();
        String message = "null throwable test";
        // when
        statusUtil.addError(caller, message, null);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage());
        assertEquals(caller, errorStatus.getOrigin());
        assertNull(errorStatus.getThrowable(), "Throwable should be null when supplied as null");
    }

    /**
     * Executes a matrix of inputs where each argument (caller, message, throwable)
     * may be {@code null}. The test verifies that an {@link ErrorStatus} containing
     * exactly the supplied values is passed to {@link StatusManager#add(Status)}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicFunctionalityProvider")
    void addError_BasicFunctionality(Object caller, String msg, Throwable t, String description) {
        // when
        statusUtil.addError(caller, msg, t);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(msg, errorStatus.getMessage(), "Message should be preserved");
        assertEquals(caller, errorStatus.getOrigin(), "Caller (origin) should be preserved");
        assertEquals(t, errorStatus.getThrowable(), "Throwable should be preserved");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeCasesProvider")
    void addError_EdgeCases(Object caller, String msg, Throwable t, String description) {
        // when
        statusUtil.addError(caller, msg, t);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(1)).add(captor.capture());
        ErrorStatus errorStatus = (ErrorStatus) captor.getValue();
        // generic assertions for all edge cases
        assertEquals(caller, errorStatus.getOrigin(), "Caller should be stored unchanged");
        assertEquals(msg, errorStatus.getMessage(), "Message should be stored unchanged");
        assertEquals(t, errorStatus.getThrowable(), "Throwable should be stored unchanged");
        // Additional specific checks
        if (msg != null && msg.length() == 10000) {
            assertEquals(10000, msg.length(), "Message length must be 10 000");
            assertTrue(msg.chars().allMatch(ch -> ch == 'a'), "Message should consist only of 'a'");
        }
        if (msg != null && msg.contains("\u2603")) {
            assertTrue(msg.contains("\u2603"), "Unicode snowman must be present");
        }
    }

    @Test
    void addError_MultipleSuccessiveCalls() {
        // first invocation
        Object caller1 = new Object();
        String msg1 = "Duplicate addError call - first";
        RuntimeException ex1 = new RuntimeException("first");
        // second invocation
        Object caller2 = new Object();
        String msg2 = "Duplicate addError call - second";
        RuntimeException ex2 = new RuntimeException("second");
        // when
        statusUtil.addError(caller1, msg1, ex1);
        statusUtil.addError(caller2, msg2, ex2);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManager, times(2)).add(captor.capture());
        // first captured status
        ErrorStatus first = (ErrorStatus) captor.getAllValues().get(0);
        assertEquals(msg1, first.getMessage());
        assertEquals(caller1, first.getOrigin());
        assertEquals(ex1, first.getThrowable());
        // second captured status
        ErrorStatus second = (ErrorStatus) captor.getAllValues().get(1);
        assertEquals(msg2, second.getMessage());
        assertEquals(caller2, second.getOrigin());
        assertEquals(ex2, second.getThrowable());
    }

    @Test
    void addError_NullStatusManager_throwsNPE() {
        // Create a StatusUtil without initializing the internal StatusManager.
        // The field `sm` has package‑private visibility, so we can set it directly.
        StatusUtil utilWithNullManager = new StatusUtil((StatusManager) null);
        // Force the internal field to null in case the constructor does something else.
        utilWithNullManager.sm = null;
        Object caller = new Object();
        String msg = "any message";
        RuntimeException cause = new RuntimeException("cause");
        // The call should result in a NullPointerException because addStatus will try
        // to delegate to a null manager.
        assertThrows(NullPointerException.class, () -> utilWithNullManager.addError(caller, msg, cause), "addError should throw NPE when internal StatusManager is null");
    }

    @Test
    void addError_AddStatusExceptionIsPropagated() {
        // Use the throwing subclass with a mocked manager (the manager will never be used).
        ThrowingStatusUtil throwingUtil = new ThrowingStatusUtil(statusManager);
        Object caller = new Object();
        String msg = "propagation test";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> throwingUtil.addError(caller, msg, null), "addError must not swallow RuntimeException from addStatus");
        assertEquals("addStatus failure", thrown.getMessage(), "Exception message should be propagated unchanged");
    }
}
