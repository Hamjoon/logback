package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addError_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // class under test
    StatusUtil statusUtil;

    /**
     * Initialise a fresh {@link StatusUtil} instance before each test,
     * injecting the mocked {@link StatusManager}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The constructor that receives a StatusManager is used directly.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    /**
     * Verify that no unexpected interactions remain after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the mock is clean for the next test.
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Provides test data for the normal‑behaviour, null‑message, null‑throwable,
     * null‑caller and special‑character cases.
     *
     * Each {@link Arguments} contains:
     *   - the caller object (may be {@code null})
     *   - the message (may be {@code null})
     *   - the throwable (may be {@code null})
     *   - a description used only for readability of the test name.
     */
    private static Stream<Arguments> addErrorParameters() {
        return Stream.of(// Normal behaviour – all non‑null
        Arguments.of(new Object(), "Error occurred while processing", new IllegalArgumentException("Invalid argument"), "normal non‑null"), // Normal behaviour – null caller & null throwable
        Arguments.of(null, "Null caller test", null, "null caller & throwable"), // Null message handling
        Arguments.of(new Object(), null, new RuntimeException("runtime"), "null message"), // Null throwable with non‑null caller
        Arguments.of(new Object(), "Only message, no exception", null, "null throwable"), // Non‑null throwable with null caller
        Arguments.of(null, "Exception without caller", new IllegalStateException("state broken"), "null caller, non‑null throwable"), // Message containing special characters
        Arguments.of("StringCaller", "Error: \n\t[code=123] \u2603", new Exception("inner"), "special characters"), // Caller of a different type (String)
        Arguments.of("MyComponent", "String caller test", new NullPointerException(), "String caller"));
    }

    @Test
    void addErrorShouldCreateAndAddErrorStatus() {
        // given
        Object caller = this;
        String message = "something went wrong";
        Throwable throwable = new IllegalStateException("illegal state");
        // when
        statusUtil.addError(caller, message, throwable);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "The status added should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertSame(caller, errorStatus.getOrigin(), "ErrorStatus should contain the supplied caller as origin");
        assertSame(throwable, errorStatus.getThrowable(), "ErrorStatus should contain the supplied throwable");
    }

    @Test
    void addErrorWithNullThrowableShouldStillAddErrorStatus() {
        // given
        Object caller = this;
        String message = "null throwable test";
        Throwable throwable = null;
        // when
        statusUtil.addError(caller, message, throwable);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "The status added should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertSame(caller, errorStatus.getOrigin(), "ErrorStatus should contain the supplied caller as origin");
        assertNull(errorStatus.getThrowable(), "ErrorStatus should have a null throwable when none is supplied");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("addErrorParameters")
    void addErrorCreatesCorrectErrorStatus(Object caller, String msg, Throwable t, String _description) {
        // when
        statusUtil.addError(caller, msg, t);
        // then – capture the Status passed to the mocked StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "The status added should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        // verify that the fields of the created ErrorStatus match the inputs
        assertEquals(msg, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertSame(caller, errorStatus.getOrigin(), "ErrorStatus should contain the supplied caller as origin");
        assertSame(t, errorStatus.getThrowable(), "ErrorStatus should contain the supplied throwable");
    }

    @Test
    void addErrorWhenStatusManagerIsNullThrowsNPE() {
        // given – a StatusUtil without a StatusManager
        StatusUtil suWithoutManager = new StatusUtil((StatusManager) null);
        Object caller = new Object();
        String msg = "Test message";
        Throwable t = new Exception("test");
        // when / then – a NullPointerException is expected because addStatus
        // will try to delegate to a null StatusManager.
        assertThrows(NullPointerException.class, () -> suWithoutManager.addError(caller, msg, t), "addError should throw NPE when internal StatusManager is null");
    }
}
