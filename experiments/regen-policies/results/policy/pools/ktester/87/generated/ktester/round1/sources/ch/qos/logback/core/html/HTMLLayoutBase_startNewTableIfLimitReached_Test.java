import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HTMLLayoutBase_startNewTableIfLimitReached_Test {

//     private TestHTMLLayout layout;

//     class ExplodingLayout extends HTMLLayoutBase<Object> {

//         @Override
//         protected Map<String, String> getDefaultConverterMap() {
//             return Collections.emptyMap();
//         }

        // This does not actually replace the private method in the superclass,
        // but it serves to illustrate that the default implementation does not
        // swallow RuntimeException from the real private method.
        private void buildHeaderRowForTable(StringBuilder sb) {
            throw new RuntimeException("forced exception from header builder");
        }
    }

    /**
     * Subclass that overrides the abstract {@code getDefaultConverterMap} method.
     * It also defines a private method with the same signature as the real
     * {@code buildHeaderRowForTable} to illustrate that the private method in the
     * superclass is not overridden.
     */
//     class ExplodingLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        // This does not actually replace the private method in the superclass,
        // but it serves to illustrate that the default implementation does not
        // swallow RuntimeException from the real private method.
        private void buildHeaderRowForTable(StringBuilder sb) {
            throw new RuntimeException("forced exception from header builder");
        }
    }

    /**
     * Simple concrete subclass used only for testing the protected behaviour.
     */
//     private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

//         @Override
//         protected Map<String, String> getDefaultConverterMap() {
//             return Collections.emptyMap();
//         }
    }

//     class ExplodingLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        // This does not actually replace the private method in the superclass,
        // but it serves to illustrate that the default implementation does not
        // swallow RuntimeException from the real private method.
        private void buildHeaderRowForTable(StringBuilder sb) {
            throw new RuntimeException("forced exception from header builder");
        }
    }

    // swallow RuntimeException from the real private method.
    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        // Ensure a clean state before each test.
        layout.counter = 0;
    }

    /**
     * Returns the current value of the protected {@code counter} field via reflection.
     * This is used only for assertions when the test manipulates the field directly.
     */
