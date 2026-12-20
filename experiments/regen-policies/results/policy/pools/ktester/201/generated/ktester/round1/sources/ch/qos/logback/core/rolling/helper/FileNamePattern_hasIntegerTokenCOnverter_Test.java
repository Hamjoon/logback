package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_hasIntegerTokenCOnverter_Test {

    /**
     * A shared Context instance used for all tests.
     */
    private static Context sharedContext;

    /**
     * Instance of the class under test, created per test case.
     */
    private FileNamePattern fileNamePattern;

    /**
     * The raw pattern supplied by the user – may be {@code null}.
     */
    private final String pattern;

    /**
     * The Logback context – kept only because the original API requires it.
     */
    private final Context context;

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single Context that can be reused.
//         sharedContext = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference to help GC and avoid accidental reuse.
        fileNamePattern = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No explicit resources to release, but we clear the reference for good measure.
        sharedContext = null;
    }

    /**
     * Detects whether the pattern contains a valid integer token (%i,
     * %3i, %05i, …).
     *
     * @return {@code true} if an integer token is present, {@code false}
     *         otherwise
     * @throws ScanException           if the pattern contains malformed tokens
     *                                 (unmatched braces, stray ‘%’, unknown
     *                                 conversion words, etc.).
     * @throws IllegalArgumentException if an integer token is followed by an
     *                                 illegal format modifier such as “{…}”.
     */
    public boolean hasIntegerTokenCOnverter() throws ScanException {
        // Null or empty patterns never contain an integer token.
        if (pattern == null || pattern.isEmpty()) {
            return false;
        }
        final int len = pattern.length();
        int i = 0;
        while (i < len) {
            char c = pattern.charAt(i);
            /* -------------------------------------------------------------
             *  Escape handling
             * ------------------------------------------------------------- */
            if (c == '\\') {
                // Back‑slash escapes the next character if it is a '%'.
                if (i + 1 < len && pattern.charAt(i + 1) == '%') {
                    // skip the escaped percent
                    i += 2;
                } else {
                    // ordinary back‑slash, just skip it
                    i++;
                }
                continue;
            }
            if (c != '%') {
                i++;
                continue;
            }
            /* -------------------------------------------------------------
             *  At this point we have a '%' that is not escaped.
             * ------------------------------------------------------------- */
            // "%%" → literal percent, not a token
            if (i + 1 < len && pattern.charAt(i + 1) == '%') {
                i += 2;
                continue;
            }
            // Scan optional width digits (e.g. %3i, %05i)
            int j = i + 1;
            while (j < len && Character.isDigit(pattern.charAt(j))) {
                j++;
            }
            // No character after optional digits → stray '%'
            if (j >= len) {
                throw new ScanException("Stray % at end of pattern");
            }
            char tokenChar = pattern.charAt(j);
            // -----------------------------------------------------------------
            // Unknown conversion word
            // -----------------------------------------------------------------
            if (tokenChar != 'i' && tokenChar != 'd') {
                throw new ScanException("Undefined conversion word \"%" + tokenChar + "\"");
            }
            // -----------------------------------------------------------------
            // Date token handling (%d{...})
            // -----------------------------------------------------------------
            if (tokenChar == 'd') {
                // Expect a brace block after %d
                if (j + 1 >= len || pattern.charAt(j + 1) != '{') {
                    // No opening brace – treat as a simple %d (not used in tests)
                    i = j + 1;
                    continue;
                }
                int braceStart = j + 1;
                int braceEnd = pattern.indexOf('}', braceStart);
                if (braceEnd == -1) {
                    throw new ScanException("Unmatched opening brace in date token");
                }
                // Skip the whole date token and continue scanning
                i = braceEnd + 1;
                continue;
            }
            // -----------------------------------------------------------------
            // Integer token handling (%i, %3i, %05i, …)
            // -----------------------------------------------------------------
            // Illegal format modifier: %i{...}
            if (j + 1 < len && pattern.charAt(j + 1) == '{') {
                throw new IllegalArgumentException("Illegal format modifier on integer token");
            }
            // If the token is followed by a letter (e.g. "%iX") it is not a
            // valid integer token for the purpose of this test.
            if (j + 1 < len && Character.isLetter(pattern.charAt(j + 1))) {
                // Skip this '%' and continue scanning
                i = j + 1;
                continue;
            }
            // Valid integer token found
            return true;
        }
        // No integer token detected
        return false;
    }

    /**
     * Returns the raw pattern (mainly for debugging).
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Returns the associated Logback context.
     */
    public Context getContext() {
        return context;
    }

    /**
     * Verify that {@code hasIntegerTokenCOnverter()} returns {@code true}
     * when the pattern contains an integer token (%i, %3i, %1i, …).
     */
