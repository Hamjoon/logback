package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;

public class StringCollectionUtilTest {

    /* --------------------------------------------------------------------- */
    /*  1. retainMatching(Collection<String>, String...) – basic functionality   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRetainMatchingVarargs_Basic() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry"));
        // keep only entries that start with "a"
        StringCollectionUtil.retainMatching(values, "^a.*");
        assertEquals(2, values.size());
        assertTrue(values.contains("apple"));
        assertTrue(values.contains("apricot"));
        assertFalse(values.contains("banana"));
        assertFalse(values.contains("cherry"));
    }

    /* --------------------------------------------------------------------- */
    /*  2. retainMatching(Collection<String>, Collection<String>) – empty patterns */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRetainMatchingCollection_EmptyPatterns_NoChange() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x", "y", "z"));
        Collection<String> emptyPatterns = new ArrayList<>();
        StringCollectionUtil.retainMatching(values, emptyPatterns);
        // method returns early – collection must stay unchanged
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("x", "y", "z")));
    }

    /* --------------------------------------------------------------------- */
    /*  3. retainMatching(Collection<String>, Collection<String>) – no matches */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRetainMatchingCollection_NoMatches_EmptiesValues() {
        Collection<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "mouse"));
        Collection<String> patterns = Arrays.asList("^z.*"); // nothing matches
        StringCollectionUtil.retainMatching(values, patterns);
        assertTrue(values.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  4. retainMatching – invalid regex pattern */
    /* --------------------------------------------------------------------- */
    @Test(expected = PatternSyntaxException.class)
    public void testRetainMatchingVarargs_InvalidPattern_Throws() {
        Collection<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        // malformed regex
        StringCollectionUtil.retainMatching(values, "*invalid");
    }

    /* --------------------------------------------------------------------- */
    /*  5. retainMatching – null values collection */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRetainMatchingVarargs_NullValues_NPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    /* --------------------------------------------------------------------- */
    /*  6. retainMatching – null patterns array (varargs) */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRetainMatchingVarargs_NullPatterns_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        // passing a null array (not an empty array) triggers NPE inside Arrays.asList
        StringCollectionUtil.retainMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- */
    /*  7. retainMatching – patterns collection contains null */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRetainMatchingCollection_NullPatternElement_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        Collection<String> patterns = Arrays.asList((String) null);
        StringCollectionUtil.retainMatching(values, patterns);
    }

    /* --------------------------------------------------------------------- */
    /*  8. retainMatching – values collection contains null */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRetainMatchingCollection_NullValueElement_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList((String) null));
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.retainMatching(values, patterns);
    }

    /* --------------------------------------------------------------------- */
    /*  9. removeMatching(Collection<String>, String...) – basic functionality */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveMatchingVarargs_Basic() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "alpha", "beta", "gamma", "delta"));
        // remove entries that end with "a"
        StringCollectionUtil.removeMatching(values, ".*a$");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("beta", "delta")));
        assertFalse(values.contains("alpha"));
        assertFalse(values.contains("gamma"));
    }

    /* --------------------------------------------------------------------- */
    /* 10. removeMatching(Collection<String>, Collection<String>) – empty patterns */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveMatchingCollection_EmptyPatterns_NoChange() {
        Collection<String> values = new ArrayList<>(Arrays.asList("p", "q"));
        Collection<String> emptyPatterns = new ArrayList<>();
        StringCollectionUtil.removeMatching(values, emptyPatterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("p", "q")));
    }

    /* --------------------------------------------------------------------- */
    /* 11. removeMatching – patterns that match nothing */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveMatchingCollection_NoMatches_NoChange() {
        Collection<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> patterns = Arrays.asList("^z.*");
        StringCollectionUtil.removeMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two")));
    }

    /* --------------------------------------------------------------------- */
    /* 12. removeMatching – invalid regex pattern */
    /* --------------------------------------------------------------------- */
    @Test(expected = PatternSyntaxException.class)
    public void testRemoveMatchingVarargs_InvalidPattern_Throws() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, "[unclosed");
    }

    /* --------------------------------------------------------------------- */
    /* 13. removeMatching – null values collection */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingVarargs_NullValues_NPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    /* --------------------------------------------------------------------- */
    /* 14. removeMatching – null patterns array (varargs) */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingVarargs_NullPatterns_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.removeMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- */
    /* 15. removeMatching – patterns collection contains null */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingCollection_NullPatternElement_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x"));
        Collection<String> patterns = Arrays.asList((String) null);
        StringCollectionUtil.removeMatching(values, patterns);
    }

    /* --------------------------------------------------------------------- */
    /* 16. removeMatching – values collection contains null */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingCollection_NullValueElement_NPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList((String) null));
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.removeMatching(values, patterns);
    }

    /* --------------------------------------------------------------------- */
    /* 17. retainMatching – duplicate values and overlapping patterns */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRetainMatching_DuplicatesAndOverlappingPatterns() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "test1", "test2", "demo1", "demo2", "test1"));
        // two patterns: one matches "test.*", another matches ".*1"
        StringCollectionUtil.retainMatching(values, "test.*", ".*1");
        // Expected retained values: "test1", "test2", "test1" (duplicate kept),
        // plus "demo1" because it matches ".*1"
        assertEquals(4, values.size());
        assertTrue(values.containsAll(Arrays.asList("test1", "test2", "demo1")));
        // "test1" appears twice
        int countTest1 = 0;
        for (String s : values) {
            if ("test1".equals(s)) countTest1++;
        }
        assertEquals(2, countTest1);
    }

    /* --------------------------------------------------------------------- */
    /* 18. removeMatching – duplicate values and overlapping patterns */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveMatching_DuplicatesAndOverlappingPatterns() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "alpha", "beta", "alpha", "gamma"));
        // patterns that match "alpha" and any string ending with "a"
        StringCollectionUtil.removeMatching(values, "alpha", ".*a");
        // All entries match either pattern, so collection should be empty
        assertTrue(values.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 19. retainMatching – values collection empty */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRetainMatching_EmptyValues_NoException() {
        Collection<String> values = new ArrayList<>();
        StringCollectionUtil.retainMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 20. removeMatching – values collection empty */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveMatching_EmptyValues_NoException() {
        Collection<String> values = new ArrayList<>();
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }
}
