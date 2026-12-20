package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addError_Test {

    @Mock
    StatusManager // injected by Mockito
    mockStatusManager;

    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Assume StatusUtil has a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep tests independent.
        clearInvocations(mockStatusManager);
    }

    /**
     * Supplies the argument matrix for {@link #addError_VariousInputs_DelegatesCorrectErrorStatus}.
     */
    private static Stream<Arguments> provideAddErrorCases() {
        return Stream.of(// 1. Normal operation – all non‑null
        Arguments.of(new Object(), "All good", new RuntimeException("boom")), // 2. Null caller
        Arguments.of(null, "Null caller", new IllegalArgumentException()), // 3. Null message
        Arguments.of(new Object(), null, new IllegalStateException()), // 4. Null throwable
        Arguments.of(new Object(), "No throwable", null), // 5. All arguments null
        Arguments.of(null, null, null));
    }

    @Test
    void addErrorShouldCreateErrorStatusAndAddItToStatusManager() {
        // given
        Object caller = new Object();
        String message = "something went wrong";
        Throwable throwable = new IllegalArgumentException("bad argument");
        // when
        statusUtil.addError(caller, message, throwable);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage(), "ErrorStatus message should match");
        assertEquals(caller, errorStatus.getOrigin(), "ErrorStatus origin should match the caller");
        assertEquals(throwable, errorStatus.getThrowable(), "ErrorStatus throwable should be the one supplied");
    }

    @Test
    void addErrorWithNullThrowableShouldStillAddErrorStatus() {
        // given
        Object caller = new Object();
        String message = "null throwable test";
        Throwable throwable = null;
        // when
        statusUtil.addError(caller, message, throwable);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage(), "ErrorStatus message should match");
        assertEquals(caller, errorStatus.getOrigin(), "ErrorStatus origin should match the caller");
        assertNull(errorStatus.getThrowable(), "ErrorStatus throwable should be null when supplied null");
    }

    /**
     * Parameterized test that covers the full matrix of inputs described in the
     * JSON test case specification.
     *
     * <ul>
     *   <li>All arguments non‑null</li>
     *   <li>Null caller</li>
     *   <li>Null message</li>
     *   <li>Null throwable</li>
     *   <li>All arguments null</li>
     * </ul>
     *
     * For each combination we assert that an {@link ErrorStatus} is created
     * and that its {@code getMessage()}, {@code getOrigin()} and
     * {@code getThrowable()} return the exact values that were passed to
     * {@code addError}.
     */
    @ParameterizedTest(name = "{index} => caller={0}, msg={1}, throwable={2}")
    @MethodSource("provideAddErrorCases")
    void addError_VariousInputs_DelegatesCorrectErrorStatus(Object caller, String msg, Throwable t) {
        // WHEN: invoke the method under test
        statusUtil.addError(caller, msg, t);
        // THEN: verify that StatusManager.add was called exactly once with an ErrorStatus
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        // The three getters must reflect the arguments supplied to addError
        assertEquals(msg, errorStatus.getMessage(), "ErrorStatus message should match the supplied msg argument");
        assertEquals(caller, errorStatus.getOrigin(), "ErrorStatus origin should match the supplied caller argument");
        assertEquals(t, errorStatus.getThrowable(), "ErrorStatus throwable should match the supplied throwable argument");
    }
}
