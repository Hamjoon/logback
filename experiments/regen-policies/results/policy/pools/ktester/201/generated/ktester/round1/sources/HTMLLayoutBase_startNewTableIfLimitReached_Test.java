package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.DynamicConverter;

class HTMLLayoutBase_startNewTableIfLimitReached_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Simple concrete implementation of the abstract {@link HTMLLayoutBase}.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected java.util.Map<String, java.util.function.Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for this test.
            return java.util.Collections.emptyMap();
        }

        /**
         * The {@code LayoutBase} contract requires an implementation of {@code doLayout}.
         * For the purpose of these tests we can return an empty string because the
         * layout logic under test does not depend on the actual formatted output.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }

        /**
         * Expose the protected method for the test.
         */
        void invokeStartNewTableIfLimitReached(StringBuilder sb) {
            startNewTableIfLimitReached(sb);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> belowLimitProvider() {
        return Stream.of(// counter = 0, empty StringBuilder
        org.junit.jupiter.params.provider.Arguments.of(0L, new StringBuilder(), new StringBuilder(), 0L, "Counter 0 with empty StringBuilder"), // counter = TABLE_ROW_LIMIT - 1, pre‑filled StringBuilder
        org.junit.jupiter.params.provider.Arguments.of((long) CoreConstants.TABLE_ROW_LIMIT - 1, new StringBuilder("<table>...</table>"), new StringBuilder("<table>...</table>"), (long) CoreConstants.TABLE_ROW_LIMIT - 1, "Counter just below limit with existing HTML"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> atOrAboveLimitProvider() {
        return Stream.of(// exactly at limit, pre‑filled builder
        org.junit.jupiter.params.provider.Arguments.of((long) CoreConstants.TABLE_ROW_LIMIT, new StringBuilder("<table cellspacing=\"0\"><tr><td>row1</td></tr>"), true, "Counter exactly at limit with existing rows"), // above limit, pre‑filled builder
        org.junit.jupiter.params.provider.Arguments.of((long) CoreConstants.TABLE_ROW_LIMIT + 5, new StringBuilder("<table cellspacing=\"0\"><tr><td>old rows</td></tr>"), true, "Counter above limit with existing rows"), // exactly at limit, empty builder
        org.junit.jupiter.params.provider.Arguments.of((long) CoreConstants.TABLE_ROW_LIMIT, new StringBuilder(), true, "Counter exactly at limit with empty StringBuilder"));
    }

    @Test
    void whenCounterBelowLimit_thenNoTableIsStarted() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT - 1;
        StringBuilder sb = new StringBuilder("initial");
        // WHEN
        layout.invokeStartNewTableIfLimitReached(sb);
        // THEN
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.counter, "Counter should remain unchanged when below the limit");
        assertEquals("initial", sb.toString(), "StringBuilder should not be modified when limit is not reached");
    }

    @Test
    void whenCounterAtOrAboveLimit_thenNewTableIsStartedAndCounterReset() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // WHEN
        layout.invokeStartNewTableIfLimitReached(sb);
        // THEN
        assertEquals(0L, layout.counter, "Counter must be reset to zero after starting a new table");
        String result = sb.toString();
        // Verify the mandatory fragments in the correct order.
        String expectedCloseTable = "</table>";
        String expectedParagraph = "<p></p>";
        String expectedOpenTable = "<table cellspacing=\"0\">";
        String lineSep = CoreConstants.LINE_SEPARATOR;
        assertTrue(result.contains(expectedCloseTable), "Result should contain closing </table> tag");
        assertTrue(result.contains(expectedParagraph), "Result should contain a paragraph placeholder");
        assertTrue(result.contains(expectedOpenTable), "Result should contain opening <table> tag");
        assertTrue(result.contains(lineSep), "Result should contain line separators");
        // Ensure ordering: close table -> line separator -> paragraph -> open table -> line separator
        int idxClose = result.indexOf(expectedCloseTable);
        int idxSep1 = result.indexOf(lineSep, idxClose);
        int idxPara = result.indexOf(expectedParagraph, idxSep1);
        int idxOpen = result.indexOf(expectedOpenTable, idxPara);
        int idxSep2 = result.indexOf(lineSep, idxOpen);
        assertTrue(idxClose >= 0 && idxSep1 > idxClose && idxPara > idxSep1 && idxOpen > idxPara && idxSep2 > idxOpen, "HTML fragments should appear in the correct order");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("belowLimitProvider")
    void whenCounterBelowOrEqualMinusOne_thenNoModification(long initialCounter, StringBuilder initialBuilder, StringBuilder expectedBuilder, long expectedCounter, String description) {
        // GIVEN
        layout.counter = initialCounter;
        StringBuilder sb = new StringBuilder(initialBuilder.toString());
        // WHEN
        layout.invokeStartNewTableIfLimitReached(sb);
        // THEN
        assertEquals(expectedCounter, layout.counter, "Counter should stay unchanged when below the limit");
        assertEquals(expectedBuilder.toString(), sb.toString(), "StringBuilder must remain untouched when limit is not reached");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("atOrAboveLimitProvider")
    void whenCounterAtOrAboveLimit_thenNewTableCreated(long initialCounter, StringBuilder initialBuilder, boolean expectReset, String description) {
        // GIVEN
        layout.counter = initialCounter;
        StringBuilder sb = new StringBuilder(initialBuilder.toString());
        // WHEN
        layout.invokeStartNewTableIfLimitReached(sb);
        // THEN
        if (expectReset) {
            assertEquals(0L, layout.counter, "Counter must be reset to zero after reaching the limit");
        }
        String result = sb.toString();
        // Expected fragments
        String expectedCloseTable = "</table>";
        String expectedParagraph = "<p></p>";
        String expectedOpenTable = "<table cellspacing=\"0\">";
        String lineSep = CoreConstants.LINE_SEPARATOR;
        // Verify presence
        assertTrue(result.contains(expectedCloseTable), "Result must contain closing </table>");
        assertTrue(result.contains(expectedParagraph), "Result must contain a paragraph placeholder");
        assertTrue(result.contains(expectedOpenTable), "Result must contain opening <table> tag");
        assertTrue(result.contains(lineSep), "Result must contain line separators");
        // Verify ordering
        int idxClose = result.indexOf(expectedCloseTable);
        int idxSep1 = result.indexOf(lineSep, idxClose);
        int idxPara = result.indexOf(expectedParagraph, idxSep1);
        int idxOpen = result.indexOf(expectedOpenTable, idxPara);
        int idxSep2 = result.indexOf(lineSep, idxOpen);
        assertTrue(idxClose >= 0 && idxSep1 > idxClose && idxPara > idxSep1 && idxOpen > idxPara && idxSep2 > idxOpen, "HTML fragments should appear in the correct order");
    }

    @Test
    void whenCounterNegative_thenTreatedAsBelowLimit() {
        // GIVEN
        layout.counter = -1L;
        StringBuilder sb = new StringBuilder("<table cellspacing=\"0\"><tr><td>data</td></tr>");
        // WHEN
        layout.invokeStartNewTableIfLimitReached(sb);
        // THEN
        assertEquals(-1L, layout.counter, "Negative counter must remain unchanged");
        assertEquals("<table cellspacing=\"0\"><tr><td>data</td></tr>", sb.toString(), "StringBuilder must stay untouched for negative counter");
    }

    @Test
    void whenStringBuilderIsNull_thenNullPointerException() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.invokeStartNewTableIfLimitReached(sb), "Passing null StringBuilder should raise NullPointerException");
    }
}
