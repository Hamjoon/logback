package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Collections;
import java.util.regex.PatternSyntaxException;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_removeMatching_2_Test {

    private List<String> toList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    private Collection<String> toCollection(String... values) {
        // Using the same implementation as toList – the method under test only
        // cares about the Collection interface.
        return toList(values);
    }

    @Test
    void removeMatching_WithEmptyPatternCollection_DoesNotAlterValues() {
        // given
        Collection<String> values = toList("alpha", "beta", "gamma");
        // empty
        Collection<String> emptyPatterns = toCollection();
        // when
        StringCollectionUtil.removeMatching(values, emptyPatterns);
        // then
        assertEquals(3, values.size(), "Values collection size should remain unchanged");
        assertTrue(values.containsAll(Arrays.asList("alpha", "beta", "gamma")), "All original elements must still be present");
    }

    @Test
    void removeMatching_WithExactMatch_RemovesMatchingElements() {
        // given
        Collection<String> values = toList("A", "B", "C");
        Collection<String> patterns = toCollection("B");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "C")));
        assertFalse(values.contains("B"));
    }

    @Test
    void removeMatching_WithRegexPattern_RemovesAllMatchingElements() {
        // given
        Collection<String> values = toList("apple", "apricot", "banana", "application");
        // regex: starts with "ap"
        Collection<String> patterns = toCollection("ap.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("banana"));
        assertFalse(values.contains("apple"));
        assertFalse(values.contains("apricot"));
        assertFalse(values.contains("application"));
    }

    @Test
    void removeMatching_WithMultiplePatterns_RemovesUnionOfMatches() {
        // given
        Collection<String> values = toList("cat", "dog", "caterpillar", "dogma", "mouse");
        // two regexes
        Collection<String> patterns = toCollection("cat.*", "dog.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("mouse"));
    }

    @Test
    void removeMatching_WithNoMatchingPattern_LeavesValuesIntact() {
        // given
        Collection<String> values = toList("one", "two", "three");
        Collection<String> patterns = toCollection("four", "five");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    @Test
    void removeMatching_DoesNotModifyPatternCollection() {
        // given
        Collection<String> values = toList("red", "green", "blue");
        List<String> patterns = new ArrayList<>(Arrays.asList("green"));
        // snapshot
        Collection<String> patternsCopy = new ArrayList<>(patterns);
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(patternsCopy, patterns, "The pattern collection must remain unchanged");
        assertEquals(2, values.size());
        assertFalse(values.contains("green"));
    }

    @Test
    void removeMatching_basicRemoval() {
        // given
        Collection<String> values = toList("apple", "banana", "cherry");
        // matches "apple"
        Collection<String> patterns = toCollection("a.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("banana", "cherry")));
        assertFalse(values.contains("apple"));
    }

    @Test
    void removeMatching_multipleExactPatterns() {
        // given
        Collection<String> values = toList("cat", "dog", "caterpillar", "catalog");
        // exact‑match regexes
        Collection<String> patterns = toCollection("cat", "dog");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("caterpillar", "catalog")));
        assertFalse(values.contains("cat"));
        assertFalse(values.contains("dog"));
    }

    @Test
    void removeMatching_overlappingPatterns() {
        // given
        Collection<String> values = toList("cat", "cater", "caterpillar", "dog");
        // overlapping regexes
        Collection<String> patterns = toCollection("c.*", "cater.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("dog"));
    }

    @Test
    void removeMatching_emptyValues() {
        // given
        // empty
        Collection<String> values = toList();
        Collection<String> patterns = toCollection(".*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertTrue(values.isEmpty(), "Empty values collection should remain empty");
    }

    @Test
    void removeMatching_emptyPatterns() {
        // given
        Collection<String> values = toList("a", "b");
        // empty
        Collection<String> patterns = toCollection();
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("a", "b")));
    }

    @Test
    void removeMatching_nullValues() {
        // given
        Collection<String> patterns = toCollection(".*");
        // then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(null, patterns), "Passing null as the values collection should throw NullPointerException");
    }

    @Test
    void removeMatching_nullPatterns() {
        // given
        Collection<String> values = toList("x");
        // then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, (Collection<String>) null), "Passing null as the patterns collection should throw NullPointerException");
    }

    @Test
    void removeMatching_invalidRegex() {
        // given
        Collection<String> values = toList("test");
        // malformed regex
        Collection<String> patterns = toCollection("*invalid");
        // when / then
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Invalid regex should cause PatternSyntaxException");
        // ensure the original collection is untouched
        assertEquals(1, values.size());
        assertTrue(values.contains("test"));
    }

    @Test
    void removeMatching_duplicateValues() {
        // given
        Collection<String> values = toList("dup", "dup", "unique");
        Collection<String> patterns = toCollection("dup");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("unique"));
        assertFalse(values.contains("dup"));
    }

    @Test
    void removeMatching_noMatch() {
        // given
        Collection<String> values = toList("x", "y");
        Collection<String> patterns = toCollection("z");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("x", "y")));
    }

    @Test
    void removeMatching_nullElementInValues() {
        // given
        List<String> mutable = new ArrayList<>(Arrays.asList(null, "valid"));
        Collection<String> values = mutable;
        Collection<String> patterns = toCollection(".*");
        // then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Null element inside values collection should cause NullPointerException");
    }

    @Test
    void removeMatching_nullElementInPatterns() {
        // given
        Collection<String> values = toList("test");
        List<String> patterns = new ArrayList<>(Arrays.asList(null, ".*"));
        // then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Null element inside patterns collection should cause NullPointerException");
    }

    @Test
    void removeMatching_unmodifiableValues() {
        // given
        Collection<String> modifiable = toList("keep", "remove");
        Collection<String> values = Collections.unmodifiableCollection(modifiable);
        Collection<String> patterns = toCollection("remove");
        // then
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Calling removeMatching on an unmodifiable collection should throw UnsupportedOperationException");
    }
}
