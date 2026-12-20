import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_equals_Test {

    /**
     * shared context for all tests
     */
    private static Context context;

    /**
     * Simple concrete {@link Context} implementation used by {@link FileNamePattern}
     */
    static class MyFileNamePattern extends FileNamePattern {

        MyFileNamePattern(String pattern, Context ctx) {
            super(pattern, ctx);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple concrete Context implementation used by FileNamePattern
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing specific to clean up for this test suite
        context = null;
    }

    /**
     * Provides a stream of arguments for the parameterised tests that cover
     * the remaining edge‑cases described in the JSON test specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the left‑hand side {@link FileNamePattern} instance (the caller)</li>
     *   <li>the right‑hand side object to compare with</li>
     *   <li>the expected boolean result</li>
     *   <li>a short description used as the test display name</li>
     * </ul>
     */
    static Stream<Arguments> equalsAdditionalScenarios() {
        // shared pattern string reference for the “same String instance” case
        String sharedPattern = new String("log-%d{yyyy-MM-dd}.txt");
        // normal FileNamePattern instances
        FileNamePattern nullPatternCaller = new FileNamePattern("placeholder", context);
        setPattern(nullPatternCaller, null);
        FileNamePattern nonNullPatternCallee = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // empty‑string instances
        FileNamePattern empty1 = new FileNamePattern("", context);
        FileNamePattern empty2 = new FileNamePattern("", context);
        // subclass instance
        FileNamePattern subclassInstance = new MyFileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // trailing‑space pattern
        FileNamePattern trailingSpace = new FileNamePattern("log-%d{yyyy-MM-dd}.txt ", context);
        // same‑reference pattern objects
        FileNamePattern sameRef1 = new FileNamePattern(sharedPattern, context);
        FileNamePattern sameRef2 = new FileNamePattern(sharedPattern, context);
        return Stream.of(Arguments.of(nonNullPatternCallee, nullPatternCaller, false, "Caller non‑null pattern, argument null pattern -> false"), Arguments.of(empty1, empty2, true, "Both instances have empty string pattern -> true"), Arguments.of(empty1, nullPatternCaller, false, "Empty pattern vs null pattern -> false"), Arguments.of(subclassInstance, nonNullPatternCallee, false, "Subclass instance compared to base class instance -> false"), Arguments.of(nonNullPatternCallee, trailingSpace, false, "Patterns differ by trailing space -> false"), Arguments.of(sameRef1, sameRef2, true, "Both instances reference the same String object for pattern -> true"));
    }

    /**
     * Helper that uses reflection to set the package‑private {@code pattern} field
     * of {@link FileNamePattern}. This is required because the field is not
     * accessible from the test package.
     */
    private static void setPattern(FileNamePattern fnp, String value) {
        try {
            Field f = FileNamePattern.class.getDeclaredField("pattern");
            f.setAccessible(true);
            f.set(fnp, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void equalsShouldReturnTrueWhenComparingWithItself() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        assertTrue(fnp.equals(fnp), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        assertFalse(fnp.equals(null), "Equality with null must return false");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        Object other = new Object();
        assertFalse(fnp.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenPatternsDiffer() {
        FileNamePattern fnp1 = new FileNamePattern("foo-%i.log", context);
        FileNamePattern fnp2 = new FileNamePattern("bar-%i.log", context);
        assertFalse(fnp1.equals(fnp2), "Patterns with different pattern strings must not be equal");
    }

    @Test
    void equalsShouldReturnTrueWhenPatternsAreIdentical() {
        FileNamePattern fnp1 = new FileNamePattern("foo-%i.log", context);
        FileNamePattern fnp2 = new FileNamePattern("foo-%i.log", context);
        assertTrue(fnp1.equals(fnp2), "Patterns with identical pattern strings must be equal");
    }

    @Test
    void equalsHandlesNullPatternOnBothSides() {
        // create two instances with a valid pattern first
        FileNamePattern fnp1 = new FileNamePattern("placeholder", context);
        FileNamePattern fnp2 = new FileNamePattern("placeholder", context);
        // force the internal pattern field to null (package‑private visibility)
        setPattern(fnp1, null);
        setPattern(fnp2, null);
        assertTrue(fnp1.equals(fnp2), "Both patterns null -> objects should be equal");
    }

    @Test
    void equalsHandlesOneNullPatternAndOneNonNullPattern() {
        FileNamePattern fnp1 = new FileNamePattern("placeholder", context);
        FileNamePattern fnp2 = new FileNamePattern("placeholder", context);
        // make left side null
        setPattern(fnp1, null);
        // right side keeps its original non‑null pattern
        assertFalse(fnp1.equals(fnp2), "One null pattern vs non‑null pattern -> not equal");
        // reverse the situation
        setPattern(fnp1, "something");
        setPattern(fnp2, null);
        assertFalse(fnp1.equals(fnp2), "Non‑null pattern vs null pattern -> not equal");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("equalsAdditionalScenarios")
    void equalsAdditionalTests(FileNamePattern caller, Object other, boolean expected, String _description) {
        assertEquals(expected, caller.equals(other), () -> "equals() returned unexpected result for case: " + _description);
    }
}
