package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Unit tests for {@link StringCollectionUtil}.
 */
public class StringCollectionUtilTest {

    // -------------------------------------------------------------------------
    // Public method signatures extracted from StringCollectionUtil
    // -------------------------------------------------------------------------
    // public static void retainMatching(Collection<String> values, String... patterns)
    // public static void retainMatching(Collection<String> values, Collection<String> patterns)
    // public static void removeMatching(Collection<String> values, String... patterns)
    // public static void removeMatching(Collection<String> values, Collection<String> patterns)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testRetainMatchingVarargsBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        StringCollectionUtil.retainMatching(values, "a.*"); // matches strings starting with 'a'
        // Expected to keep "apple" and "apricot"
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void testRetainMatchingCollectionBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three", "four"));
        Collection<String> patterns = Arrays.asList("t.o", "f.*"); // matches "two" and "four"
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("two", "four"));
    }

    @Test
    public void testRemoveMatchingVarargsBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "caterpillar", "cow"));
        StringCollectionUtil.removeMatching(values, "cat.*"); // removes "cat" and "caterpillar"
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("dog", "cow"));
    }

    @Test
    public void testRemoveMatchingCollectionBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        Collection<String> patterns = Arrays.asList(".*a", "beta"); // matches "alpha", "gamma", "beta"
        StringCollectionUtil.removeMatching(values, patterns);
        assertEquals(1, values.size());
        assertThat(values, contains("delta"));
    }

    // -------------------------------------------------------------------------
    // Edge case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testRetainMatchingEmptyVarargsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y", "z"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy); // no patterns supplied
        assertEquals(original, copy); // collection should be unchanged
    }

    @Test
    public void testRetainMatchingEmptyCollectionDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> emptyPatterns = new ArrayList<>();
        StringCollectionUtil.retainMatching(original, emptyPatterns);
        assertEquals(2, original.size());
        assertThat(original, containsInAnyOrder("a", "b"));
    }

    @Test
    public void testRemoveMatchingEmptyVarargsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("p", "q"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy); // no patterns supplied
        assertEquals(original, copy);
    }

    @Test
    public void testRemoveMatchingEmptyCollectionDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("m", "n"));
        Collection<String> emptyPatterns = new ArrayList<>();
        StringCollectionUtil.removeMatching(original, emptyPatterns);
        assertEquals(2, original.size());
        assertThat(original, containsInAnyOrder("m", "n"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testRetainMatchingInvalidPatternThrowsException() {
        List<String> values = new ArrayList<>(Arrays.asList("foo"));
        // "[" is an invalid regex
        StringCollectionUtil.retainMatching(values, "[");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testRemoveMatchingInvalidPatternThrowsException() {
        List<String> values = new ArrayList<>(Arrays.asList("bar"));
        Collection<String> badPattern = Arrays.asList("(*");
        StringCollectionUtil.removeMatching(values, badPattern);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingNullValuesThrowsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingNullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test
    public void testRetainMatchingDuplicateMatchesDoNotCauseDuplicates() {
        List<String> values = new ArrayList<>(Arrays.asList("test1", "test2"));
        // Both patterns match the same values
        StringCollectionUtil.retainMatching(values, "test.*", ".*1");
        // Still only original matching values should remain, no duplication
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("test1", "test2"));
    }

    @Test
    public void testRemoveMatchingDuplicateMatchesDoNotCauseErrors() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
        // Both patterns match "alpha"
        StringCollectionUtil.removeMatching(values, "a.*", ".*a");
        // "alpha" should be removed once, leaving only "beta"
        assertEquals(1, values.size());
        assertThat(values, contains("beta"));
    }

    @Test
    public void testRetainMatchingPatternMatchesWholeStringOnly() {
        List<String> values = new ArrayList<>(Arrays.asList("abc", "abcd", "zabc"));
        // Pattern without anchors, but matcher.matches() requires full match
        StringCollectionUtil.retainMatching(values, "abc");
        // Only "abc" matches fully
        assertEquals(1, values.size());
        assertThat(values, contains("abc"));
    }

    @Test
    public void testRemoveMatchingPatternMatchesWholeStringOnly() {
        List<String> values = new ArrayList<>(Arrays.asList("123", "0123", "1234"));
        StringCollectionUtil.removeMatching(values, "123");
        // Only "123" should be removed; others stay
        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("0123", "1234"));
    }
}
