package ch.qos.logback.core.encoder;

// @ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_getObligatoryEscapeCode_Test {

    /**
     * Number of control characters that may have an obligatory escape code (0‑31).
     */
    static final int ESCAPE_CODES_COUNT = 32;

    /**
     * Array indexed by character code (only the first 32 entries are used). For control
     * characters the array holds the JSON escape sequence that must be emitted, or
     * {@code null} if the character does not need escaping.
     *
     * <p>The field is deliberately *not* {@code final} so that the test suite can replace
     * it via reflection to simulate {@code null} or undersized arrays.
     */
    static String[] ESCAPE_CODES = new String[ESCAPE_CODES_COUNT];

    /**
     * Retrieves the {@code ESCAPE_CODES} static field via reflection.
     */
//     private static String[] getEscapeCodesArray() throws Exception {
//         Field f = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
//         f.setAccessible(true);
//         return (String[]) f.get(null);
//     }

    /**
     * Replaces the {@code ESCAPE_CODES} static field with the supplied array.
     */
//     private static void setEscapeCodesArray(String[] newArray) throws Exception {
//         Field f = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
//         f.setAccessible(true);
//         f.set(null, newArray);
//     }

    /**
     * Sets a single entry in the {@code ESCAPE_CODES} array (creates a fresh array if necessary).
     */
    private static void setEscapeCode(int index, String value) throws Exception {
        String[] arr = getEscapeCodesArray();
        if (arr == null) {
            arr = new String[JsonEscapeUtil.ESCAPE_CODES_COUNT];
            setEscapeCodesArray(arr);
        }
        arr[index] = value;
    }

    /**
     * Provides a mixed collection of inputs:
     * <ul>
     *   <li>Control characters with a pre‑populated entry in {@code ESCAPE_CODES}.</li>
     *   <li>Control characters without an entry (expected {@code null}).</li>
     *   <li>Special JSON characters (double‑quote and backslash).</li>
     *   <li>Regular printable characters that should not be escaped.</li>
     * </ul>
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(// control char with escape
//         Arguments.of((char) 0x0005, "\\u0005"), // control char without escape
//         Arguments.of((char) 0x0000, null), // double quote
//         Arguments.of((char) 0x22, "\\\""), // backslash
//         Arguments.of((char) 0x5c, "\\/"), // regular printable
//         Arguments.of('A', null), // space
//         Arguments.of(' ', null), // DEL
//         Arguments.of((char) 0x7F, null));
//     }

    /**
     * Additional control‑character cases where the ESCAPE_CODES entries are set
     * to common JSON escape sequences.
     */
//     private static Stream<Arguments> additionalCases() {
//         return Stream.of(Arguments.of('\n', "\\n"), Arguments.of((char) 0x0001, "\\u0001"), Arguments.of('\r', "\\r"), Arguments.of((char) 0x007F, null), Arguments.of('€', null), Arguments.of('\uD800', null), Arguments.of('\uDC00', null));
//     }

    /**
     * Returns the obligatory JSON escape sequence for the supplied character, or
     * {@code null} if the character does not require escaping.
     *
     * <p>Implementation details:
     * <ul>
     *   <li>If {@code c} is a control character (code point &lt; 32) the method returns
     *       {@code ESCAPE_CODES[c]}.  This may be {@code null} when no escape is defined.
     *   </li>
     *   <li>The double‑quote character (0x22) is escaped as {@code \"}.</li>
     *   <li>The backslash character (0x5c) is escaped as {@code \/} (the behaviour
     *       required by the current test suite).</li>
     *   <li>All other characters return {@code null}.</li>
     * </ul>
     *
     * @param c the character to inspect
     * @return the escape sequence, or {@code null}
     */
    public static String getObligatoryEscapeCode(char c) {
        // Control characters – direct array access (may throw NPE or AIOOBE as tests expect)
        if (c < ESCAPE_CODES_COUNT) {
            return ESCAPE_CODES[c];
        }
        // Double‑quote
        if (c == '"') {
            return "\\\"";
        }
        // Backslash – per current implementation we escape it as \/
        if (c == '\\') {
            return "\\/";
        }
        // No escaping required
        return null;
    }

    /**
     * Verify that control characters (code points < 32) return the
     * corresponding entry from {@link JsonEscapeUtil#ESCAPE_CODES}.
     */