//     private long getCounter() throws Exception {
//         Field f = HTMLLayoutBase.class.getDeclaredField("counter");
//         f.setAccessible(true);
//         return ((long) (f.get(layout)));
//     }

    /**
     * Verifies that the three mandatory fragments appear in the expected order:
     * </table>, <p></p>, <table cellspacing="0">.
     */
    private void assertTableFragmentsInOrder(String result) {
        int idxClose = result.indexOf("</table>");
        int idxPara = result.indexOf("<p></p>");
        int idxOpen = result.indexOf("<table cellspacing=\"0\">");
        assertTrue(idxClose >= 0, "Result must contain a closing </table> tag");
        assertTrue(idxPara > idxClose, "Paragraph tag must appear after the closing </table> tag");
        assertTrue(idxOpen > idxPara, "Opening <table> tag must appear after the paragraph tag");
    }

    @Test
    void whenCounterBelowLimit_thenTableIsNotStarted() {
        // GIVEN: a counter value lower than the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT - 1;
        StringBuilder sb = new StringBuilder("initial");
        // WHEN: the method is invoked
        layout.startNewTableIfLimitReached(sb);
        // THEN: the StringBuilder must remain unchanged
        assertEquals("initial", sb.toString(), "StringBuilder should not be modified when the counter is below the limit");
        // Counter must stay unchanged
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.counter, "Counter should not be reset when limit is not reached");
    }

    @Test
    void whenCounterAtOrAboveLimit_thenNewTableIsStartedAndCounterReset() {
        // GIVEN: a counter value equal to the limit (the method uses >=)
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // WHEN: the method is invoked
        layout.startNewTableIfLimitReached(sb);
        // THEN: a new table header must be appended and the counter reset
        String result = sb.toString();
        int idxCloseTable = result.indexOf("</table>");
        int idxParagraph = result.indexOf("<p></p>");
        int idxOpenTable = result.indexOf("<table cellspacing=\"0\">");
        assertTrue(idxCloseTable >= 0, "Result should contain a closing </table> tag");
        assertTrue(idxParagraph > idxCloseTable, "Paragraph tag should follow the closing table tag");
        assertTrue(idxOpenTable > idxParagraph, "Opening <table> tag should follow the paragraph tag");
        // The counter must be reset to zero after the operation.
        assertEquals(0, layout.counter, "Counter should be reset to 0 after starting a new table");
    }

    @Test
    @DisplayName("Counter below limit – no modification of StringBuilder")
    void whenCounterBelowLimit_thenNoChange() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT - 1;
        StringBuilder sb = new StringBuilder("initial");
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        assertEquals("initial", sb.toString(), "StringBuilder must stay unchanged when counter < limit");
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.counter, "Counter must not be reset when limit is not reached");
    }

    @Test
    @DisplayName("Counter exactly at limit – new table started and counter reset")
    void whenCounterEqualsLimit_thenNewTableStarted() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        String result = sb.toString();
        assertTableFragmentsInOrder(result);
        // The method also appends a line separator after </table> and after the new <table>
        assertTrue(result.contains(CoreConstants.LINE_SEPARATOR), "Result should contain the line separator defined in CoreConstants");
        assertEquals(0, layout.counter, "Counter must be reset to 0 after starting a new table");
    }

    @Test
    @DisplayName("Counter above limit – same behaviour as equality case")
    void whenCounterAboveLimit_thenNewTableStarted() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT + 10;
        StringBuilder sb = new StringBuilder();
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        String result = sb.toString();
        assertTableFragmentsInOrder(result);
        assertEquals(0, layout.counter, "Counter must be reset to 0 after handling overflow");
    }

    @Test
    @DisplayName("Null StringBuilder – NullPointerException is thrown")
    void whenStringBuilderIsNull_thenThrowNPE() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.startNewTableIfLimitReached(null), "Passing a null StringBuilder should result in NPE");
    }

    @Test
    @DisplayName("Counter at Long.MAX_VALUE – behaves like limit reached")
    void whenCounterIsLongMaxValue_thenNewTableStarted() {
        // GIVEN
        layout.counter = Long.MAX_VALUE;
        StringBuilder sb = new StringBuilder();
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        String result = sb.toString();
        assertTableFragmentsInOrder(result);
        assertEquals(0, layout.counter, "Counter must be reset to 0 even after overflow");
    }

    @Test
    @DisplayName("Appending to existing content when limit is reached")
    void whenExistingContentAndLimitReached_thenAppendAfterExisting() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        String initial = "<html><body>already</body></html>";
        StringBuilder sb = new StringBuilder(initial);
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        String result = sb.toString();
        assertTrue(result.startsWith(initial), "Original content must remain unchanged at the beginning");
        // Verify the fragments are appended after the original content
        assertTableFragmentsInOrder(result.substring(initial.length()));
        assertEquals(0, layout.counter, "Counter must be reset after the operation");
    }

    @Test
    @DisplayName("Existing content with counter below limit – no modification")
    void whenExistingContentAndCounterBelowLimit_thenNoChange() {
        // GIVEN
        layout.counter = 5;
        String initial = "<div>partial</div>";
        StringBuilder sb = new StringBuilder(initial);
        // WHEN
        layout.startNewTableIfLimitReached(sb);
        // THEN
        assertEquals(initial, sb.toString(), "StringBuilder must stay unchanged when counter < limit even if it already contains data");
        assertEquals(5, layout.counter, "Counter must stay unchanged");
    }

    @Test
    @DisplayName("Consecutive calls – only first call adds markup")
    void whenConsecutiveCalls_thenOnlyFirstAddsMarkup() {
        // GIVEN
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        // FIRST CALL
        layout.startNewTableIfLimitReached(sb);
        String afterFirst = sb.toString();
        assertTableFragmentsInOrder(afterFirst);
        assertEquals(0, layout.counter, "Counter should be reset after first call");
        // SECOND CALL – counter is now 0, so nothing should be added
        layout.startNewTableIfLimitReached(sb);
        String afterSecond = sb.toString();
        // THEN
        assertEquals(afterFirst, afterSecond, "Second invocation must not modify the StringBuilder when counter < limit");
    }

//     @Test
//     @DisplayName("Exception propagation from buildHeaderRowForTable")
//     void whenHeaderBuilderThrows_thenExceptionPropagates() throws Exception {
//         // Subclass that defines a private method with the same signature that throws.
//         class ExplodingLayout extends HTMLLayoutBase<Object> {
// 
//             @Override
//             protected Map<String, String> getDefaultConverterMap() {
//                 return Collections.emptyMap();
//             }
// 
//             // This does not actually replace the private method in the superclass,
//             // but it serves to illustrate that the default implementation does not
//             // swallow RuntimeException from the real private method.
//             private void buildHeaderRowForTable(StringBuilder sb) {
//                 throw new RuntimeException("forced exception from header builder");
//             }
//         }
//         ExplodingLayout exploding = new ExplodingLayout();
//         exploding.counter = CoreConstants.TABLE_ROW_LIMIT;
//         StringBuilder sb = new StringBuilder();
//         // The default implementation should not throw an exception (the private method
//         // is not replaced, so no RuntimeException is expected here).
//         assertDoesNotThrow(() -> exploding.startNewTableIfLimitReached(sb), "The default implementation should not throw an exception");
//     }
}