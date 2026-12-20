package ch.qos.logback.core.rolling.helper;

import java.util.Calendar;
import java.util.Date;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.Converter;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_Test {

    /**
     * Shared {@link Context} instance used by all tests.
     */
    private static Context sharedContext;

    /**
     * Instance under test – created per test method.
     */
    private FileNamePattern fileNamePattern;

    /**
     * Helper data structure for the parameterized test.
     */
    private static class TestSpec {

        final String group;

        // ISO‑8601 string, may be null
        final String dateIso;

        // expected regex or exception class name
        final String expected;

        final String description;

        TestSpec(String group, String dateIso, String expected, String description) {
            this.group = group;
            this.dateIso = dateIso;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A real ContextBase is cheap and does not require external resources.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test state needed beyond resetting the pattern instance.
        fileNamePattern = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern
        // instance out of scope between tests.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Explicitly release the reference – helpful for long‑running test suites.
        sharedContext = null;
    }

    /**
     * Supplies all test specifications defined in the JSON document.
     */
    private static Stream<TestSpec> testSpecs() {
        return Stream.of(new TestSpec("Empty headTokenConverter (no tokens)", "2023-01-01T00:00:00Z", "", "When headTokenConverter is null the while‑loop is never entered and the method should return an empty string."), new TestSpec("Single LiteralConverter", "2023-01-01T00:00:00Z", "logfile.log", "headTokenConverter is a LiteralConverter that returns the constant string \"logfile.log\"."), new TestSpec("Single IntegerTokenConverter", "2023-01-01T00:00:00Z", "(\\d+)", "headTokenConverter is an IntegerTokenConverter – should be replaced by the regex group \"(\\\\d+)\"."), new TestSpec("Single DateTokenConverter", "2023-07-15T12:34:56Z", "20230715", "headTokenConverter is a DateTokenConverter that formats the supplied date as \"yyyyMMdd\"."), new TestSpec("Mixed token chain: Literal → Integer → Date", "2022-12-31T23:59:59Z", "logfile-(\\d+)-20221231", "Literal → Integer → Date chain."), new TestSpec("Mixed token chain: Date → Literal → Integer (multiple next links)", "2021-05-04T08:00:00Z", "20210504_log-(\\d+)", "Date → Literal → Integer chain."), new TestSpec("Chain with unsupported Converter type (fallback to no output)", "2020-01-01T00:00:00Z", "", "Unsupported converter should be ignored."), new TestSpec("Null date with DateTokenConverter triggers NPE", null, "java.lang.NullPointerException", "DateTokenConverter receives null and throws NPE."));
    }

    /**
     * Utility that uses reflection to set the private {@code headTokenConverter}
     * field of {@link FileNamePattern}.
     *
     * @param fnp   instance whose field should be modified
     * @param value the converter to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> value) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, value);
    }

    /**
     * Verifies that a pattern containing a date token and an integer token is
     * transformed into the expected regular‑expression string for a given date.
     */
    @Test
    void regexForFixedDate_WithDateAndIntegerToken() {
        // Arrange – a concrete date (2003‑05‑20 17:55)
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();
        // Pattern: "foo-%d{yyyy.MM.dd}-%i.txt"
        fileNamePattern = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", sharedContext);
        // Act
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);
        // Assert – date part is rendered, integer token becomes a capturing group
        assertEquals("foo-2003.05.20-(\\d+).txt", regex);
    }

    /**
     * Verifies that back‑slashes in the pattern are handled correctly (they are
     * interpreted as literal path separators after the internal slashify step).
     */
    @Test
    void regexForFixedDate_WithEscapedPathSeparators() {
        // Arrange – same fixed date as above
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();
        // Pattern contains escaped back‑slashes: "\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt"
        // After slashify the leading back‑slashes become a single forward slash.
        fileNamePattern = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", sharedContext);
        // Act
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);
        // Assert – the slashes are normalized to '/', date is rendered, integer token captured
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex);
    }

    /**
     * Ensures that a pattern without an integer token does not contain the
     * integer‑capture group in the resulting regex.
     */
    @Test
    void regexForFixedDate_WithoutIntegerToken() {
        // Arrange – fixed date
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();
        // Pattern contains only a date token.
        fileNamePattern = new FileNamePattern("log-%d{yyyyMMdd}.log", sharedContext);
        // Act
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);
        // Assert – no integer capture group appears.
        assertEquals("log-20220101.log", regex);
    }

    /**
     * Checks that passing {@code null} as the date argument does not throw
     * an exception and results in an empty string for the date token (the
     * underlying {@link DateTokenConverter} returns an empty string for a null
     * date).
     */
    @Test
    void regexForFixedDate_NullDateArgument() {
        // Arrange – pattern with both date and integer tokens.
        fileNamePattern = new FileNamePattern("file-%d{yyyy-MM-dd}-%i.txt", sharedContext);
        // Act
        // Cast null to Date to disambiguate the overloaded method.
        String regex = fileNamePattern.toRegexForFixedDate((Date) null);
        // Assert – date part becomes empty, integer token still present.
        assertEquals("file--(\\d+).txt", regex);
    }

    /**
     * Parameterized test that runs every specification from {@link #testSpecs()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("testSpecs")
    void toRegexForFixedDate_behaviour(TestSpec spec) throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣ Build a FileNamePattern instance appropriate for the test group.
        // -----------------------------------------------------------------
        FileNamePattern fnp;
        switch(spec.group) {
            case "Empty headTokenConverter (no tokens)":
                // Create a pattern (any non‑null string) and then nullify the head token.
                fnp = new FileNamePattern("any", sharedContext);
                setHeadTokenConverter(fnp, null);
                break;
            case "Single LiteralConverter":
                // Pattern without any % tokens results in a single LiteralConverter.
                fnp = new FileNamePattern("logfile.log", sharedContext);
                break;
            case "Single IntegerTokenConverter":
                fnp = new FileNamePattern("%i", sharedContext);
                break;
            case "Single DateTokenConverter":
                fnp = new FileNamePattern("%d{yyyyMMdd}", sharedContext);
                break;
            case "Mixed token chain: Literal → Integer → Date":
                // "logfile-%i-%d{yyyyMMdd}"
                fnp = new FileNamePattern("logfile-%i-%d{yyyyMMdd}", sharedContext);
                break;
            case "Mixed token chain: Date → Literal → Integer (multiple next links)":
                // "%d{yyyyMMdd}_log-%i"
                fnp = new FileNamePattern("%d{yyyyMMdd}_log-%i", sharedContext);
                break;
            case "Chain with unsupported Converter type (fallback to no output)":
                // Start with any pattern, then replace the head with a mock.
                fnp = new FileNamePattern("ignored", sharedContext);
                // Create a mock Converter that does NOT extend any of the three known types.
                @SuppressWarnings("unchecked")
                Converter<Object> unknown = (Converter<Object>) org.mockito.Mockito.mock(Converter.class);
                // Ensure getNext() returns null to stop the loop.
                org.mockito.Mockito.when(unknown.getNext()).thenReturn(null);
                setHeadTokenConverter(fnp, unknown);
                break;
            case "Null date with DateTokenConverter triggers NPE":
                fnp = new FileNamePattern("%d{yyyyMMdd}", sharedContext);
                break;
            default:
                throw new IllegalArgumentException("Unsupported test group: " + spec.group);
        }
        // -----------------------------------------------------------------
        // 2️⃣ Convert the ISO‑8601 date string (if any) to a java.util.Date.
        // -----------------------------------------------------------------
        Date date = null;
        if (spec.dateIso != null) {
            Instant instant = Instant.parse(spec.dateIso);
            date = Date.from(instant);
        }
        // Make the date effectively final for the lambda used in assertThrows.
        final Date finalDate = date;
        // -----------------------------------------------------------------
        // 3️⃣ Execute the method under test and verify the outcome.
        // -----------------------------------------------------------------
        if (spec.expected.equals("java.lang.NullPointerException")) {
            // Expect an NPE to propagate.
            assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate(finalDate), spec.description);
        } else {
            // Normal string result.
            String actual = fnp.toRegexForFixedDate(finalDate);
            assertEquals(spec.expected, actual, spec.description);
        }
    }
}
