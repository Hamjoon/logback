package ch.qos.logback.core.status;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_statusLevelAsString_Test {

    private TestServlet servlet;

    /**
     * Concrete subclass used only for testing the protected/package‑private behaviour.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            // not needed for these tests
            return null;
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            // not needed for these tests
            return null;
        }

        @Override
        public void printCSS(String localRef, java.io.PrintWriter output) {
            // no‑op for tests
        }

        @Override
        public void printHeader(StringBuilder buf) {
            // no‑op for tests
        }

        @Override
        public void printList(StringBuilder buf, StatusManager sm) {
            // no‑op for tests
        }

        @Override
        protected void service(HttpServletRequest req, HttpServletResponse resp) {
            // no‑op for tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
    }

    /**
     * Supplies the effective levels together with the expected string representation.
     * The undefined level (e.g., 999) should trigger the default {@code null} return.
     */
    private static Stream<Arguments> provideEffectiveLevels() {
        return Stream.of(arguments(Status.INFO, "INFO"), arguments(Status.WARN, "<span class=\"warn\">WARN</span>"), arguments(Status.ERROR, "<span class=\"error\">ERROR</span>"), // undefined level
        arguments(999, null));
    }

    @Test
    void statusLevelAsString_returnsInfoForInfoLevel(@Mock Status status) {
        // GIVEN
        when(status.getEffectiveLevel()).thenReturn(Status.INFO);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("INFO", result);
    }

    @Test
    void statusLevelAsString_returnsWarnSpanForWarnLevel(@Mock Status status) {
        // GIVEN
        when(status.getEffectiveLevel()).thenReturn(Status.WARN);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("<span class=\"warn\">WARN</span>", result);
    }

    @Test
    void statusLevelAsString_returnsErrorSpanForErrorLevel(@Mock Status status) {
        // GIVEN
        when(status.getEffectiveLevel()).thenReturn(Status.ERROR);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("<span class=\"error\">ERROR</span>", result);
    }

    @Test
    void statusLevelAsString_returnsNullForUnknownLevel(@Mock Status status) {
        // GIVEN
        // a value not covered by the switch
        when(status.getEffectiveLevel()).thenReturn(-1);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertNull(result);
    }

    /**
     * Parameterized test covering the three defined levels (INFO, WARN, ERROR) and an
     * undefined level. The expected HTML string (or {@code null}) is asserted for each case.
     */
    @ParameterizedTest(name = "statusLevelAsString returns \"{2}\" for level {0}")
    @MethodSource("provideEffectiveLevels")
    void statusLevelAsString_returnsExpectedString(int effectiveLevel, String expected) {
        // GIVEN: a mocked Status that returns the supplied effective level
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(effectiveLevel);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals(expected, result);
    }

    /**
     * Verifies that a {@code null} argument leads to a {@link NullPointerException},
     * because the method dereferences the argument without a null‑check.
     */
    @Test
    void statusLevelAsString_nullStatus_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> servlet.statusLevelAsString(null));
    }

    /**
     * Ensures that any runtime exception thrown by {@code Status#getEffectiveLevel()}
     * is propagated unchanged.
     */
    @Test
    void statusLevelAsString_statusThrowsException_propagatesException() {
        // GIVEN: a mock that throws an IllegalStateException when getEffectiveLevel() is called
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> servlet.statusLevelAsString(status));
    }
}
