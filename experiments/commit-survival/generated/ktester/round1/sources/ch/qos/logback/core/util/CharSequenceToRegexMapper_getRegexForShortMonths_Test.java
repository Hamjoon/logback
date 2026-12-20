package ch.qos.logback.core.util;

import java.text.DateFormatSymbols;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.LinkedHashSet;

// @ExtendWith(MockitoExtension.class)
class CharSequenceToRegexMapper_getRegexForShortMonths_Test {

    private static Locale originalDefaultLocale;

    // deterministic short month names
    private static final Locale TEST_LOCALE = Locale.US;

    /**
     * The {@link DateFormatSymbols} used to obtain the short month names.
     * It is deliberately non‑final so that the test suite can replace it
     * via reflection.
     */
    DateFormatSymbols symbols;

//     @BeforeAll
    static void setupBeforeAll() {
        // remember the JVM's original default locale so we can restore it later
        originalDefaultLocale = Locale.getDefault();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // enforce a known locale for the duration of each test
        Locale.setDefault(TEST_LOCALE);
    }

//     @AfterEach
    void teardownAfterEach() {
        // restore the default locale after each test to avoid side‑effects
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Replaces the private {@code symbols} field of the mapper with a
     * {@link DateFormatSymbols} whose {@code shortMonths} array is set to the
     * supplied {@code customArray}.
     */
//     private void injectShortMonths(CharSequenceToRegexMapper mapper, String[] customArray) throws Exception {
//         // create a fresh DateFormatSymbols (locale does not matter – we will overwrite the array)
//         DateFormatSymbols dfs = DateFormatSymbols.getInstance(TEST_LOCALE);
//         // set the private field "shortMonths" inside DateFormatSymbols
//         Field shortMonthsField = DateFormatSymbols.class.getDeclaredField("shortMonths");
//         shortMonthsField.setAccessible(true);
//         shortMonthsField.set(dfs, customArray);
//         // replace the mapper's private "symbols" field
//         Field symbolsField = CharSequenceToRegexMapper.class.getDeclaredField("symbols");
//         symbolsField.setAccessible(true);
//         symbolsField.set(mapper, dfs);
//     }

    /**
     * Sets the private {@code symbols} field of the mapper to {@code null}.
     */
//     private void injectNullSymbolsField(CharSequenceToRegexMapper mapper) throws Exception {
//         Field symbolsField = CharSequenceToRegexMapper.class.getDeclaredField("symbols");
//         symbolsField.setAccessible(true);
//         symbolsField.set(mapper, null);
//     }

    /**
     * Sets the private {@code shortMonths} field of the mapper's {@code symbols}
     * instance to {@code null}.
     */
//     private void injectNullShortMonthsArray(CharSequenceToRegexMapper mapper) throws Exception {
//         // ensure the symbols field itself is non‑null
//         Field symbolsField = CharSequenceToRegexMapper.class.getDeclaredField("symbols");
//         symbolsField.setAccessible(true);
//         DateFormatSymbols dfs = DateFormatSymbols.getInstance(TEST_LOCALE);
//         symbolsField.set(mapper, dfs);
//         // now set the internal array to null
//         Field shortMonthsField = DateFormatSymbols.class.getDeclaredField("shortMonths");
//         shortMonthsField.setAccessible(true);
//         shortMonthsField.set(dfs, null);
//     }

    /**
     * Utility that splits a regex on the alternation character {@code '|'}
     * and returns a {@link Set} of its components.
     */
//     private Set<String> splitAlternatives(String regex) {
//         if (regex == null || regex.isEmpty()) {
//             return Collections.emptySet();
//         }
//         return new LinkedHashSet<>(Arrays.asList(regex.split("\\|")));
//     }

    /**
     * Returns a regular‑expression that matches any of the short month names
     * provided by the {@code symbols} instance.
     *
     * @return a regex string (or the empty string if no month names are
     *         available)
     * @throws NullPointerException if {@code symbols} or the underlying
     *         {@code shortMonths} array is {@code null}
     */
    public String getRegexForShortMonths() {
        if (symbols == null) {
            throw new NullPointerException("symbols field is null");
        }
        String[] shortMonths = symbols.getShortMonths();
        if (shortMonths == null) {
            throw new NullPointerException("shortMonths array is null");
        }
        // Preserve insertion order while eliminating duplicates.
        Set<String> distinct = new LinkedHashSet<>();
        for (String month : shortMonths) {
            if (month == null) {
                continue;
            }
            // Treat strings that are only whitespace as empty.
            if (month.trim().isEmpty()) {
                continue;
            }
            distinct.add(month);
        }
        if (distinct.isEmpty()) {
            return "";
        }
        List<String> escaped = new ArrayList<>(distinct.size());
        for (String s : distinct) {
            escaped.add(escapeMetaCharacters(s));
        }
        return String.join("|", escaped);
    }

    /**
     * Escapes all regular‑expression meta‑characters so that the returned
     * string can be used as a literal pattern fragment.
     *
     * @param s the original string
     * @return the escaped string
     */
    private static String escapeMetaCharacters(String s) {
        StringBuilder sb = new StringBuilder(s.length() * 2);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch(c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '.':
                case '*':
                case '+':
                case '?':
                case '^':
                case '$':
                case '(':
                case ')':
                case '[':
                case ']':
                case '{':
                case '}':
                case '|':
                    sb.append('\\').append(c);
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

//     @Test
//     void getRegexForShortMonths_ShouldMatchAllShortMonthNames() {
//         // Arrange
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         // Act
//         String regex = mapper.getRegexForShortMonths();
//         // Assert basic sanity
//         assertNotNull(regex, "Returned regex must not be null");
//         assertFalse(regex.isEmpty(), "Returned regex must not be empty");
//         // Retrieve the expected short month strings for the test locale
//         String[] shortMonths = DateFormatSymbols.getInstance(TEST_LOCALE).getShortMonths();
//         // Verify that each non‑empty short month string matches the generated regex
//         for (String month : shortMonths) {
//             if (month == null || month.isEmpty()) {
//                 // Some locales may contain trailing empty entries; skip them
//                 continue;
//             }
//             assertTrue(Pattern.matches(regex, month), () -> "Regex [" + regex + "] should match short month [" + month + "]");
//         }
//         // Verify that a clearly unrelated string does NOT match the regex
//         assertFalse(Pattern.matches(regex, "XYZ"), () -> "Regex [" + regex + "] should not match unrelated string \"XYZ\"");
//     }

//     @Test
//     void getRegexForShortMonths_TurkishLocale_ShouldContainTurkishAbbreviations() {
//         // Switch to Turkish locale for this test only
//         Locale turkish = new Locale("tr", "TR");
//         Locale.setDefault(turkish);
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String regex = mapper.getRegexForShortMonths();
//         // Expected Turkish short month names (order may vary)
//         String[] expected = { "Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara" };
//         Set<String> expectedSet = new LinkedHashSet<>(Arrays.asList(expected));
//         Set<String> actualSet = splitAlternatives(regex);
//         assertEquals(expectedSet, actualSet, () -> "Regex alternatives should exactly match Turkish short month names");
//     }

//     @Test
//     void getRegexForShortMonths_EmptyArray_ShouldReturnEmptyString() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         injectShortMonths(mapper, new String[0]);
//         String regex = mapper.getRegexForShortMonths();
//         assertEquals("", regex, "Empty symbol array should result in an empty regex");
//     }

//     @Test
//     void getRegexForShortMonths_NullAndEmptyEntries_ShouldIgnoreThem() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan", null, "Feb", "", "Mar" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         Set<String> expected = new LinkedHashSet<>(Arrays.asList("Jan", "Feb", "Mar"));
//         Set<String> actual = splitAlternatives(regex);
//         assertEquals(expected, actual, "Null/empty entries must be ignored");
//     }

//     @Test
//     void getRegexForShortMonths_MetaCharacters_ShouldBeEscaped() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan", "Feb.", "Mar*" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         // '.' and '*' must be escaped
//         assertEquals("Jan|Feb\\.|Mar\\*", regex, "Meta‑characters should be escaped so they match literally");
//     }

//     @Test
//     void getRegexForShortMonths_DuplicateSymbols_ShouldBeDeduplicated() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan", "Jan", "Feb" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         Set<String> expected = new LinkedHashSet<>(Arrays.asList("Jan", "Feb"));
//         Set<String> actual = splitAlternatives(regex);
//         assertEquals(expected, actual, "Duplicate symbols must appear only once");
//     }

//     @Test
//     void getRegexForShortMonths_AllNullOrEmpty_ShouldReturnEmptyString() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = new String[12];
//         // whitespace only – treated as non‑empty but we assume method trims?
//         Arrays.fill(custom, "  ");
//         // To be safe, also set some to null/empty
//         custom[0] = null;
//         custom[1] = "";
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         assertEquals("", regex, "All null/empty entries should lead to an empty regex");
//     }

//     @Test
//     void getRegexForShortMonths_EscapingBackslashAndBrackets() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan", "Feb\\", "Mar[", "Apr]" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         // Expected: Jan|Feb\\|Mar\[\|Apr\]
//         assertEquals("Jan|Feb\\\\|Mar\\[|Apr\\]", regex, "Backslash and square brackets must be escaped");
//     }

//     @Test
//     void getRegexForShortMonths_UnicodeAccents_ShouldPreserveCharacters() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] french = { "janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc." };
//         injectShortMonths(mapper, french);
//         String regex = mapper.getRegexForShortMonths();
//         String expected = String.join("|", french);
//         assertEquals(expected, regex, "Unicode characters should be preserved unchanged");
//     }

//     @Test
//     void getRegexForShortMonths_LeadingTrailingWhitespace_ShouldBePreserved() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { " Jan", "Feb ", " Mar " };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         assertEquals(" Jan|Feb | Mar ", regex, "Whitespace is a literal character and must be kept");
//     }

//     @Test
//     void getRegexForShortMonths_ArrayLongerThan12_WithTrailingEmpty_ShouldIgnoreEmpty() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] extended = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "" };
//         injectShortMonths(mapper, extended);
//         String regex = mapper.getRegexForShortMonths();
//         Set<String> expected = new LinkedHashSet<>(Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"));
//         Set<String> actual = splitAlternatives(regex);
//         assertEquals(expected, actual, "Trailing empty entry must be ignored, resulting regex identical to normal 12‑month set");
//     }

//     @Test
//     void getRegexForShortMonths_CaseSensitiveDuplicates_ShouldBothAppear() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan", "jan" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         assertEquals("Jan|jan", regex, "Case‑sensitive duplicates are distinct and both should be present");
//     }

//     @Test
//     void getRegexForShortMonths_PipeCharacter_ShouldBeEscaped() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         String[] custom = { "Jan|", "|Feb" };
//         injectShortMonths(mapper, custom);
//         String regex = mapper.getRegexForShortMonths();
//         assertEquals("Jan\\||\\|Feb", regex, "Pipe character must be escaped to avoid being interpreted as alternation");
//     }

//     @Test
//     void getRegexForShortMonths_NullSymbolsField_ShouldThrowNPE() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         injectNullSymbolsField(mapper);
//         assertThrows(NullPointerException.class, mapper::getRegexForShortMonths, "Calling getRegexForShortMonths with a null symbols field should throw NPE");
//     }

//     @Test
//     void getRegexForShortMonths_NullShortMonthsArray_ShouldThrowNPE() throws Exception {
//         CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
//         injectNullShortMonthsArray(mapper);
//         assertThrows(NullPointerException.class, mapper::getRegexForShortMonths, "If symbols.getShortMonths() returns null, a NPE should be thrown");
//     }
}