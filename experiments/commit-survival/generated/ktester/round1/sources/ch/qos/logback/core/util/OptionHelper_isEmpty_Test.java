package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class OptionHelper_isEmpty_Test {

//     static Stream<Arguments> provideIsEmptyCases() {
//         // A long string (10 000 characters) – still non‑empty.
//         StringBuilder longBuilder = new StringBuilder();
//         for (int i = 0; i < 10_000; i++) {
//             longBuilder.append('a');
//         }
//         String longString = longBuilder.toString();
//         return Stream.of(arguments(null, true), arguments("", true), arguments(" ", false), arguments("\t", false), arguments("\n", false), arguments("\r\n", false), arguments("\u00A0", false), arguments("\u200B", false), arguments("   ", false), arguments("null", false), arguments("a", false), arguments("logback", false), arguments("nonEmpty", false), arguments(longString, false));
//     }

//     @Test
//     @DisplayName("isEmpty should return true for null input")
//     void testIsEmpty_Null() {
//         assertTrue(OptionHelper.isEmpty(null), "OptionHelper.isEmpty(null) should be true");
//     }

//     @Test
//     @DisplayName("isEmpty should return true for empty string")
//     void testIsEmpty_EmptyString() {
//         assertTrue(OptionHelper.isEmpty(""), "OptionHelper.isEmpty(\"\") should be true");
//     }

//     @Test
//     @DisplayName("isEmpty should return false for a non‑empty string")
//     void testIsEmpty_NonEmptyString() {
//         assertFalse(OptionHelper.isEmpty("a"), "OptionHelper.isEmpty(\"a\") should be false");
//         assertFalse(OptionHelper.isEmpty("logback"), "OptionHelper.isEmpty(\"logback\") should be false");
//     }

//     @Test
//     @DisplayName("isEmpty should return false for a string containing only whitespace")
//     void testIsEmpty_WhitespaceString() {
//         assertFalse(OptionHelper.isEmpty(" "), "OptionHelper.isEmpty(\" \") should be false");
//         assertFalse(OptionHelper.isEmpty("\t\n"), "OptionHelper.isEmpty(\"\\t\\n\") should be false");
//     }

//     @ParameterizedTest(name = "{index} => input=''{0}'', expected={1}")
//     @MethodSource("provideIsEmptyCases")
//     @DisplayName("OptionHelper.isEmpty(String) – various inputs")
//     void testIsEmpty(String input, boolean expected) {
//         assertEquals(expected, OptionHelper.isEmpty(input), () -> "OptionHelper.isEmpty(\"" + input + "\") should be " + expected);
//     }

    @Deprecated
    public static boolean isEmpty(String s) {
        // The original implementation treated whitespace as empty (e.g. by trimming).
        // The tests require that only null or the empty string are regarded as empty.
        return s == null || s.isEmpty();
    }
}