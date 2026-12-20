import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.StatusPrinter;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_buildStr_Test {

    /**
     * Re‑usable {@link StringBuilder} for the tests.
     */
    private StringBuilder sb;

    /**
     * Keep a reference to the original formatter so we can restore it after each test.
     */
    private static CachingDateFormatter originalFormatter;

//     class ThrowingStringBuilder extends StringBuilder {

        @Override
        public StringBuilder append(Object obj) {
            throw new RuntimeException("append failed");
        }

        @Override
        public StringBuilder append(String str) {
            throw new RuntimeException("append failed");
        }

        @Override
        public StringBuilder append(char c) {
            throw new RuntimeException("append failed");
        }
    }

    @Nested
    class NullArgumentTests {

        @Test
        void buildStr_nullStringBuilder_throwsNPE() {
            Status s = mockStatus(0L, "INFO", null);
            assertThrows(NullPointerException.class, () -> StatusPrinter.buildStr(null, "", s));
        }

        @Test
        void buildStr_nullStatus_throwsNPE() {
            assertThrows(NullPointerException.class, () -> StatusPrinter.buildStr(new StringBuilder(), "", null));
        }
    }

    @BeforeAll
    static void captureOriginalFormatter() throws Exception {
        Field f = ch.qos.logback.core.util.StatusPrinter.class.getDeclaredField("cachingDateFormat");
        f.setAccessible(true);
        originalFormatter = (CachingDateFormatter) f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        sb = new StringBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC, not strictly necessary
        sb = null;
    }

    @AfterAll
    static void restoreOriginalFormatter() throws Exception {
        Field f = ch.qos.logback.core.util.StatusPrinter.class.getDeclaredField("cachingDateFormat");
        f.setAccessible(true);
        f.set(null, originalFormatter);
    }

    /**
     * Sets {@link StatusPrinter#cachingDateFormat} to the supplied value using reflection.
     */
    private static void setCachingDateFormatter(CachingDateFormatter formatter) throws Exception {
        Field f = ch.qos.logback.core.util.StatusPrinter.class.getDeclaredField("cachingDateFormat");
        f.setAccessible(true);
        f.set(null, formatter);
    }

    /**
     * Creates a {@link Status} mock with the supplied properties.
     *
     * @param timestamp
     * 		the timestamp to be returned by {@code getTimestamp()}
     * @param toString
     * 		the string that {@code toString()} should return
     * @param throwable
     * 		optional throwable (may be {@code null})
     * @param children
     * 		optional child statuses (may be empty)
     */
    private static Status mockStatus(long timestamp, String toString, Throwable throwable, Status... children) {
        Status mock = mock(Status.class);
        when(mock.getTimestamp()).thenReturn(timestamp);
        when(mock.toString()).thenReturn(toString);
        when(mock.getThrowable()).thenReturn(throwable);
        // children handling
        if (children != null && children.length > 0) {
            when(mock.hasChildren()).thenReturn(true);
            List<Status> childList = Arrays.asList(children);
            when(mock.iterator()).thenReturn(childList.iterator());
        } else {
            when(mock.hasChildren()).thenReturn(false);
            when(mock.iterator()).thenReturn(Collections.emptyIterator());
        }
        return mock;
    }

    /**
     * Normalises a JSON‑style expected string (uses "\n") to the actual line separator
     * used by {@link StatusPrinter} ( {@link CoreConstants#LINE_SEPARATOR} ).
     */
    private static String normalise(String raw) {
        return raw.replace("\n", CoreConstants.LINE_SEPARATOR);
    }

    /**
     * Retrieves the current static formatter (used for restoration).
     */
    private static Object getStaticFormatter() throws Exception {
        Field f = ch.qos.logback.core.util.StatusPrinter.class.getDeclaredField("cachingDateFormat");
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Supplies the test cases defined in the JSON under the group {@code StatusPrinter.buildStr}.
     */
    private static Stream<Arguments> provideBuildStrNormalCases() throws Exception {
        // 1) leaf without children, no throwable, normal formatter
        Status leaf = mockStatus(0L, "INFO", null);
        // 2) parent with one child, no throwable
        Status child = mockStatus(0L, "CHILD", null);
        Status parent = mockStatus(0L, "PARENT", null, child);
        // 3) leaf with throwable
        Status leafEx = mockStatus(0L, "ERROR", new RuntimeException("boom"));
        // 4) formatter null, leaf without children
        Status noDate = mockStatus(0L, "NO_DATE", null);
        // 5) parent with two children
        Status c1 = mockStatus(0L, "C1", null);
        Status c2 = mockStatus(0L, "C2", null);
        Status p2 = mockStatus(0L, "PARENT", null, c1, c2);
        // 6) nested hierarchy (parent → child → grand‑child)
        Status gc = mockStatus(0L, "GC", null);
        Status c = mockStatus(0L, "C", null, gc);
        Status p3 = mockStatus(0L, "P", null, c);
        // 7) parent with child and throwable (throwable before children)
        Status child7 = mockStatus(0L, "CHILD", null);
        Status parent7 = mockStatus(0L, "PARENT", new RuntimeException("boom"), child7);
        // 8) non‑empty indentation
        Status status8 = mockStatus(0L, "STATUS", null);
        // 9) formatter null with a child
        Status child9 = mockStatus(0L, "CHILD", null);
        Status parent9 = mockStatus(0L, "PARENT", null, child9);
        // 10) non‑zero timestamp
        Status status10 = mockStatus(1234567L, "STATUS", null);
        // Normal formatter (original captured in @BeforeAll)
        CachingDateFormatter normalFormatter = (CachingDateFormatter) originalFormatter;
        return Stream.of(Arguments.of("Leaf status without children and without throwable", "", leaf, "00:00:00,000 |-INFO\n", normalFormatter), Arguments.of("Parent with one child, no throwable", "", parent, "00:00:00,000 + PARENT\n00:00:00,000   |-CHILD\n", normalFormatter), Arguments.of("Leaf status with throwable", "", leafEx, "00:00:00,000 |-ERROR\njava.lang.RuntimeException: boom\n", normalFormatter), Arguments.of("Formatter set to null – date part omitted", "", noDate, "|-NO_DATE\n", null), Arguments.of("Parent with two children", "", p2, "00:00:00,000 + PARENT\n00:00:00,000   |-C1\n00:00:00,000   |-C2\n", normalFormatter), Arguments.of("Nested hierarchy (parent → child → grand‑child)", "", p3, "00:00:00,000 + P\n00:00:00,000   |-C\n00:00:00,000     |-GC\n", normalFormatter), Arguments.of("Status with both throwable and child (throwable before children)", "", parent7, "00:00:00,000 + PARENT\njava.lang.RuntimeException: boom\n00:00:00,000   |-CHILD\n", normalFormatter), Arguments.of("Non‑empty indentation string", ">>", status8, "00:00:00,000 >>|-STATUS\n", normalFormatter), Arguments.of("Formatter null with a child (date omitted)", "", parent9, "+ PARENT\n  |-CHILD\n", null), Arguments.of("Non‑zero timestamp – proper formatting", "", status10, "00:20:34,567 |-STATUS\n", normalFormatter));
    }

    /**
     * Verify that a status without children receives the "|-" prefix.
     */
    @Test
    void buildsStringForLeafStatus() {
        // given
        Status leaf = new InfoStatus("leaf message", this);
        // when
        StatusPrinter.buildStr(sb, "", leaf);
        // then
        String result = sb.toString();
        assertTrue(result.matches("^\\d{2}:\\d{2}:\\d{2},\\d{3} \\|-INFO in .+\\sleaf message.*$"), "Result should start with a timestamp followed by \"|-INFO\" and the message");
    }

    /**
     * Verify that a status with children receives the "+ " prefix and that
     * the method recurses correctly, increasing indentation for each level.
     */
    @Test
    void buildsStringForParentWithChildren() {
        // given
        Status parent = new ErrorStatus("parent", this);
        Status child1 = new WarnStatus("child1", this);
        Status child2 = new InfoStatus("child2", this);
        parent.add(child1);
        parent.add(child2);
        // when
        StatusPrinter.buildStr(sb, "", parent);
        // then
        String result = sb.toString();
        assertTrue(result.contains("+ ERROR in " + this.getClass().getName()), "Parent line should contain the \"+\" prefix");
        assertTrue(result.contains("  |-WARN in " + this.getClass().getName()), "First child line should be indented and use \"|-\" prefix");
        assertTrue(result.contains("  |-INFO in " + this.getClass().getName()), "Second child line should be indented and use \"|-\" prefix");
    }

    /**
     * Verify that when a status carries a throwable, the stack‑trace is appended.
     */
    @Test
    void appendsThrowableWhenPresent() {
        // given
        Exception ex = new IllegalArgumentException("illegal argument");
        Status statusWithException = new ErrorStatus("error with ex", this, ex);
        // when
        StatusPrinter.buildStr(sb, "", statusWithException);
        // then
        String result = sb.toString();
        assertTrue(result.contains("java.lang.IllegalArgumentException: illegal argument"), "Throwable stack trace should be present in the output");
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Status line should be present before the stack trace");
    }

    /**
     * Verify that the method works correctly when invoked via the helper that
     * iterates over a list of statuses (simulating the real usage inside
     * {@code StatusPrinter.print(List<Status>)}).
     */
    @Test
    void buildsStringFromStatusList() {
        // given
        Status s1 = new InfoStatus("first", this);
        Status s2 = new WarnStatus("second", this);
        List<Status> list = List.of(s1, s2);
        // when
        for (Status s : list) {
            StatusPrinter.buildStr(sb, "", s);
        }
        // then
        String result = sb.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "First status should be rendered with \"|-\" prefix");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Second status should be rendered with \"|-\" prefix");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("provideBuildStrNormalCases")
    void buildStr_normalCases(String description, String indentation, Status status, String expected, CachingDateFormatter formatterToUse) throws Exception {
        // Arrange: possibly replace the static formatter
        CachingDateFormatter previous = (CachingDateFormatter) getStaticFormatter();
        setCachingDateFormatter(formatterToUse);
        // Act
        StatusPrinter.buildStr(sb, indentation, status);
        // Assert
        String actual = sb.toString();
        assertEquals(normalise(expected), actual, description);
        // Restore original formatter for next iteration
        setCachingDateFormatter(previous);
    }

    @Test
    void buildStr_stringBuilderThrowsRuntimeException_propagates() {
        // Use a Mockito mock for StringBuilder that throws on any append
        StringBuilder mockSb = mock(StringBuilder.class);
        when(mockSb.append(anyString())).thenThrow(new RuntimeException("append failed"));
        when(mockSb.append(any(CharSequence.class))).thenThrow(new RuntimeException("append failed"));
        when(mockSb.append(anyChar())).thenThrow(new RuntimeException("append failed"));
        // The generic Object overload is not needed because the above stubs cover all
        Status s = mockStatus(0L, "INFO", null);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusPrinter.buildStr(mockSb, "", s));
        assertEquals("append failed", ex.getMessage());
    }

    @Test
    void buildStr_negativeTimestamp_throwsIllegalArgumentException() {
        // The formatter will reject a negative timestamp (implementation dependent)
        Status bad = mockStatus(-123456789L, "BAD_TIME", null);
        assertNotNull(originalFormatter, "Original formatter must be non‑null for this test");
        assertThrows(IllegalArgumentException.class, () -> StatusPrinter.buildStr(sb, "", bad));
    }
}