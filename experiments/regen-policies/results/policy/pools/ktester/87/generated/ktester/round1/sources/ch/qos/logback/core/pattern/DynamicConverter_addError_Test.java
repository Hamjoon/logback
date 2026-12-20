package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_Test {

    private TestDynamicConverter converter;

    /**
     * Holds the internal {@code ContextAwareBase} instance of the converter.
     */
    private Object cabInstance;

    /**
     * Direct access to the mutable status list inside {@code ContextAwareBase}.
     */
    @SuppressWarnings("unchecked")
    private List<Status> statusList;

    /**
     * Minimal concrete subclass of {@link DynamicConverter} required for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // conversion is irrelevant for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // fresh converter for every test
        converter = new TestDynamicConverter();
        // IMPORTANT: give the converter a Context so that its internal
        // ContextAwareBase (the 'cab' field) gets a non‑null StatusManager.
        // Without a Context the call to addError() would delegate to a
        // ContextAwareBase whose statusManager is null, causing NPEs in the test.
        converter.setContext(new ContextBase());
        // obtain the private field 'cab' from DynamicConverter
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabInstance = cabField.get(converter);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
        cabInstance = null;
    }

    /**
     * Provides all test data defined in the specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the message to pass to {@code addError}</li>
     *   <li>a description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> errorMessageProvider() {
        return Stream.of(// ---- basic delegation tests ----
        Arguments.of("Simple error message", "normal non‑null message"), Arguments.of("", "empty string"), Arguments.of(null, "null reference"), Arguments.of("Error with special chars !@#$%^&*()_+-=[]{}|;':\",.<>/?", "special characters"), Arguments.of("A very long error message ".repeat(50), "very long message"), // ---- whitespace handling ----
        Arguments.of("   leading spaces", "leading whitespace"), Arguments.of("trailing spaces   ", "trailing whitespace"), Arguments.of("   both   ", "both leading and trailing whitespace"));
    }

    @Test
    @DisplayName("addError(String) should not throw when called")
    void addErrorDoesNotThrow() {
        String errorMessage = "sample error message";
        assertDoesNotThrow(() -> converter.addError(errorMessage), "addError should execute without throwing any exception");
    }

    @ParameterizedTest(name = "[{index}] addError with message: \"{0}\" ({1})")
    @MethodSource("errorMessageProvider")
    @DisplayName("addError(String) delegates correctly to ContextAwareBase")
    void addErrorDelegatesCorrectly(String msg, String _description) {
        // when
        assertDoesNotThrow(() -> converter.addError(msg), "addError should never throw, even for null or empty messages");
        // then – retrieve the statuses that have been recorded
        ContextAwareBase cab = (ContextAwareBase) cabInstance;
        List<Status> statuses = cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size(), "ContextAwareBase should contain exactly one Status after addError");
        Status status = statuses.get(0);
        assertEquals(Status.ERROR, status.getLevel(), "The recorded Status must have level ERROR");
        // Message handling – null is allowed, otherwise must be equal verbatim
        if (msg == null) {
            assertNull(status.getMessage(), "When a null message is supplied, the stored Status message should be null");
        } else {
            assertEquals(msg, status.getMessage(), "The stored Status message must match the supplied message exactly");
        }
    }
}
