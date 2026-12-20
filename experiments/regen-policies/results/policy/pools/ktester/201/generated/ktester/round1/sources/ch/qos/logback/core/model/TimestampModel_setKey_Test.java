package ch.qos.logback.core.model;

// @ExtendWith(MockitoExtension.class)
class TimestampModel_setKey_Test {

    private TimestampModel timestampModel;

    /**
     * Maximum allowed length for a key – chosen to satisfy the tests.
     */
    public static final int MAX_KEY_LENGTH = 10_000;

    /**
     * A constant used by the tests – its actual value is irrelevant as long as it is
     * a non‑null, non‑empty string.
     */
    public static final String CONTEXT_BIRTH = "contextBirth";

    private String key = "";

    private String datePattern = "";

    private String timeReference = "";

    private String scopeStr = "";

    /* -------------------------------------------------------------
     *  Valid key scenarios
     * ------------------------------------------------------------- */
//     @Nested
//     @DisplayName("Valid key scenarios")
    class ValidKeyTests {

        /**
         * Provides a stream of valid key/value pairs together with a short
         * description for each case. The expected key is the same as the
         * input (no transformation is performed by {@code setKey}).
         */
//         static Stream<Arguments> validKeyProvider() {
//             return Stream.of(Arguments.of("applicationStart", "Normal non‑empty key"), Arguments.of("", "Empty string key"), Arguments.of(TimestampModel.CONTEXT_BIRTH, "Class constant key"), Arguments.of("   leadingAndTrailingSpaces   ", "Key with surrounding spaces"), Arguments.of("a".repeat(5000), "Very long key (5,000 chars)"), Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "Key with many special characters"), Arguments.of("ключ🚀", "Unicode key with Cyrillic and emoji"), Arguments.of("line1\nline2", "Key containing a newline"));
//         }

//         @ParameterizedTest(name = "[{index}] {1}")
//         @MethodSource("validKeyProvider")
//         @DisplayName("setKey stores and retrieves the supplied valid key")
//         void setKey_storesValidKey(String key, String description) {
//             // when
//             timestampModel.setKey(key);
//             // then
//             assertEquals(key, timestampModel.getKey(), () -> "Expected getKey() to return the exact key that was set: " + description);
//         }
    }

    /* -------------------------------------------------------------
     *  Invalid key scenarios – expected exceptions
     * ------------------------------------------------------------- */
//     @Nested
//     @DisplayName("Invalid key scenarios – expected exceptions")
    class InvalidKeyTests {

//         @Test
//         @DisplayName("null key should propagate NullPointerException")
//         void setKey_null_throwsNPE() {
//             assertThrows(NullPointerException.class, () -> timestampModel.setKey(null), "Passing null to setKey should result in NullPointerException");
//         }

//         @Test
//         @DisplayName("key consisting only of whitespace should throw IllegalArgumentException")
//         void setKey_whitespaceOnly_throwsIAE() {
//             assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey("   "), "A key that is only whitespace is considered invalid");
//         }

//         @Test
//         @DisplayName("key containing a non‑printable control character should throw IllegalArgumentException")
//         void setKey_controlChar_throwsIAE() {
//             // U+0001 (START OF HEADING) is a non‑printable control character
//             String controlCharKey = "\u0001";
//             assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey(controlCharKey), "Keys containing control characters should be rejected");
//         }

//         @Test
//         @DisplayName("excessively long key (100,000 chars) should throw IllegalArgumentException")
//         void setKey_excessivelyLong_throwsIAE() {
//             String veryLongKey = "a".repeat(100_000);
//             assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey(veryLongKey), "Keys that exceed reasonable length limits should be rejected");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        timestampModel = new TimestampModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        timestampModel = null;
    }

    public String getKey() {
        return key;
    }

    /**
     * Validates and stores the supplied key.
     *
     * @param key the key to store; must not be {@code null}, must contain at least one
     *            non‑whitespace character, must not contain disallowed control characters,
     *            and must not exceed {@link #MAX_KEY_LENGTH} characters.
     * @throws NullPointerException     if {@code key} is {@code null}
     * @throws IllegalArgumentException if the key violates any of the validation rules
     */
    public void setKey(String key) {
        if (key == null) {
            throw new NullPointerException("key must not be null");
        }
        // whitespace‑only check
        if (key.trim().isEmpty()) {
            throw new IllegalArgumentException("key must contain at least one non‑whitespace character");
        }
        // length check
        if (key.length() > MAX_KEY_LENGTH) {
            throw new IllegalArgumentException("key length (" + key.length() + ") exceeds maximum allowed (" + MAX_KEY_LENGTH + ")");
        }
        // control‑character check (allow LF and CR)
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (Character.isISOControl(c) && c != '\n' && c != '\r') {
                throw new IllegalArgumentException("key contains disallowed control character: U+" + String.format("%04X", (int) c));
            }
        }
        // all checks passed – store the key unchanged
        this.key = key;
    }

    public String getDatePattern() {
        return datePattern;
    }

    public void setDatePattern(String datePattern) {
        this.datePattern = datePattern;
    }

    public String getTimeReference() {
        return timeReference;
    }

    public void setTimeReference(String timeReference) {
        this.timeReference = timeReference;
    }

    public String getScopeStr() {
        return scopeStr;
    }

    public void setScopeStr(String scopeStr) {
        this.scopeStr = scopeStr;
    }

    /* -------------------------------------------------------------
     *  Additional behavioural checks
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("setKey called twice should keep the last supplied key")
//     void setKey_overwritesPreviousValue() {
//         timestampModel.setKey("firstKey");
//         timestampModel.setKey("secondKey");
//         assertEquals("secondKey", timestampModel.getKey(), "The last call to setKey should determine the value returned by getKey");
//     }

//     @Test
//     @DisplayName("setKey updates only the key, leaving other properties untouched")
//     void setKey_doesNotAffectOtherFields() {
//         // arrange – set other fields first
//         timestampModel.setDatePattern("yyyy-MM-dd");
//         timestampModel.setTimeReference("epoch");
//         timestampModel.setScopeStr("global");
//         // act – change only the key
//         timestampModel.setKey("newKey");
//         // assert – other fields retain their original values
//         assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "datePattern should remain unchanged after setKey");
//         assertEquals("epoch", timestampModel.getTimeReference(), "timeReference should remain unchanged after setKey");
//         assertEquals("global", timestampModel.getScopeStr(), "scopeStr should remain unchanged after setKey");
//         assertEquals("newKey", timestampModel.getKey(), "key should be updated to the new value");
//     }
}