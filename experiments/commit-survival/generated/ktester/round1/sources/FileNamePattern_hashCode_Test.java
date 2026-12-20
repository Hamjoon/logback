package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_hashCode_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test – ContextBase is a concrete implementation
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not require explicit cleanup, but we null the reference
        context = null;
    }

    /**
     * Supplies test data for {@link #hashCode_computesCorrectly(String, int)}.
     *
     * The expected hash codes are derived from the implementation:
     * <pre>
     *   int result = 1;
     *   result = 31 * result + (pattern == null ? 0 : pattern.hashCode());
     * </pre>
     */
    private static Stream<Arguments> providePatternHashCodes() {
        return Stream.of(// pattern is null
        Arguments.of(null, 31), // empty string ("") → hashCode() = 0, result = 31 + 0 = 31
        Arguments.of("", 31), // single character "a" → 'a'.hashCode() = 97, result = 31 + 97 = 128
        Arguments.of("a", 128), // simple word "test"
        // "test".hashCode() = 3556498 (verified with JDK), result = 31 + 3556498 = 3556529
        Arguments.of("test", 3556529), // multiple characters "abc"
        // "abc".hashCode() = 96354, result = 31 + 96354 = 96385
        Arguments.of("abc", 96385), // special characters "!@#"
        // "!@#".hashCode() = 33732, result = 31 + 33732 = 33763
        Arguments.of("!@#", 33763));
    }

    @Test
    void hashCode_isConsistentAcrossInvocations() {
        FileNamePattern fnp = new FileNamePattern("sample-%i.log", context);
        int first = fnp.hashCode();
        int second = fnp.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void hashCode_isEqualForIdenticalPatterns() {
        FileNamePattern fnp1 = new FileNamePattern("foo-%d{yyyy}.log", context);
        FileNamePattern fnp2 = new FileNamePattern("foo-%d{yyyy}.log", context);
        assertEquals(fnp1.hashCode(), fnp2.hashCode(), "Two instances with the same pattern should have identical hashCodes");
    }

    @Test
    void hashCode_differsForDifferentPatterns() {
        FileNamePattern fnp1 = new FileNamePattern("foo-%i.log", context);
        FileNamePattern fnp2 = new FileNamePattern("bar-%i.log", context);
        assertNotEquals(fnp1.hashCode(), fnp2.hashCode(), "Instances with different patterns should produce different hashCodes");
    }

    @Test
    void hashCode_handlesNullPatternGracefully() throws Exception {
        // Create an instance normally and then force the internal pattern to null.
        // The field is package‑private, so we can access it directly from the same package.
        FileNamePattern fnp = new FileNamePattern("temp", context);
        // simulate a null pattern situation
        fnp.pattern = null;
        // According to the implementation, a null pattern contributes 0 to the hash.
        // prime * result + (pattern == null ? 0 : pattern.hashCode())
        int expected = 31 * 1 + 0;
        assertEquals(expected, fnp.hashCode(), "hashCode should correctly handle a null pattern field");
    }

    /**
     * Two distinct instances that hold the same pattern must produce identical hash codes.
     */
    @Test
    void hashCode_samePatternAcrossInstances() {
        FileNamePattern fnp1 = new FileNamePattern("test", context);
        FileNamePattern fnp2 = new FileNamePattern("test", context);
        assertEquals(fnp1.hashCode(), fnp2.hashCode(), "Two instances with the same pattern should have identical hashCodes");
    }

    /**
     * Parameterized test that validates the hashCode calculation for a variety of pattern values.
     *
     * The expected value is computed as {@code 31 + pattern.hashCode()} when the pattern is
     * non‑null, otherwise {@code 31} (because {@code null} contributes 0).
     */
    @ParameterizedTest(name = "{index} => pattern=''{0}'', expected={1}")
    @MethodSource("providePatternHashCodes")
    void hashCode_computesCorrectly(String pattern, int expected) throws Exception {
        // Construct with a dummy pattern; we will replace it with the value required for the test.
        FileNamePattern fnp = new FileNamePattern("dummy", context);
        if (pattern == null) {
            // Use reflection to set the package‑private field to null.
            Field field = FileNamePattern.class.getDeclaredField("pattern");
            field.setAccessible(true);
            field.set(fnp, null);
        } else {
            // Use the public setter to assign the desired pattern.
            fnp.setPattern(pattern);
        }
        assertEquals(expected, fnp.hashCode(), () -> "hashCode for pattern '" + pattern + "' should be " + expected);
    }
}
