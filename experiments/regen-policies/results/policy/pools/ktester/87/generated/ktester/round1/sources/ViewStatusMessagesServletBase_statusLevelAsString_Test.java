package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_statusLevelAsString_Test {

    /**
     * Concrete servlet used for testing.
     */
    private ViewStatusMessagesServletBase servlet;

    /**
     * Minimal concrete implementation of the abstract servlet.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "test";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            return null;
        }
        // The other public methods are not needed for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
    }

    /**
     * Provides test data for {@link #statusLevelAsString_returnsExpectedString(int, String)}.
     *
     * @return a stream of arguments: effective level, expected string (or {@code null}).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> statusLevelProvider() {
        return Stream.of(// INFO level – plain text
        org.junit.jupiter.params.provider.Arguments.of(Status.INFO, "INFO"), // WARN level – wrapped in a span with class "warn"
        org.junit.jupiter.params.provider.Arguments.of(Status.WARN, "<span class=\"warn\">WARN</span>"), // ERROR level – wrapped in a span with class "error"
        org.junit.jupiter.params.provider.Arguments.of(Status.ERROR, "<span class=\"error\">ERROR</span>"), // Unknown level – should fall through and return null
        org.junit.jupiter.params.provider.Arguments.of(12345, null));
    }

    @Test
    void statusLevelAsString_returnsInfoForInfoLevel() {
        // GIVEN
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(Status.INFO);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("INFO", result);
    }

    @Test
    void statusLevelAsString_returnsWarnHtmlForWarnLevel() {
        // GIVEN
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(Status.WARN);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("<span class=\"warn\">WARN</span>", result);
    }

    @Test
    void statusLevelAsString_returnsErrorHtmlForErrorLevel() {
        // GIVEN
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(Status.ERROR);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals("<span class=\"error\">ERROR</span>", result);
    }

    @Test
    void statusLevelAsString_returnsNullForUnknownLevel() {
        // GIVEN
        Status status = mock(Status.class);
        // Use a level that is not INFO, WARN or ERROR.
        when(status.getEffectiveLevel()).thenReturn(Integer.MAX_VALUE);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertNull(result);
    }

    @ParameterizedTest(name = "effectiveLevel={0} → expected=\"{1}\"")
    @MethodSource("statusLevelProvider")
    void statusLevelAsString_returnsExpectedString(int effectiveLevel, String expected) {
        // GIVEN
        Status status = mock(Status.class);
        when(status.getEffectiveLevel()).thenReturn(effectiveLevel);
        // WHEN
        String result = servlet.statusLevelAsString(status);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void statusLevelAsString_throwsNPEWhenStatusIsNull() {
        // GIVEN
        Status nullStatus = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.statusLevelAsString(nullStatus), "Calling statusLevelAsString with a null Status should throw NPE");
    }
}
