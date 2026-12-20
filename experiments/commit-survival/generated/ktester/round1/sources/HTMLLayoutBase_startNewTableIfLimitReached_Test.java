package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_startNewTableIfLimitReached_Test {

    private TestHTMLLayout layout;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for these tests.
            return Collections.emptyMap();
        }

        // The abstract method from Layout that must be implemented.
        @Override
        public String doLayout(Object event) {
            // For the purpose of these tests the actual layout content is irrelevant.
            // Returning an empty string satisfies the contract.
            return "";
        }
    }

    private static class TestCase {

        final long counterValue;

        final StringBuilder sbInit;

        // what must appear at the start of the result when limit is reached
        final String expectedPrefix;

        // true if we expect the method to append fragments
        final boolean limitReached;

        final String description;

        TestCase(long counterValue, StringBuilder sbInit, String expectedPrefix, boolean limitReached, String description) {
            this.counterValue = counterValue;
            this.sbInit = sbInit;
            this.expectedPrefix = expectedPrefix;
            this.limitReached = limitReached;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
    }

    private static Stream<TestCase> provideTestCases() {
        // Helper to build the expected prefix (the mandatory fragments) as a single string.
        String mandatoryPrefix = "</table>" + CoreConstants.LINE_SEPARATOR + "<p></p>" + "<table cellspacing=\"0\">" + CoreConstants.LINE_SEPARATOR;
        return Stream.of(// Counter exactly at limit, empty StringBuilder
        new TestCase(CoreConstants.TABLE_ROW_LIMIT, new StringBuilder(), mandatoryPrefix, true, "Counter exactly at limit, empty StringBuilder"), // Counter greater than limit, empty StringBuilder
        new TestCase(CoreConstants.TABLE_ROW_LIMIT + 5, new StringBuilder(), mandatoryPrefix, true, "Counter greater than limit, empty StringBuilder"), // Counter negative, empty StringBuilder
        new TestCase(-1, new StringBuilder(), "", false, "Negative counter, no new table"), // Counter zero, empty StringBuilder
        new TestCase(0, new StringBuilder(), "", false, "Zero counter, no new table"), // Counter just below limit with pre‑filled content
        new TestCase(CoreConstants.TABLE_ROW_LIMIT - 1, new StringBuilder("<tr><td>row</td></tr>"), "<tr><td>row</td></tr>", false, "Counter just below limit with prefilled StringBuilder"), // Counter at limit with pre‑filled content
        new TestCase(CoreConstants.TABLE_ROW_LIMIT, new StringBuilder("<tr><td>previous</td></tr>"), "<tr><td>previous</td></tr>" + mandatoryPrefix, true, "Counter at limit with prefilled StringBuilder"), // Counter at Long.MAX_VALUE
        new TestCase(Long.MAX_VALUE, new StringBuilder(), mandatoryPrefix, true, "Counter at Long.MAX_VALUE"));
    }

    @Test
    void whenCounterBelowLimit_thenNothingIsAppended() {
        // Arrange
        layout.counter = CoreConstants.TABLE_ROW_LIMIT - 1;
        StringBuilder sb = new StringBuilder();
        // Act
        layout.startNewTableIfLimitReached(sb);
        // Assert
        assertEquals(0, sb.length(), "StringBuilder should remain unchanged when counter is below the limit");
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.counter, "Counter must stay unchanged when below the limit");
    }

    @Test
    void whenCounterAtOrAboveLimit_thenTableIsClosedAndNewOneStarted() {
        // Arrange
        // trigger the limit branch
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // Act
        layout.startNewTableIfLimitReached(sb);
        // Assert – counter reset
        assertEquals(0, layout.counter, "Counter must be reset to 0 after reaching the limit");
        // Assert – expected fragments are present in the correct order
        String result = sb.toString();
        int idxCloseTable = result.indexOf("</table>");
        assertTrue(idxCloseTable >= 0, "Result must contain closing </table> tag");
        int idxLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxCloseTable);
        assertTrue(idxLineSep >= 0, "Result must contain a line separator after </table>");
        int idxParagraph = result.indexOf("<p></p>", idxLineSep);
        assertTrue(idxParagraph >= 0, "Result must contain an empty paragraph after the line separator");
        int idxOpenTable = result.indexOf("<table cellspacing=\"0\">", idxParagraph);
        assertTrue(idxOpenTable >= 0, "Result must start a new table after the paragraph");
        int idxSecondLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxOpenTable);
        assertTrue(idxSecondLineSep >= 0, "Result must contain a line separator after the opening <table> tag");
        // We deliberately do not assert the exact header row content because it
        // is produced by a private helper method whose implementation is not part
        // of this test's concern.
    }

    @Test
    void whenCounterAtLimit_thenTableIsClosedAndNewOneStarted() {
        // Arrange
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // Act
        layout.startNewTableIfLimitReached(sb);
        // Assert – counter reset
        assertEquals(0, layout.counter, "Counter must be reset to 0 after reaching the limit");
        // Assert – mandatory HTML fragments are present and in order
        String result = sb.toString();
        int idxCloseTable = result.indexOf("</table>");
        assertTrue(idxCloseTable >= 0, "Result must contain closing </table> tag");
        int idxLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxCloseTable);
        assertTrue(idxLineSep >= 0, "Result must contain a line separator after </table>");
        int idxParagraph = result.indexOf("<p></p>", idxLineSep);
        assertTrue(idxParagraph >= 0, "Result must contain an empty paragraph after the line separator");
        int idxOpenTable = result.indexOf("<table cellspacing=\"0\">", idxParagraph);
        assertTrue(idxOpenTable >= 0, "Result must start a new table after the paragraph");
        int idxSecondLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxOpenTable);
        assertTrue(idxSecondLineSep >= 0, "Result must contain a line separator after the opening <table> tag");
        // The header row is added by a private helper; we only verify that something
        // follows the second line separator.
        assertTrue(result.length() > idxSecondLineSep + CoreConstants.LINE_SEPARATOR.length(), "Result should contain additional content (the header row) after the opening table tag");
    }

    @Test
    void whenStringBuilderIsNull_thenNullPointerExceptionIsThrown() {
        // trigger the limit branch
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        assertThrows(NullPointerException.class, () -> layout.startNewTableIfLimitReached(null), "Passing a null StringBuilder must result in NullPointerException");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void parameterisedScenarios(TestCase tc) {
        // Arrange
        layout.counter = tc.counterValue;
        // copy to avoid side‑effects
        StringBuilder sb = new StringBuilder(tc.sbInit);
        // Act
        layout.startNewTableIfLimitReached(sb);
        // Assert counter value
        if (tc.limitReached) {
            assertEquals(0, layout.counter, "When limit is reached the counter must be reset to 0");
        } else {
            assertEquals(tc.counterValue, layout.counter, "When limit is NOT reached the counter must stay unchanged");
        }
        // Assert StringBuilder content
        String result = sb.toString();
        if (tc.limitReached) {
            // The result must start with the original content (if any) followed by the mandatory prefix.
            assertTrue(result.startsWith(tc.expectedPrefix) || result.startsWith(tc.sbInit.toString() + tc.expectedPrefix), "Result should contain the mandatory HTML fragments after any existing content");
            // Verify the mandatory fragments appear in the correct order.
            int idxCloseTable = result.indexOf("</table>");
            assertTrue(idxCloseTable >= 0, "Result must contain closing </table> tag");
            int idxLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxCloseTable);
            assertTrue(idxLineSep >= 0, "Result must contain a line separator after </table>");
            int idxParagraph = result.indexOf("<p></p>", idxLineSep);
            assertTrue(idxParagraph >= 0, "Result must contain an empty paragraph after the line separator");
            int idxOpenTable = result.indexOf("<table cellspacing=\"0\">", idxParagraph);
            assertTrue(idxOpenTable >= 0, "Result must start a new table after the paragraph");
            int idxSecondLineSep = result.indexOf(CoreConstants.LINE_SEPARATOR, idxOpenTable);
            assertTrue(idxSecondLineSep >= 0, "Result must contain a line separator after the opening <table> tag");
            // Header row is implementation‑specific; we only assert that something follows.
            assertTrue(result.length() > idxSecondLineSep + CoreConstants.LINE_SEPARATOR.length(), "Result should contain additional content (the header row) after the opening table tag");
        } else {
            // No modification expected.
            assertEquals(tc.sbInit.toString(), result, "StringBuilder must remain unchanged when limit is not reached");
        }
    }
}
