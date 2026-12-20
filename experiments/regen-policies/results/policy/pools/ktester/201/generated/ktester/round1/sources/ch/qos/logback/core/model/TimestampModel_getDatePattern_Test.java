package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class TimestampModel_getDatePattern_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps the GC in larger test suites.
        timestampModel = null;
    }

    /**
     * Supplies arguments for {@link #getDatePattern_variousScenarios}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>A description (used as the test name).</li>
     *   <li>An array of values to pass to {@code setDatePattern} sequentially.</li>
     *   <li>The expected result from {@code getDatePattern}.</li>
     * </ul>
     */
    private static Stream<Arguments> provideDatePatternCases() {
        return Stream.of(// 1. Newly instantiated model – no setter called.
        Arguments.of("A newly instantiated TimestampModel has no date pattern set, so getDatePattern() should return null.", // no calls to setDatePattern
        new String[] {}, null), // 2. Single non‑null pattern.
        Arguments.of("After calling setDatePattern(\"yyyy-MM-dd HH:mm:ss\"), getDatePattern() must return the exact string that was set.", new String[] { "yyyy-MM-dd HH:mm:ss" }, "yyyy-MM-dd HH:mm:ss"), // 3. Empty string pattern.
        Arguments.of("Setting an empty string as the date pattern should be reflected unchanged by getDatePattern().", new String[] { "" }, ""), // 4. Explicitly setting null.
        Arguments.of("Explicitly setting the date pattern to null should cause getDatePattern() to return null.", new String[] { null }, null), // 5. Overriding previous pattern – last call wins.
        Arguments.of("When the date pattern is set twice, the last call to setDatePattern overrides the previous value; getDatePattern() should return the last assigned pattern.", new String[] { "MM/dd/yyyy", "dd-MM-yyyy" }, "dd-MM-yyyy"));
    }

    @Test
    @DisplayName("getDatePattern returns the value set by setDatePattern")
    void getDatePattern_returnsSetValue() {
        // given
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        timestampModel.setDatePattern(expectedPattern);
        // when
        String actualPattern = timestampModel.getDatePattern();
        // then
        assertEquals(expectedPattern, actualPattern, "The getter should return the exact pattern that was set.");
    }

    @Test
    @DisplayName("getDatePattern returns null when no pattern has been set")
    void getDatePattern_returnsNullWhenUnset() {
        // given
        // No call to setDatePattern – the field remains at its default value (null).
        // when
        String actualPattern = timestampModel.getDatePattern();
        // then
        assertNull(actualPattern, "The getter should return null when the date pattern has not been initialized.");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the main "TimestampModel.getDatePattern"
     *  group (covers default, single set, empty string, null and
     *  overriding scenarios).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideDatePatternCases")
    @DisplayName("TimestampModel.getDatePattern – various input scenarios")
    void getDatePattern_variousScenarios(String description, String[] setValues, String expected) {
        // Apply all setDatePattern calls in the order they appear in the test case.
        for (String value : setValues) {
            timestampModel.setDatePattern(value);
        }
        // Retrieve the value via the getter.
        String actual = timestampModel.getDatePattern();
        // Verify the result matches the expectation.
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Test for the "after other setters" group.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Other setters must not affect the stored date pattern")
    void getDatePattern_unchangedByOtherSetters() {
        // given – set the date pattern first
        String expectedPattern = "yyyy-MM-dd";
        timestampModel.setDatePattern(expectedPattern);
        // invoke unrelated setters
        timestampModel.setKey("myKey");
        timestampModel.setScopeStr("global");
        timestampModel.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        // when
        String actualPattern = timestampModel.getDatePattern();
        // then
        assertEquals(expectedPattern, actualPattern, "Calling other setters should not modify the previously set date pattern.");
    }
}