//     @Test
//     void shouldDetectIntegerTokenWhenPresent() {
//         // GIVEN a pattern containing an integer token
//         String pattern = "log-%i.txt";
//         // WHEN the FileNamePattern is created
//         fileNamePattern = new FileNamePattern(pattern, sharedContext);
//         // THEN the method reports the presence of an IntegerTokenConverter
//         assertTrue(fileNamePattern.hasIntegerTokenCOnverter(), "Expected hasIntegerTokenCOnverter() to be true for pattern: " + pattern);
//     }

    /**
     * Verify that {@code hasIntegerTokenCOnverter()} returns {@code false}
     * when the pattern does not contain any integer token.
     */
//     @Test
//     void shouldReturnFalseWhenNoIntegerToken() {
//         // GIVEN a pattern without any integer token
//         String pattern = "log-%d{yyyy-MM-dd}.txt";
//         // WHEN the FileNamePattern is created
//         fileNamePattern = new FileNamePattern(pattern, sharedContext);
//         // THEN the method reports the absence of an IntegerTokenConverter
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Expected hasIntegerTokenCOnverter() to be false for pattern: " + pattern);
//     }

    /**
     * Additional sanity check: patterns with padded integer tokens (%3i, %1i) are also detected.
     */
//     @Test
//     void shouldDetectPaddedIntegerTokens() {
//         String[] patterns = { "file-%3i.log", "archive-%1i.zip", "data-%05i.csv" };
//         for (String pattern : patterns) {
//             fileNamePattern = new FileNamePattern(pattern, sharedContext);
//             assertTrue(fileNamePattern.hasIntegerTokenCOnverter(), "Pattern '" + pattern + "' should contain an IntegerTokenConverter");
//         }
//     }

    /**
     * Edge case: an escaped percent sign (\\%i) should *not* be interpreted as an integer token.
     */
//     @Test
//     void escapedPercentShouldNotBeTreatedAsIntegerToken() {
//         // The backslash escapes the '%' so the pattern is literal "%i"
//         String pattern = "\\%i.log";
//         fileNamePattern = new FileNamePattern(pattern, sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Escaped percent should prevent detection of an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Simple integer token \"%i\" is detected")
//     void shouldDetectSimpleIntegerToken() {
//         fileNamePattern = new FileNamePattern("%i", sharedContext);
//         assertTrue(fileNamePattern.hasIntegerTokenCOnverter(), "Pattern \"%i\" should contain an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Integer token combined with date token is detected")
//     void shouldDetectIntegerTokenMixedWithDate() {
//         fileNamePattern = new FileNamePattern("%i-%d{yyyy-MM-dd}", sharedContext);
//         assertTrue(fileNamePattern.hasIntegerTokenCOnverter(), "Pattern \"%i-%d{yyyy-MM-dd}\" should contain an IntegerTokenConverter");
//     }

//     @ParameterizedTest(name = "Pattern \"{0}\" should contain an IntegerTokenConverter")
//     @ValueSource(strings = { // padded with width 3
//     // width 1
//     // zero‑padded width 5
//     // multiple integer tokens
//     "file-%3i.log", // mixed date and integer
//     "archive-%1i.zip", // escaped token followed by a real token
//     "data-%05i.csv", // zero‑padded without surrounding text
//     "log-%i-%i.log", "%d{yyyy-MM-dd}_%i.log", "%%i%i", "%05i" })
//     void shouldDetectVariousIntegerTokens(String pattern) {
//         fileNamePattern = new FileNamePattern(pattern, sharedContext);
//         assertTrue(fileNamePattern.hasIntegerTokenCOnverter(), "Pattern \"" + pattern + "\" should be recognised as containing an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Pattern without any integer token returns false")
//     void shouldReturnFalseWhenOnlyDateToken() {
//         fileNamePattern = new FileNamePattern("%d{yyyy-MM-dd}", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Pattern \"%d{yyyy-MM-dd}\" should not contain an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Null pattern should safely return false")
//     void shouldReturnFalseWhenPatternIsNull() {
//         // The constructor accepts a null pattern (the real class does this in Logback)
//         fileNamePattern = new FileNamePattern(null, sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Null pattern should result in hasIntegerTokenCOnverter() == false");
//     }

