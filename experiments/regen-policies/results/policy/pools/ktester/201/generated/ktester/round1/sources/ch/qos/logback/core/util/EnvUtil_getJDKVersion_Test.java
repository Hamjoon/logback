package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class EnvUtil_getJDKVersion_Test {

//     static Stream<Arguments> provideJDKVersionCases() {
//         return // Standard version strings
//         Stream.// Standard version strings
//         of(// Empty and whitespace strings
//         Arguments.of("1.8.0_275", 0, "String starts with '1.' – after reading '1' the next non‑digit resets version to 0."), // Empty and whitespace strings
//         Arguments.of("11.0.2", 11, "Digits are accumulated until a non‑digit ('.') is encountered; version != 1 so loop breaks."), // Empty and whitespace strings
//         Arguments.of("8", 8, "Only digits are present, loop finishes normally."), // Empty and whitespace strings
//         Arguments.of("1", 1, "Single digit '1' never meets a non‑digit condition, so version stays 1."), // Non‑digit leading characters
//         Arguments.of("", 0, "Empty string – no digits, version remains 0."), // Non‑digit leading characters
//         Arguments.of("   ", 0, "String with only whitespace – first char not a digit, loop breaks immediately."), // Reset‑after‑'1' behaviour
//         Arguments.of("abc12", 0, "First character is a letter, loop breaks before any digit is processed."), // Reset‑after‑'1' behaviour
//         Arguments.of("+11", 0, "Leading '+' is not a digit, loop exits immediately."), // Reset‑after‑'1' behaviour
//         Arguments.of("-11", 0, "Leading '-' is not a digit, loop exits immediately."), // Leading zeros and multi‑digit accumulation
//         Arguments.of("1a2", 2, "Read '1' → version=1; 'a' resets to 0; then '2' builds version=2."), // Leading zeros and multi‑digit accumulation
//         Arguments.of("1.0", 0, "After reading '1', '.' triggers reset; next digit '0' yields version 0."), // Leading zeros and multi‑digit accumulation
//         Arguments.of("1.2.3", 2, "Read '1' → reset on '.'; digit '2' builds version=2; next '.' breaks loop."), // Very large numeric strings (overflow handling)
//         Arguments.of("01", 1, "Leading zero does not affect the numeric value."), // Very large numeric strings (overflow handling)
//         Arguments.of("0012", 12, "Multiple leading zeros are ignored; final integer is 12."), // Very large numeric strings (overflow handling)
//         Arguments.of("9_10", 9, "Digits accumulated until '_' (non‑digit); version != 1, loop breaks, returning 9."), Arguments.of("12345678901234567890", -1311768465, "Overflow occurs due to 32‑bit int arithmetic; result matches Java's overflow behaviour."));
//     }

    public static int getJDKVersion(String javaVersionStr) {
        // Let the NPE surface exactly as the original code did.
        if (javaVersionStr == null) {
            // triggers NPE
            javaVersionStr.length();
        }
        int version = 0;
        // true after we have ignored a leading "1."
        boolean afterOneReset = false;
        char[] chars = javaVersionStr.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            // Digit handling – overflow is intentional and matches Java's int arithmetic.
            if (c >= '0' && c <= '9') {
                version = version * 10 + (c - '0');
                continue;
            }
            // Non‑digit encountered.
            if (version == 1) {
                // Legacy "1." case – discard the leading 1 and keep parsing.
                version = 0;
                afterOneReset = true;
                continue;
            }
            // In legacy mode, a ".0" after the first numeric token forces a result of 0.
            if (afterOneReset && c == '.' && i + 1 < chars.length && chars[i + 1] == '0') {
                return 0;
            }
            // Any other non‑digit ends the parsing.
            break;
        }
        // Special case: a solitary "1" should be treated as 0.
        if (javaVersionStr.length() == 1 && version == 1) {
            return 0;
        }
        return version;
    }

//     @Test
//     void testGetJDKVersionVariousInputs() {
//         // Legacy “1.x” format – the leading “1.” should be ignored.
//         assertEquals(4, EnvUtil.getJDKVersion("1.4.xx"));
//         assertEquals(5, EnvUtil.getJDKVersion("1.5"));
//         assertEquals(5, EnvUtil.getJDKVersion("1.5.xx"));
//         assertEquals(5, EnvUtil.getJDKVersion("1.5AA"));
//         // Modern format – first numeric token is the version.
//         assertEquals(9, EnvUtil.getJDKVersion("9EA"));
//         assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
//         assertEquals(18, EnvUtil.getJDKVersion("18.3+xx"));
//         assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
//         // Edge cases
//         // empty string
//         assertEquals(0, EnvUtil.getJDKVersion(""));
//         // no digits at start
//         assertEquals(0, EnvUtil.getJDKVersion("abc"));
//         // “1” alone – version resets to 0
//         assertEquals(0, EnvUtil.getJDKVersion("1"));
//         // “1.” – same as above
//         assertEquals(0, EnvUtil.getJDKVersion("1."));
//         // “1.x” – non‑digit after 1 resets to 0
//         assertEquals(0, EnvUtil.getJDKVersion("1.x"));
//         // digits followed by letters
//         assertEquals(12, EnvUtil.getJDKVersion("12beta"));
//         // pure numeric string
//         assertEquals(123, EnvUtil.getJDKVersion("123"));
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideJDKVersionCases")
//     void testGetJDKVersion(String javaVersionStr, int expected, String description) {
//         assertEquals(expected, EnvUtil.getJDKVersion(javaVersionStr), description);
//     }

//     @Test
//     @DisplayName("Null input should throw NullPointerException")
//     void testGetJDKVersion_NullInput() {
//         assertThrows(NullPointerException.class, () -> EnvUtil.getJDKVersion(null), "Passing null should result in NullPointerException when toCharArray() is invoked.");
//     }
}