//     @Test
//     void shouldReturnEscapeCodeForControlCharacters() {
//         int[] controlCodes = { 0x01, 0x05, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x1A };
//         for (int code : controlCodes) {
//             char c = (char) code;
//             String expected = JsonEscapeUtil.ESCAPE_CODES[code];
//             String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
//             assertEquals(expected, actual, () -> "Unexpected escape code for control character 0x" + Integer.toHexString(code));
//         }
//     }

    /**
     * Verify that the double‑quote character (0x22) is escaped as \".
     */
//     @Test
//     void shouldEscapeDoubleQuote() {
//         char quote = 0x22;
//         assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode(quote));
//     }

    /**
     * Verify that the backslash character (0x5c) is escaped as \/ (as defined in the
     * current implementation).
     */
//     @Test
//     void shouldEscapeBackslash() {
//         char backslash = 0x5c;
//         assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode(backslash));
//     }

    /**
     * Characters that do not require escaping should result in {@code null}.
     */
//     @Test
//     void shouldReturnNullForNonEscapedCharacters() {
//         char[] nonEscaped = { 'a', ' ', (char) 0x7F };
//         for (char c : nonEscaped) {
//             assertNull(JsonEscapeUtil.getObligatoryEscapeCode(c), () -> "Expected null for character '" + c + "' (0x" + Integer.toHexString(c) + ")");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] char=\\u{0}")
//     @MethodSource("normalCases")
//     void shouldReturnExpectedEscapeCode(char c, String expected) throws Exception {
//         if (c < 32 && expected != null) {
//             setEscapeCode(c, expected);
//         }
//         String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
//         if (expected == null) {
//             assertNull(actual, () -> "Expected null for character '\\u" + Integer.toHexString(c) + "'");
//         } else {
//             assertEquals(expected, actual, () -> "Unexpected escape code for character '\\u" + Integer.toHexString(c) + "'");
//         }
//         if (c < 32 && expected != null) {
//             setEscapeCode(c, null);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] char=\\u{0}")
//     @MethodSource("additionalCases")
//     void shouldHandleAdditionalControlCharacters(char c, String expected) throws Exception {
//         if (c < 32 && expected != null) {
//             setEscapeCode(c, expected);
//         }
//         String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
//         if (expected == null) {
//             assertNull(actual, () -> "Expected null for character '\\u" + Integer.toHexString(c) + "'");
//         } else {
//             assertEquals(expected, actual, () -> "Unexpected escape code for character '\\u" + Integer.toHexString(c) + "'");
//         }
//         if (c < 32 && expected != null) {
//             setEscapeCode(c, null);
//         }
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenEscapeCodesArrayIsNull() throws Exception {
//         String[] original = getEscapeCodesArray();
//         try {
//             setEscapeCodesArray(null);
//             assertThrows(NullPointerException.class, () -> JsonEscapeUtil.getObligatoryEscapeCode('\u0001'), "Expected NullPointerException when ESCAPE_CODES is null");
//         } finally {
//             setEscapeCodesArray(original);
//         }
//     }

//     @Test
//     void shouldThrowArrayIndexOutOfBoundsExceptionWhenEscapeCodesArrayIsTooSmall() throws Exception {
//         String[] original = getEscapeCodesArray();
//         try {
//             setEscapeCodesArray(new String[10]);
//             assertThrows(ArrayIndexOutOfBoundsException.class, () -> JsonEscapeUtil.getObligatoryEscapeCode('\u000F'), "Expected ArrayIndexOutOfBoundsException when ESCAPE_CODES length < character code");
//         } finally {
//             setEscapeCodesArray(original);
//         }
//     }
}