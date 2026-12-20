package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_statusLevelAsString_Test {

    private TestServlet servlet;

    /**
     * Concrete test double for the abstract servlet base.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "Test Title";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return mock(StatusManager.class);
        }

        @Override
        public void printCSS(String localRef, PrintWriter output) {
            // no‑op for the purpose of this test
        }

        @Override
        public void printHeader(StringBuilder buf) {
            // no‑op for the purpose of this test
        }

        @Override
        public void printList(StringBuilder buf, StatusManager sm) {
            // no‑op for the purpose of this test
        }

        @Override
        protected void service(HttpServletRequest req, HttpServletResponse resp) {
            // no‑op for the purpose of this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
    }

    private static Stream<Arguments> statusLevelAsStringNormalCases() {
        return Stream.of(// INFO level
        Arguments.of(Status.INFO, "INFO"), // WARN level
        Arguments.of(Status.WARN, "<span class=\"warn\">WARN</span>"), // ERROR level
        Arguments.of(Status.ERROR, "<span class=\"error\">ERROR</span>"), // Unknown positive level
        Arguments.of(999, null), // Negative level
        Arguments.of(-1, null), // Very large level
        Arguments.of(9_999, null));
    }

    private static Stream<Arguments> exceptionThrowingStatusProvider() {
        return Stream.of(Arguments.of(RuntimeException.class), Arguments.of(IllegalArgumentException.class), // AssertionError extends Error, not RuntimeException, but we still test propagation
        Arguments.of(AssertionError.class));
    }

    @Test
    void statusLevelAsString_returnsInfoForInfoLevel() {
        // GIVEN
        Status infoStatus = new InfoStatus("info message", null);
        // WHEN
        String result = servlet.statusLevelAsString(infoStatus);
        // THEN
        assertEquals("INFO", result);
    }

    @Test
    void statusLevelAsString_returnsWarnSpanForWarnLevel() {
        // GIVEN
        Status warnStatus = new WarnStatus("warn message", null);
        // WHEN
        String result = servlet.statusLevelAsString(warnStatus);
        // THEN
        assertEquals("<span class=\"warn\">WARN</span>", result);
    }

    @Test
    void statusLevelAsString_returnsErrorSpanForErrorLevel() {
        // GIVEN
        Status errorStatus = new ErrorStatus("error message", null);
        // WHEN
        String result = servlet.statusLevelAsString(errorStatus);
        // THEN
        assertEquals("<span class=\"error\">ERROR</span>", result);
    }

    @Test
    void statusLevelAsString_returnsNullForUnknownLevel() {
        // GIVEN – a mock Status that reports an undefined level
        Status unknown = mock(Status.class);
        // not INFO/WARN/ERROR
        when(unknown.getEffectiveLevel()).thenReturn(999);
        // WHEN
        String result = servlet.statusLevelAsString(unknown);
        // THEN
        assertNull(result);
    }

    /**
     * Covers the four normal branches:
     * <ul>
     *   <li>INFO – returns plain string</li>
     *   <li>WARN – returns a span with class "warn"</li>
     *   <li>ERROR – returns a span with class "error"</li>
     *   <li>any other integer – returns {@code null}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: level={0} → expected={1}")
    @MethodSource("statusLevelAsStringNormalCases")
    void statusLevelAsString_normalCases(int effectiveLevel, String expected) {
        // GIVEN – a mock Status whose getEffectiveLevel() returns the supplied level
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(effectiveLevel);
        // WHEN
        String actual = servlet.statusLevelAsString(status);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void statusLevelAsString_nullStatus_throwsNullPointerException() {
        // GIVEN a null reference
        Status nullStatus = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.statusLevelAsString(nullStatus), "Calling statusLevelAsString with null should throw NPE");
    }

    /**
     * Verifies that any {@link RuntimeException} (or subclass) thrown by
     * {@code Status#getEffectiveLevel()} propagates unchanged.
     */
    @ParameterizedTest(name = "{index}: exception={0}")
    @MethodSource("exceptionThrowingStatusProvider")
    void statusLevelAsString_propagatesRuntimeException(Class<? extends RuntimeException> exceptionClass) {
        // GIVEN – a mock Status that throws the supplied exception when getEffectiveLevel() is called
        Status status = mock(Status.class);
        RuntimeException toThrow;
        try {
            toThrow = exceptionClass.getDeclaredConstructor(String.class).newInstance("simulated");
        } catch (Exception e) {
            // Fallback – should never happen for the supplied classes
            throw new RuntimeException(e);
        }
        when(status.getEffectiveLevel()).thenThrow(toThrow);
        // WHEN / THEN – the same exception type should be re‑thrown
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> servlet.statusLevelAsString(status));
        assertSame(toThrow, thrown, "The exception thrown by getEffectiveLevel() must propagate unchanged");
    }
}
