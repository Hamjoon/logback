package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
// <-- added import
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setKey_Test {

    private TimestampModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        model = null;
    }

    /**
     * Supplies all single‑key test data except the {@code null} case.
     */
    private static Stream<Arguments> singleKeyProvider() {
        return Stream.of(// standard non‑empty key
        Arguments.of("timestamp-001", "timestamp-001"), // empty string
        Arguments.of("", ""), // leading/trailing spaces preserved
        Arguments.of("   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "), // very long key (10 000 'a')
        Arguments.of("a".repeat(10_000), "a".repeat(10_000)), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?"), // Unicode characters
        Arguments.of("时间戳-测试", "时间戳-测试"), // newline characters inside the key
        Arguments.of("\nnew\nline", "\nnew\nline"), // leading tab character
        Arguments.of("\tTabbedKey", "\tTabbedKey"), // constant collision (same value as CONTEXT_BIRTH)
        Arguments.of(TimestampModel.CONTEXT_BIRTH, TimestampModel.CONTEXT_BIRTH), // mixed whitespace
        Arguments.of("  a b c  ", "  a b c  "));
    }

    @Test
    void shouldSetKeyToProvidedValue() {
        // given
        String expectedKey = "myTimestampKey";
        // when
        model.setKey(expectedKey);
        // then
        assertEquals(expectedKey, model.getKey(), "setKey should store the provided key and make it retrievable via getKey");
    }

    @Test
    void shouldAllowNullKey() {
        // given
        String expectedKey = null;
        // when
        model.setKey(expectedKey);
        // then
        assertNull(model.getKey(), "setKey should allow null values and getKey should return null");
    }

    /**
     * Parameterized test that verifies {@code setKey} stores the supplied value
     * unchanged and that {@code getKey} returns exactly the same string.
     */
    @ParameterizedTest(name = "[{index}] setKey(''{0}'') → getKey() = ''{1}''")
    @MethodSource("singleKeyProvider")
    void shouldStoreProvidedKeyUnmodified(String key, String expected) {
        // when
        model.setKey(key);
        // then
        assertEquals(expected, model.getKey(), "setKey should store the provided key without modification");
    }

    /**
     * Verifies that passing {@code null} to {@code setKey} results in an exception.
     *
     * <p>
     * The exact exception type depends on the implementation of {@code setName}
     * in the superclass. Both {@link NullPointerException} and
     * {@link IllegalArgumentException} are accepted.
     * </p>
     */
    @Test
    void shouldThrowWhenKeyIsNull() {
        // given
        String nullKey = null;
        // when / then
        assertThrowsAnyOf(NullPointerException.class, IllegalArgumentException.class, () -> model.setKey(nullKey));
    }

    /**
     * Helper that asserts the supplied executable throws any of the given exception types.
     */
//     @SafeVarargs
//     private static void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Executable executable) {
//         try {
//             executable.execute();
//             fail("Expected exception of type " + first.getName() + " or " + second.getName() + " but none was thrown.");
//         } catch (Throwable actual) {
//             if (!first.isInstance(actual) && !second.isInstance(actual)) {
//                 fail("Unexpected exception type thrown: " + actual.getClass().getName(), actual);
//             }
//             // expected exception – test passes
//         }
//     }

    /**
     * Overwrite behavior: the second call to {@code setKey} should replace the first value.
     */
    @Test
    void shouldOverwritePreviousKey() {
        // given
        String firstKey = "firstKey";
        String secondKey = "secondKey";
        // when
        model.setKey(firstKey);
        model.setKey(secondKey);
        // then
        assertEquals(secondKey, model.getKey(), "The second setKey call should overwrite the previously stored key");
    }

    /**
     * Idempotent set: setting the same key value repeatedly should leave the stored key unchanged.
     */
    @Test
    void shouldRemainUnchangedWhenSettingSameKeyAgain() {
        // given
        String unchangedKey = "unchangedKey";
        // when
        model.setKey(unchangedKey);
        // second call with the same value
        model.setKey(unchangedKey);
        // then
        assertEquals(unchangedKey, model.getKey(), "Repeatedly setting the same key should not alter the stored value");
    }
}