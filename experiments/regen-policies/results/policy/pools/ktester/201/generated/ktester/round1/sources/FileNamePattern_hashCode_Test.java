package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_hashCode_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test prevents cross‑test contamination
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for tools that track
        // object lifecycle during test execution
        context = null;
    }

    /* Helper to manipulate the package‑private `pattern` field via reflection */
    private void setPattern(FileNamePattern fnp, String newPattern) {
        try {
            Field f = FileNamePattern.class.getDeclaredField("pattern");
            f.setAccessible(true);
            f.set(fnp, newPattern);
        } catch (Exception e) {
            fail("Reflection failed while setting pattern field", e);
        }
    }

    private static Stream<Arguments> patternHashProvider() {
        return Stream.of(// Empty string
        Arguments.of("", 31 + "".hashCode()), // Single‑character pattern
        Arguments.of("a", 31 + "a".hashCode()), // Typical multi‑character pattern
        Arguments.of("test", 31 + "test".hashCode()), // Unicode characters
        Arguments.of("çø∂", 31 + "çø∂".hashCode()), // Whitespace‑only pattern – treated as null internally → base prime only
        Arguments.of("   ", 31), // Colliding strings "FB" and "Ea"
        Arguments.of("FB", 31 + "FB".hashCode()), Arguments.of("Ea", 31 + "Ea".hashCode()), // Case‑sensitivity
        Arguments.of("Test", 31 + "Test".hashCode()), Arguments.of("test", 31 + "test".hashCode()), // Identical content with distinct String objects
        Arguments.of(new String("same"), 31 + new String("same").hashCode()));
    }

    @Test
    void hashCode_isConsistentAcrossCalls() {
        FileNamePattern fnp = new FileNamePattern("myPattern-%i.log", context);
        int first = fnp.hashCode();
        int second = fnp.hashCode();
        assertEquals(first, second, "hashCode should be deterministic");
    }

    @Test
    void hashCode_isEqualForSamePattern() {
        FileNamePattern f1 = new FileNamePattern("samePattern-%i.txt", context);
        FileNamePattern f2 = new FileNamePattern("samePattern-%i.txt", context);
        assertEquals(f1.getPattern(), f2.getPattern(), "Patterns should be identical for the two instances");
        assertEquals(f1.hashCode(), f2.hashCode(), "Instances with identical patterns must have identical hashCodes");
    }

    @Test
    void hashCode_differsForDifferentPatterns() {
        FileNamePattern f1 = new FileNamePattern("patternOne-%i.log", context);
        FileNamePattern f2 = new FileNamePattern("patternTwo-%i.log", context);
        // Guard against accidental hash collision (extremely unlikely for these strings)
        assertNotEquals(f1.getPattern(), f2.getPattern(), "Patterns are intentionally different");
        assertNotEquals(f1.hashCode(), f2.hashCode(), "Different patterns should produce different hashCodes");
    }

    @Test
    void hashCode_considersNullPatternCorrectly() {
        // Create an instance with a non‑null dummy pattern, then set the internal
        // field to null via reflection.
        FileNamePattern fnp = new FileNamePattern("dummy", context);
        setPattern(fnp, null);
        // According to the implementation, a null pattern contributes 0 to the hash.
        assertEquals(31, fnp.hashCode(), "hashCode should treat a null pattern as 0 (base prime only)");
    }

    /* Parameterized tests for a variety of pattern strings */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expectedHash={1}")
    @MethodSource("patternHashProvider")
    void hashCode_computesCorrectValue(String pattern, int expectedHash) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertEquals(expectedHash, fnp.hashCode(), () -> "Unexpected hash for pattern: '" + pattern + "'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCode_consistencyMultipleInvocations() {
        FileNamePattern fnp = new FileNamePattern("consistent", context);
        int first = fnp.hashCode();
        int second = fnp.hashCode();
        int third = fnp.hashCode();
        assertEquals(first, second, "hashCode must be stable across calls");
        assertEquals(second, third, "hashCode must be stable across calls");
    }

    @Test
    void hashCode_equalityForEqualObjects() {
        FileNamePattern f1 = new FileNamePattern("duplicate", context);
        FileNamePattern f2 = new FileNamePattern("duplicate", context);
        assertEquals(f1.hashCode(), f2.hashCode(), "Equal objects must have equal hash codes");
    }

    @Test
    void hashCode_differentPatternsYieldDifferentValues() {
        FileNamePattern f1 = new FileNamePattern("alpha", context);
        FileNamePattern f2 = new FileNamePattern("beta", context);
        assertNotEquals(f1.hashCode(), f2.hashCode(), "Different patterns should lead to different hash codes");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCode_reflectsPatternChangeAfterInitialHash() {
        FileNamePattern fnp = new FileNamePattern("first", context);
        int firstHash = fnp.hashCode();
        // Change internal pattern to a new value
        setPattern(fnp, "second");
        int secondHash = fnp.hashCode();
        // Expected values computed with the formula 31 + pattern.hashCode()
        int expectedFirst = 31 + "first".hashCode();
        int expectedSecond = 31 + "second".hashCode();
        assertEquals(expectedFirst, firstHash, "Initial hash should match the first pattern");
        assertEquals(expectedSecond, secondHash, "Hash after pattern change should reflect the new pattern");
    }

    @Test
    void hashCode_resetsToNullAfterBeingNonNull() {
        FileNamePattern fnp = new FileNamePattern("nonNull", context);
        // Verify initial non‑null hash
        int nonNullHash = fnp.hashCode();
        assertEquals(31 + "nonNull".hashCode(), nonNullHash, "Initial hash with non‑null pattern is incorrect");
        // Reset to null via reflection
        setPattern(fnp, null);
        int afterResetHash = fnp.hashCode();
        assertEquals(31, afterResetHash, "After resetting pattern to null, hashCode should be 31");
    }

    // Additional explicit test for the null‑pattern case (group “Null pattern handling”)
    @Test
    void hashCode_nullPatternReturnsBasePrime() {
        // Build an instance with a harmless dummy pattern and then null‑ify it.
        FileNamePattern fnp = new FileNamePattern("dummy", context);
        setPattern(fnp, null);
        assertEquals(31, fnp.hashCode(), "When pattern is null, hashCode should return the base prime (31)");
    }
}
