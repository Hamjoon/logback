package ch.qos.logback.core.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addInfo_Test {

    /**
     * Mocked StatusManager that will receive the created Status objects.
     */
    @Mock
    StatusManager mockStatusManager;

    /**
     * Instance under test.
     */
    StatusUtil statusUtil;

    /**
     * Helper class whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    static class FaultyToString {
        @Override
        public String toString() {
            throw new RuntimeException("Faulty toString invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep tests independent.
        clearInvocations(mockStatusManager);
    }

    /**
     * Provides normal‑case inputs: various non‑null caller objects and regular messages.
     */
    static Stream<Arguments> normalCasesProvider() {
        return Stream.of(
                Arguments.of(new Object(), "Standard info message", "Standard info message", "non‑null caller (Object)"),
                Arguments.of("CallerString", "Message from a String caller", "Message from a String caller", "caller is a String"),
                Arguments.of(new Date(0L), "Timestamped info", "Timestamped info", "caller is a Date"),
                Arguments.of(new ArrayList<>(), "List based info", "List based info", "caller is an empty ArrayList")
        );
    }

    /**
     * Provides edge‑case inputs: null values, empty strings and a very long message.
     */
    static Stream<Arguments> edgeCasesProvider() {
        // 10k characters
        String longMessage = "X".repeat(10_000);
        return Stream.of(
                // null caller, non‑null message
                Arguments.of(null, "Info with null caller", "Info with null caller", null, "null caller, regular message"),
                // non‑null caller, null message
                Arguments.of(new Object(), null, null, new Object(), "non‑null caller, null message"),
                // both null
                Arguments.of(null, null, null, null, "both caller and message null"),
                // empty string message
                Arguments.of(new Object(), "", "", new Object(), "empty message string"),
                // very long message
                Arguments.of(new Object(), longMessage, longMessage, new Object(), "very long (10k) message")
        );
    }

    @Test
    void addInfoShouldDelegateToStatusManagerWithCorrectInfoStatus() {
        // GIVEN
        Object caller = this;
        String message = "sample info message";

        // WHEN
        statusUtil.addInfo(caller, message);

        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "The status added should be an instance of InfoStatus");

        InfoStatus infoStatus = (InfoStatus) captured;
        assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the supplied message");
        assertSame(caller, infoStatus.getOrigin(), "InfoStatus should reference the supplied caller object");
    }

    @Test
    void addInfoWithNullMessageShouldStillCreateInfoStatus() {
        // GIVEN
        Object caller = this;
        String message = null;

        // WHEN
        statusUtil.addInfo(caller, message);

        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus infoStatus = (InfoStatus) captured;

        assertNull(infoStatus.getMessage(), "InfoStatus should preserve a null message");
        assertSame(caller, infoStatus.getOrigin());
    }

    @Test
    void addInfoWithNullCallerShouldStillCreateInfoStatus() {
        // GIVEN
        Object caller = null;
        String message = "msg";

        // WHEN
        statusUtil.addInfo(caller, message);

        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus infoStatus = (InfoStatus) captured;

        assertEquals(message, infoStatus.getMessage());
        assertNull(infoStatus.getOrigin(), "InfoStatus should preserve a null caller reference");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCasesProvider")
    void addInfo_NormalCases(Object caller, String msg, String expectedMsg, String description) {
        // WHEN
        statusUtil.addInfo(caller, msg);

        // THEN – capture the status passed to the mock manager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus, "The added status must be an instance of InfoStatus");

        InfoStatus info = (InfoStatus) captured;
        assertEquals(expectedMsg, info.getMessage(), "InfoStatus should contain the supplied message");
        assertSame(caller, info.getOrigin(), "InfoStatus should preserve the exact caller instance");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("edgeCasesProvider")
    void addInfo_EdgeAndNullCases(Object caller, String msg, String expectedMsg, Object expectedCaller, String description) {
        // WHEN
        statusUtil.addInfo(caller, msg);

        // THEN – verify the created InfoStatus
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus, "Expected an InfoStatus to be added");

        InfoStatus info = (InfoStatus) captured;
        assertEquals(expectedMsg, info.getMessage(), "Message stored in InfoStatus does not match expectation");
        assertSame(expectedCaller, info.getOrigin(), "Caller stored in InfoStatus does not match expectation");
    }

    @Test
    @DisplayName("addInfo throws NullPointerException when internal StatusManager is null")
    void addInfo_Exception_NullStatusManager() {
        // GIVEN – a StatusUtil with a null internal manager
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);

        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> utilWithNullSm.addInfo(new Object(), "normal message"),
                "Expected NPE because the internal StatusManager is null");
    }

    @Test
    @DisplayName("addInfo propagates RuntimeException thrown by caller.toString()")
    void addInfo_Exception_CallerToStringThrows() {
        // GIVEN
        FaultyToString faulty = new FaultyToString();

        // WHEN / THEN – the exception is expected to bubble up from addInfo
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> statusUtil.addInfo(faulty, "any message"),
                "Expected RuntimeException from caller.toString()");
        assertEquals("Faulty toString invoked", ex.getMessage(),
                "Exception message should match the one thrown by toString()");
    }

    @Test
    @Disabled("Running this test would exhaust the JVM heap on typical CI agents. " +
            "It demonstrates the expected behaviour when an OOM occurs.")
    @DisplayName("addInfo fails with OutOfMemoryError for an extremely large message")
    void addInfo_Exception_OutOfMemory() {
        // NOTE: This test is intentionally disabled. Creating a string of size
        // Integer.MAX_VALUE / 2 would normally cause an OOM on most environments.
        // The test documents the expected contract: an OOM propagates out of addInfo.
        // GIVEN – a huge message (practically impossible to allocate safely)
        String hugeMessage = new String(new char[Integer.MAX_VALUE / 2]);

        // WHEN / THEN
        assertThrows(OutOfMemoryError.class,
                () -> statusUtil.addInfo(new Object(), hugeMessage),
                "Expected OutOfMemoryError due to massive message allocation");
    }
}