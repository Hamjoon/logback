package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AsyncAppenderBase_detachAppender_2_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
        // optional: add a status listener to help debugging failures
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("myList");
        listAppender.start();
        // Attach the appender so that detachAppender(String) has something to remove
        asyncAppender.addAppender(listAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leakage
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // Stop the attached appender as well (it is stopped by asyncAppender.stop()
        // but we stop it explicitly for safety)
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Print any status messages that might have been collected during the tests
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
    }

    /**
     * Supplies {@code null} and {@code ""} as invalid names.
     */
    private static Stream<Arguments> invalidNameProvider() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""));
    }

    @Test
    void detachExistingAppenderReturnsTrueAndRemovesAppender() {
        // Given: the async appender already has an attached appender named "myList"
        assertNotNull(asyncAppender.getAppender("myList"), "Appender should be present before detach");
        // When: we detach the appender by name
        boolean result = asyncAppender.detachAppender("myList");
        // Then: the method returns true
        assertTrue(result, "detachAppender should return true for an existing appender");
        // And: the appender is no longer reachable via the public API
        assertNull(asyncAppender.getAppender("myList"), "Appender should be removed after detach");
        assertFalse(asyncAppender.isAttached(listAppender), "isAttached should be false after detach");
    }

    @Test
    void detachNonExistingAppenderReturnsFalseAndLeavesStateUnchanged() {
        // Given: a name that has not been attached
        String unknownName = "unknown";
        // Ensure the unknown name is indeed not present
        assertNull(asyncAppender.getAppender(unknownName));
        // When: we attempt to detach a non‑existing appender
        boolean result = asyncAppender.detachAppender(unknownName);
        // Then: the method returns false
        assertFalse(result, "detachAppender should return false when the appender does not exist");
        // And: the previously attached appender is still present
        assertNotNull(asyncAppender.getAppender("myList"), "Existing appender should remain after a failed detach");
        assertTrue(asyncAppender.isAttached(listAppender), "Existing appender should still be attached");
    }

    @Test
    void detachAppenderDoesNotThrowWhenCalledMultipleTimes() {
        // First detach succeeds
        assertTrue(asyncAppender.detachAppender("myList"));
        // Second detach for the same name should simply return false, not throw
        assertFalse(asyncAppender.detachAppender("myList"));
    }

    /**
     * Parameterized test for invalid names (null or empty string).
     * According to the contract, {@code detachAppender} should safely return {@code false}
     * and leave the internal state unchanged.
     */
    @ParameterizedTest(name = "detachAppender({0}) → expected false")
    @MethodSource("invalidNameProvider")
    void detachAppenderWithInvalidName_ReturnsFalse(String name) {
        // Pre‑condition: the known appender is attached
        assertTrue(asyncAppender.isAttached(listAppender));
        // When
        boolean result = asyncAppender.detachAppender(name);
        // Then
        assertFalse(result, "detachAppender should return false for null or empty name");
        // The original appender must still be present
        assertTrue(asyncAppender.isAttached(listAppender), "Existing appender must remain attached after invalid detach attempt");
    }

    /**
     * Detach one appender when multiple appenders are attached.
     * After detaching the second appender, the first one must stay attached.
     */
    @Test
    void detachOneOfMultipleAppenders() {
        // Arrange: add a second appender (which will be ignored)
        ListAppender<Integer> secondAppender = new ListAppender<>();
        secondAppender.setContext(context);
        secondAppender.setName("SECOND_APPENDER");
        secondAppender.start();
        asyncAppender.addAppender(secondAppender);
        // Verify that only the first appender is attached
        assertTrue(asyncAppender.isAttached(listAppender), "FIRST_APPENDER should be attached");
        assertFalse(asyncAppender.isAttached(secondAppender), "SECOND_APPENDER should NOT be attached (AsyncAppenderBase allows only one)");
        // Act: attempt to detach the second appender by name
        boolean result = asyncAppender.detachAppender("SECOND_APPENDER");
        // Assert: detach should fail because the second appender was never attached
        assertFalse(result, "detachAppender should return false for a non‑existent second appender");
        // The first appender must remain attached
        assertTrue(asyncAppender.isAttached(listAppender), "FIRST_APPENDER must remain attached");
    }

    /**
     * Detach an appender that has already been removed.
     * The first call succeeds, the second call must return {@code false}
     * without throwing any exception.
     */
    @Test
    void detachAfterAlreadyDetached() {
        // First detach succeeds
        assertTrue(asyncAppender.detachAppender("myList"), "First detach should succeed");
        // Second attempt should simply return false
        assertFalse(asyncAppender.detachAppender("myList"), "Second detach of the same name should return false");
    }

    /**
     * Detach when the async appender has never had any appenders attached.
     * The method should return {@code false} and not affect internal state.
     */
    @Test
    void detachWhenNoAppendersAttached() {
        // Create a fresh AsyncAppenderBase with no attached appenders
        AsyncAppenderBase<Integer> emptyAsyncAppender = new AsyncAppenderBase<>();
        emptyAsyncAppender.setContext(context);
        // No call to addAppender()
        // Act
        boolean result = emptyAsyncAppender.detachAppender("ANY_APPENDER");
        // Assert
        assertFalse(result, "detachAppender should return false when no appenders are attached");
    }
}
