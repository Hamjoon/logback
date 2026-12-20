package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setKey_Test {

    private TimestampModel timestampModel;

    @Nested
    @DisplayName("Valid key scenarios")
    class ValidKeyTests {

        /**
         * Provides a stream of valid key/value pairs together with a short
         * description for each case. The expected key is the same as the
         * input (no transformation is performed by {@code setKey}).
         */
        static Stream<Arguments> validKeyProvider() {
            return Stream.of(// normal non‑empty string
            Arguments.of("applicationStart", "Normal non‑empty key"), // empty string
            Arguments.of("", "Empty string key"), // constant defined in the class
            Arguments.of(TimestampModel.CONTEXT_BIRTH, "Class constant key"), // leading and trailing spaces must be preserved
            Arguments.of("   leadingAndTrailingSpaces   ", "Key with surrounding spaces"), // very long key (5,000 characters)
            Arguments.of("a".repeat(5000), "Very long key (5,000 chars)"), // special characters
            Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "Key with many special characters"), // Unicode characters including emoji
            Arguments.of("ключ🚀", "Unicode key with Cyrillic and emoji"), // newline character inside the key
            Arguments.of("line1\nline2", "Key containing a newline"));
        }

        @ParameterizedTest(name = "[{index}] {1}")
        @MethodSource("validKeyProvider")
        @DisplayName("setKey stores and retrieves the supplied valid key")
        void setKey_storesValidKey(String key, String description) {
            // when
            timestampModel.setKey(key);
            // then
            assertEquals(key, timestampModel.getKey(), () -> "Expected getKey() to return the exact key that was set: " + description);
        }
    }

    @Nested
    @DisplayName("Invalid key scenarios – expected exceptions")
    class InvalidKeyTests {

        @Test
        @DisplayName("null key should propagate NullPointerException")
        void setKey_null_throwsNPE() {
            // The contract of NamedModel#setName is assumed to reject null.
            assertThrows(NullPointerException.class, () -> timestampModel.setKey(null), "Passing null to setKey should result in NullPointerException");
        }

        @Test
        @DisplayName("key consisting only of whitespace should throw IllegalArgumentException")
        void setKey_whitespaceOnly_throwsIAE() {
            assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey("   "), "A key that is only whitespace is considered invalid");
        }

        @Test
        @DisplayName("key containing a non‑printable control character should throw IllegalArgumentException")
        void setKey_controlChar_throwsIAE() {
            // U+0001 (START OF HEADING) is a non‑printable control character
            String controlCharKey = "\u0001";
            assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey(controlCharKey), "Keys containing control characters should be rejected");
        }

        @Test
        @DisplayName("excessively long key (100,000 chars) should throw IllegalArgumentException")
        void setKey_excessivelyLong_throwsIAE() {
            String veryLongKey = "a".repeat(100_000);
            assertThrows(IllegalArgumentException.class, () -> timestampModel.setKey(veryLongKey), "Keys that exceed reasonable length limits should be rejected");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        timestampModel = null;
    }

    @Test
    @DisplayName("setKey should store the provided key and make it retrievable via getKey")
    void setKey_storesKey() {
        // given
        String expectedKey = "myTimestampKey";
        // when
        timestampModel.setKey(expectedKey);
        // then
        assertEquals(expectedKey, timestampModel.getKey(), "The key set via setKey should be returned by getKey");
    }

    @Test
    @DisplayName("setKey should accept null and reflect it in getKey")
    void setKey_acceptsNull() {
        // given
        String expectedKey = null;
        // when
        timestampModel.setKey(expectedKey);
        // then
        assertNull(timestampModel.getKey(), "When null is passed to setKey, getKey should return null");
    }

    @Test
    @DisplayName("setKey called twice should keep the last supplied key")
    void setKey_overwritesPreviousValue() {
        // first key
        timestampModel.setKey("firstKey");
        // second key – should overwrite the first
        timestampModel.setKey("secondKey");
        assertEquals("secondKey", timestampModel.getKey(), "The last call to setKey should determine the value returned by getKey");
    }

    @Test
    @DisplayName("setKey updates only the key, leaving other properties untouched")
    void setKey_doesNotAffectOtherFields() {
        // arrange – set other fields first
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setTimeReference("epoch");
        timestampModel.setScopeStr("global");
        // act – change only the key
        timestampModel.setKey("newKey");
        // assert – other fields retain their original values
        assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "datePattern should remain unchanged after setKey");
        assertEquals("epoch", timestampModel.getTimeReference(), "timeReference should remain unchanged after setKey");
        assertEquals("global", timestampModel.getScopeStr(), "scopeStr should remain unchanged after setKey");
        assertEquals("newKey", timestampModel.getKey(), "key should be updated to the new value");
    }
}
