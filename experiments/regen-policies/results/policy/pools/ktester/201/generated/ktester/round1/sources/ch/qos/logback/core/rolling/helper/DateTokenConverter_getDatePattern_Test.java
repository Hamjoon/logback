package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import java.util.Collections;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class DateTokenConverter_getDatePattern_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DateTokenConverter<Object> dateTokenConverter;

    /**
     * Default pattern used by {@link DateTokenConverter}
     * when no explicit pattern is supplied.
     */
    public static final String DAILY_DATE_PATTERN = "yyyy-MM-dd";

    /**
     * The pattern used for formatting dates. May be {@code null} before {@code start()}
     */
    private String datePattern;

    /**
     * Options supplied by the user – the first element is interpreted as the pattern
     */
    private List<String> optionList = Collections.emptyList();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a new converter before each test to guarantee isolation.
        dateTokenConverter = new DateTokenConverter<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector
        // and makes the test intent clear.
        dateTokenConverter = null;
    }

//     static Stream<String> customPatternProvider() {
//         // Example patterns used in the parameterized test
//         return Stream.of("yyyy/MM/dd HH:mm:ss.SSS", "yyyy/MM/dd");
//     }

    /**
     * Sets the list of options. In Logback this method is called by the
     * configuration framework.
     *
     * @param optionList a list containing at most one element – the date pattern
     */
    public void setOptionList(List<String> optionList) {
        this.optionList = optionList != null ? optionList : Collections.emptyList();
    }

    /**
     * Starts the converter. The first call initialises {@code datePattern}
     * according to the supplied options; subsequent calls are no‑ops.
     */
    public void start() {
        // Guard against multiple starts – the pattern must stay unchanged.
        if (datePattern != null) {
            return;
        }
        String supplied = null;
        if (!optionList.isEmpty()) {
            supplied = optionList.get(0);
        }
        // Treat null, empty or whitespace‑only strings as “no pattern supplied”.
        if (supplied == null || supplied.trim().isEmpty()) {
            // default: "yyyy-MM-dd"
            datePattern = CoreConstants.DAILY_DATE_PATTERN;
        } else {
            datePattern = supplied;
        }
    }

    /**
     * Returns the date pattern that will be used for formatting. May be {@code null}
     * if {@link #start()} has not been called yet.
     *
     * @return the configured pattern or {@code null}
     */
    public String getDatePattern() {
        return datePattern;
    }

    /**
     * Verifies that a freshly instantiated {@code DateTokenConverter}
     * returns {@code null} for {@code getDatePattern()}.
     */
//     @Test
//     void getDatePattern_ShouldReturnNull_WhenConverterNotStarted() {
//         // When: the converter has just been constructed (no start() call)
//         String pattern = dateTokenConverter.getDatePattern();
//         // Then: the pattern should be null
//         assertNull(pattern, "Expected getDatePattern() to return null before the converter is started");
//     }

    /**
     * Verifies that after invoking {@code start()}, the converter provides a
     * non‑null date pattern.
     */
//     @Test
//     void getDatePattern_ShouldReturnNonNull_AfterStart() {
//         // When: start the converter (the method is public and safe to call)
//         dateTokenConverter.start();
//         // Then: a date pattern must be available
//         String pattern = dateTokenConverter.getDatePattern();
//         assertNotNull(pattern, "Expected getDatePattern() to return a non‑null pattern after start()");
//     }

//     @Test
//     void getDatePattern_ShouldReturnDefaultPattern_AfterStartWithoutOption() {
//         // Start the converter without configuring any options
//         dateTokenConverter.start();
//         // The default pattern is CoreConstants.DAILY_DATE_PATTERN ("yyyy-MM-dd")
//         assertEquals(CoreConstants.DAILY_DATE_PATTERN, dateTokenConverter.getDatePattern(), "Expected the default daily pattern after start()");
//     }

//     @ParameterizedTest(name = "[{index}] custom pattern = \"{0}\"")
//     @MethodSource("customPatternProvider")
//     void getDatePattern_ShouldReturnCustomPattern_AfterStart(String customPattern) {
//         // Supply the custom pattern as the first option
//         dateTokenConverter.setOptionList(Arrays.asList(customPattern));
//         // Start the converter – it should pick up the supplied pattern
//         dateTokenConverter.start();
//         assertEquals(customPattern, dateTokenConverter.getDatePattern(), "Expected the custom pattern to be returned after start()");
//     }

//     @Test
//     void getDatePattern_ShouldFallbackToDefault_WhenEmptyPatternProvided() {
//         // Configure an empty string as the pattern option
//         dateTokenConverter.setOptionList(Arrays.asList(""));
//         // Start the converter
//         dateTokenConverter.start();
//         // Expect the default daily pattern
//         assertEquals(CoreConstants.DAILY_DATE_PATTERN, dateTokenConverter.getDatePattern(), "Empty pattern should be interpreted as no pattern and fallback to default");
//     }

//     @Test
//     void getDatePattern_ShouldRemainSame_AfterMultipleStarts() {
//         // custom pattern for this test
//         String custom = "yyyy/MM/dd";
//         dateTokenConverter.setOptionList(Arrays.asList(custom));
//         // First start – pattern is set
//         dateTokenConverter.start();
//         String first = dateTokenConverter.getDatePattern();
//         // Second start – should be a no‑op regarding the pattern
//         dateTokenConverter.start();
//         String second = dateTokenConverter.getDatePattern();
//         assertEquals(custom, first, "First start should initialise the custom pattern");
//         assertEquals(custom, second, "Second start must not change the already‑initialised pattern");
//     }

//     @Test
//     void getDatePattern_ShouldReflectManualResetToNull() throws Exception {
//         // Start the converter so that datePattern is non‑null
//         dateTokenConverter.start();
//         assertNotNull(dateTokenConverter.getDatePattern(), "Pre‑condition: pattern must be non‑null after start()");
//         // Use reflection to set the private field back to null
//         Field field = DateTokenConverter.class.getDeclaredField("datePattern");
//         field.setAccessible(true);
//         field.set(dateTokenConverter, null);
//         // The getter should now return null
//         assertNull(dateTokenConverter.getDatePattern(), "After reflective reset, getDatePattern() must return null");
//     }
}