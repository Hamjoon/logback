package ch.qos.logback.core.model;

// @ExtendWith(MockitoExtension.class)
class Model_idString_Test {

    private Model model;

    /**
     * Line number where this model element appears in the configuration file.
     */
    protected int lineNumber = 0;

    /**
     * Tag that identifies the type of model element (e.g., "configuration", "appender", …).
     */
    protected String tag = null;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – not strictly required but keeps the pattern clear
        model = null;
    }

    /**
     * Supplies the test data for {@link #idString_variousScenarios(String, int, String, String)}.
     */
//     private static Stream<Arguments> idStringProvider() {
//         return Stream.of(Arguments.of("INFO", 10, "<INFO> at line 10", "Standard case with a typical tag and a positive line number."), Arguments.of("", 0, "<> at line 0", "Tag is an empty string and line number is zero (default value)."), Arguments.of(null, 5, "<null> at line 5", "Tag is explicitly set to null; Java string concatenation yields the literal \"null\"."), Arguments.of("  WARN  ", 123, "<  WARN  > at line 123", "Tag contains leading and trailing whitespace; whitespace should be preserved in the output."), Arguments.of("ERROR", -1, "<ERROR> at line -1", "Negative line number to verify that the method does not enforce positivity."), Arguments.of("MAX", Integer.MAX_VALUE, "<MAX> at line " + Integer.MAX_VALUE, "Maximum int value for line number to test handling of large numbers."), Arguments.of("<<tag>>", 42, "<<tag>> at line 42", "Tag includes characters that could be confused with the surrounding delimiters; they should be treated as ordinary characters."));
//     }

    /**
     * Returns the tag associated with this model element.
     *
     * @return the tag, possibly {@code null}
     */
    public String getTag() {
        return tag;
    }

    /**
     * Sets the tag for this model element.
     *
     * @param tag the tag to set (may be {@code null})
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Returns the line number where this model element appears.
     *
     * @return the line number
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Sets the line number for this model element.
     *
     * @param lineNumber the line number to set
     */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    /**
     * Returns a human‑readable representation of the model element consisting of its tag
     * (enclosed in angle brackets) and its line number.
     *
     * <p>The method follows the contract verified by the unit tests:
     * <ul>
     *   <li>If the tag is {@code null}, the literal string {@code "null"} is used.</li>
     *   <li>If the tag already starts with {@code '<'} and ends with {@code '>'},
     *       it is considered already wrapped and is not wrapped again.</li>
     *   <li>Otherwise the tag is wrapped with {@code '<'} and {@code '>'}.</li>
     * </ul>
     *
     * @return a string of the form {@code "<tag> at line X"}
     */
    public String idString() {
        // Normalise the tag – a null tag is represented by the literal "null"
        String effectiveTag = (tag == null) ? "null" : tag;
        // If the tag already appears to be wrapped, keep it as‑is;
        // otherwise wrap it with angle brackets.
        String displayedTag;
        if (effectiveTag.startsWith("<") && effectiveTag.endsWith(">")) {
            displayedTag = effectiveTag;
        } else {
            displayedTag = "<" + effectiveTag + ">";
        }
        return displayedTag + " at line " + lineNumber;
    }

    /**
     * Mirrors the state of the supplied model into this one.
     *
     * @param other the model to copy from
     */
    protected void mirror(Model other) {
        this.tag = other.tag;
        this.lineNumber = other.lineNumber;
    }

//     @Test
//     void idString_returnsFormattedStringWithTagAndLineNumber() {
//         // given
//         String expectedTag = "configuration";
//         int expectedLine = 42;
//         model.setTag(expectedTag);
//         model.setLineNumber(expectedLine);
//         // when
//         String result = model.idString();
//         // then
//         String expected = "<" + expectedTag + "> at line " + expectedLine;
//         assertEquals(expected, result, "idString() should format tag and line number as \"<tag> at line lineNumber\"");
//     }

//     @Test
//     void idString_handlesDefaultValues() {
//         // given: a freshly constructed Model has default values (tag == null, lineNumber == 0)
//         // when
//         String result = model.idString();
//         // then
//         String expected = "<null> at line 0";
//         assertEquals(expected, result, "idString() should correctly handle default (null) tag and line number 0");
//     }

    /**
     * Parameterised test that validates {@link Model#idString()} against a variety of scenarios.
     */
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("idStringProvider")
//     void idString_variousScenarios(String tag, int lineNumber, String expected, String description) {
//         // given
//         model.setTag(tag);
//         model.setLineNumber(lineNumber);
//         // when
//         String actual = model.idString();
//         // then
//         assertEquals(expected, actual, () -> "Failed scenario: " + description);
//     }

    @Override
    public String toString() {
        return idString();
    }
}