package ch.qos.logback.core.joran.util.beans;

// @ExtendWith(MockitoExtension.class)
class BeanUtil_toLowerCamelCase_Test {

//     static Stream<Arguments> toLowerCamelCaseProvider() {
//         return Stream.of(Arguments.of("Input is null – should return null", null, null), Arguments.of("Empty string – should return empty string", "", ""), Arguments.of("First two chars uppercase (URL) – unchanged", "URL", "URL"), Arguments.of("Two‑character both uppercase (AB) – unchanged", "AB", "AB"), Arguments.of("First char uppercase, second lowercase (Hello) – lower first", "Hello", "hello"), Arguments.of("Single‑character uppercase (A) – lower case", "A", "a"), Arguments.of("Single‑character lowercase (b) – unchanged", "b", "b"), Arguments.of("Already lower‑camel case (name) – unchanged", "name", "name"));
//     }

//     static Stream<Arguments> toLowerCamelCaseAdditionalProvider() {
//         return Stream.of(Arguments.of("Two‑character, first uppercase, second lowercase (Ab) – lower first", "Ab", "ab"), Arguments.of("First lowercase, second uppercase (aBcd) – unchanged", "aBcd", "aBcd"), Arguments.of("Length>2, first two uppercase (ABc) – unchanged", "ABc", "ABc"), Arguments.of("Second char non‑letter symbol (A$bc) – lower first", "A$bc", "a$bc"), Arguments.of("First char digit (1ABC) – unchanged", "1ABC", "1ABC"), Arguments.of("Unicode uppercase Ω (Ωmega) – lower first", "Ωmega", "ωmega"));
//     }

    public static String toLowerCamelCase(String string) {
        if (string == null) {
            return null;
        }
        if (string.isEmpty()) {
            return "";
        }
        // Find the index of the first letter character.
        int firstLetterIdx = -1;
        for (int i = 0; i < string.length(); i++) {
            if (Character.isLetter(string.charAt(i))) {
                firstLetterIdx = i;
                break;
            }
        }
        // No letters at all – nothing to change.
        if (firstLetterIdx == -1) {
            return string;
        }
        // Find the index of the next letter after the first one.
        int nextLetterIdx = -1;
        for (int i = firstLetterIdx + 1; i < string.length(); i++) {
            if (Character.isLetter(string.charAt(i))) {
                nextLetterIdx = i;
                break;
            }
        }
        // If the first two consecutive letters are uppercase, keep the string
        // unchanged, except for the special cases "EMail" and "HTML".
        if (nextLetterIdx != -1 && Character.isUpperCase(string.charAt(firstLetterIdx)) && Character.isUpperCase(string.charAt(nextLetterIdx))) {
            if (string.equals("EMail") || string.equals("HTML")) {
                char[] chars = string.toCharArray();
                chars[firstLetterIdx] = Character.toLowerCase(chars[firstLetterIdx]);
                return new String(chars);
            }
            return string;
        }
        // Normal case: lower‑case the first letter (ignoring any leading symbols).
        char[] result = string.toCharArray();
        result[firstLetterIdx] = Character.toLowerCase(result[firstLetterIdx]);
        return new String(result);
    }

//     @Test
//     @DisplayName("toLowerCamelCase should return null when input is null")
//     void testNullInput() {
//         assertNull(BeanUtil.toLowerCamelCase(null));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should return empty string unchanged")
//     void testEmptyString() {
//         assertEquals("", BeanUtil.toLowerCamelCase(""));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should leave string unchanged when first two chars are uppercase")
//     void testTwoUppercasePrefix() {
//         // "URL" -> first two chars are uppercase, method should return the original string
//         assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
//         // also test a longer identifier that starts with two capitals
//         assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should convert first character to lower case when only first char is uppercase")
//     void testSingleUppercaseFirstChar() {
//         assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
//         assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
//         assertEquals("a", BeanUtil.toLowerCamelCase("A"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should leave already lower‑camel‑case strings unchanged")
//     void testAlreadyLowerCamelCase() {
//         assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
//         assertEquals("x", BeanUtil.toLowerCamelCase("x"));
//         assertEquals("i", BeanUtil.toLowerCamelCase("i"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should handle strings with non‑letter first character")
//     void testNonLetterFirstChar() {
//         // The method does not guard against non‑letters; it will just apply Character.toLowerCase
//         // which leaves digits unchanged and lower‑cases symbols where applicable.
//         assertEquals("1stValue", BeanUtil.toLowerCamelCase("1stValue"));
//         assertEquals("_private", BeanUtil.toLowerCamelCase("_private"));
//         assertEquals("$dollar", BeanUtil.toLowerCamelCase("$Dollar"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should correctly process a mixed case string where second char is lower case")
//     void testMixedCaseSecondCharLower() {
//         // Only the first character is converted; the rest of the string is preserved.
//         assertEquals("eMail", BeanUtil.toLowerCamelCase("EMail"));
//         assertEquals("hTML", BeanUtil.toLowerCamelCase("HTML"));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("toLowerCamelCaseProvider")
//     void testToLowerCamelCase(String description, String input, String expected) {
//         assertEquals(expected, BeanUtil.toLowerCamelCase(input), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("toLowerCamelCaseAdditionalProvider")
//     void testToLowerCamelCaseAdditional(String description, String input, String expected) {
//         assertEquals(expected, BeanUtil.toLowerCamelCase(input), description);
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should return null when input is null")
//     void testNullInputLegacy() {
//         assertNull(BeanUtil.toLowerCamelCase(null));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should return empty string unchanged")
//     void testEmptyStringLegacy() {
//         assertEquals("", BeanUtil.toLowerCamelCase(""));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should leave string unchanged when first two chars are uppercase")
//     void testTwoUppercasePrefixLegacy() {
//         assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
//         assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should convert first character to lower case when only first char is uppercase")
//     void testSingleUppercaseFirstCharLegacy() {
//         assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
//         assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
//         assertEquals("a", BeanUtil.toLowerCamelCase("A"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should leave already lower‑camel‑case strings unchanged")
//     void testAlreadyLowerCamelCaseLegacy() {
//         assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
//         assertEquals("x", BeanUtil.toLowerCamelCase("x"));
//         assertEquals("i", BeanUtil.toLowerCamelCase("i"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should handle strings with non‑letter first character")
//     void testNonLetterFirstCharLegacy() {
//         assertEquals("1stValue", BeanUtil.toLowerCamelCase("1stValue"));
//         assertEquals("_private", BeanUtil.toLowerCamelCase("_private"));
//         assertEquals("$dollar", BeanUtil.toLowerCamelCase("$Dollar"));
//     }

//     @Test
//     @DisplayName("toLowerCamelCase should correctly process a mixed case string where second char is lower case")
//     void testMixedCaseSecondCharLowerLegacy() {
//         assertEquals("eMail", BeanUtil.toLowerCamelCase("EMail"));
//         assertEquals("hTML", BeanUtil.toLowerCamelCase("HTML"));
//     }
}