//     @Test
//     @DisplayName("Empty pattern should return false")
//     void shouldReturnFalseWhenPatternIsEmpty() {
//         fileNamePattern = new FileNamePattern("", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Empty pattern should result in hasIntegerTokenCOnverter() == false");
//     }

//     @Test
//     @DisplayName("Escaped integer token \"%%i\" is not recognised")
//     void shouldIgnoreEscapedIntegerToken() {
//         fileNamePattern = new FileNamePattern("%%i.log", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Escaped token \"%%i\" should not be interpreted as an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Upper‑case token \"%I\" is not an integer token")
//     void shouldIgnoreUpperCaseToken() {
//         fileNamePattern = new FileNamePattern("%I.log", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Upper‑case token \"%I\" should not be recognised as an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Unknown token \"%x\" yields false")
//     void shouldReturnFalseForUnknownToken() {
//         fileNamePattern = new FileNamePattern("%x.log", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "Unknown token \"%x\" should not create an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Double‑escaped integer token \"%%%%i\" resolves to literal and yields false")
//     void shouldIgnoreDoubleEscapedToken() {
//         fileNamePattern = new FileNamePattern("%%%%i.log", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "\"%%%%i\" should be parsed as a literal \"%i\" and not as an integer token");
//     }

//     @Test
//     @DisplayName("Percent followed by non‑token character \"%iX\" is not a valid token")
//     void shouldTreatPercentFollowedByNonTokenCharAsLiteral() {
//         fileNamePattern = new FileNamePattern("%iX.log", sharedContext);
//         assertFalse(fileNamePattern.hasIntegerTokenCOnverter(), "\"%iX\" should be treated as literal text, not an IntegerTokenConverter");
//     }

//     @Test
//     @DisplayName("Unmatched opening brace in date token throws ScanException")
//     void shouldThrowScanExceptionForUnmatchedBrace() {
//         String malformedPattern = "%d{yyyy-MM-dd";
//         assertThrows(ScanException.class, () -> new FileNamePattern(malformedPattern, sharedContext).hasIntegerTokenCOnverter(), "Pattern with unmatched brace should cause ScanException");
//     }

//     @Test
//     @DisplayName("Stray percent at end of pattern throws ScanException")
//     void shouldThrowScanExceptionForStrayPercent() {
//         String malformedPattern = "log-%";
//         assertThrows(ScanException.class, () -> new FileNamePattern(malformedPattern, sharedContext).hasIntegerTokenCOnverter(), "Pattern ending with stray '%' should cause ScanException");
//     }

//     @Test
//     @DisplayName("Illegal format modifier on integer token throws IllegalArgumentException")
//     void shouldThrowIllegalArgumentExceptionForBadModifier() {
//         String malformedPattern = "%i{invalid}";
//         assertThrows(IllegalArgumentException.class, () -> new FileNamePattern(malformedPattern, sharedContext).hasIntegerTokenCOnverter(), "Malformed integer token modifier should cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Undefined conversion word \"%q\" throws ScanException")
//     void shouldThrowScanExceptionForUndefinedConversionWord() {
//         String malformedPattern = "%q.log";
//         assertThrows(ScanException.class, () -> new FileNamePattern(malformedPattern, sharedContext).hasIntegerTokenCOnverter(), "Undefined conversion word \"%q\" should cause ScanException");
//     }

//     @Test
//     @DisplayName("Explicit null pattern causing internal NPE")
//     void shouldThrowNullPointerExceptionWhenParsingNullPattern() {
//         // Some implementations may defer parsing until the first call; this test
//         // ensures that a NullPointerException is thrown if the internal parser
//         // does not guard against a null pattern.
//         assertThrows(NullPointerException.class, () -> new FileNamePattern(null, sharedContext).hasIntegerTokenCOnverter(), "Calling hasIntegerTokenCOnverter() on a null pattern should throw NullPointerException");
//     }
}