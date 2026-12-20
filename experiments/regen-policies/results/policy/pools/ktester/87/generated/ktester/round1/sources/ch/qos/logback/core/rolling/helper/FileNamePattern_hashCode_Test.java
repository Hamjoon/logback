package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_hashCode_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test – the real implementation is cheap
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not require explicit cleanup
        context = null;
    }

    /**
     * Supplies the test data for {@link #hashCodeHandlesNullAndEmptyPatterns}.
     *
     * @return a stream of arguments: description, pattern to set, expected hash code.
     */
    private static Stream<Arguments> nullOrEmptyPatternProvider() {
        return Stream.of(Arguments.of("null pattern", null, 31), Arguments.of("empty string pattern", "", 31));
    }

    @Test
    void hashCodeIsConsistentAcrossInvocations() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        int first = fnp.hashCode();
        int second = fnp.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void equalPatternsYieldEqualHashCodes() {
        FileNamePattern fnp1 = new FileNamePattern("same-pattern", context);
        FileNamePattern fnp2 = new FileNamePattern("same-pattern", context);
        assertEquals(fnp1.hashCode(), fnp2.hashCode(), "Two instances with the same pattern should have identical hash codes");
    }

    @Test
    void differentPatternsYieldDifferentHashCodes() {
        FileNamePattern fnp1 = new FileNamePattern("pattern-one", context);
        FileNamePattern fnp2 = new FileNamePattern("pattern-two", context);
        // While hash collisions are theoretically possible, they are extremely unlikely for short strings.
        assertNotEquals(fnp1.hashCode(), fnp2.hashCode(), "Two instances with different patterns should have different hash codes");
    }

    @Test
    void hashCodeConsidersPatternOnly() {
        // Create two objects with the same pattern but different internal state (different converters)
        // The constructor always parses the pattern, so the internal state will differ only because of the pattern.
        FileNamePattern fnp1 = new FileNamePattern("%i.log", context);
        FileNamePattern fnp2 = new FileNamePattern("%i.log", context);
        assertEquals(fnp1.hashCode(), fnp2.hashCode(), "hashCode should be based solely on the pattern string");
    }

    /**
     * Parameterized test covering the edge‑cases where the internal {@code pattern}
     * field is {@code null} or an empty string.
     *
     * <p>According to the implementation, the resulting hash code must be:
     * <pre>
     *   prime * 1 + (pattern == null ? 0 : pattern.hashCode())
     * </pre>
     * With {@code prime = 31} and {@code result = 1} this evaluates to {@code 31}
     * for both {@code null} and {@code ""} (empty string) because {@code "".hashCode()} is {@code 0}.
     */
    @ParameterizedTest(name = "[{index}] pattern={0} → expectedHash={1}")
    @MethodSource("nullOrEmptyPatternProvider")
    void hashCodeHandlesNullAndEmptyPatterns(String description, String patternToSet, int expectedHash) throws Exception {
        // Initialise with a non‑null pattern to guarantee the object is constructed successfully.
        FileNamePattern fnp = new FileNamePattern("placeholder", context);
        // Directly manipulate the package‑private field `pattern`. This is safe because the test class
        // resides in the same package as the class under test.
        // If the field were private we would fall back to reflection.
        if (patternToSet == null) {
            // Use reflection to set a null value (direct assignment would not compile for null literal)
            Field patternField = FileNamePattern.class.getDeclaredField("pattern");
            patternField.setAccessible(true);
            patternField.set(fnp, null);
        } else {
            fnp.pattern = patternToSet;
        }
        int actualHash = fnp.hashCode();
        assertEquals(expectedHash, actualHash, String.format("hashCode for %s should be %d", description, expectedHash));
    }
}