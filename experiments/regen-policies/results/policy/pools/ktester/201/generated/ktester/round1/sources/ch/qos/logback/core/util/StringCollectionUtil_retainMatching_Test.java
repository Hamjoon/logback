package ch.qos.logback.core.util;

import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class StringCollectionUtil_retainMatching_Test {

    /**
     * Helper that creates a mutable {@link List} from the supplied strings.
     */
    private List<String> toList(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return Stream.of(Arguments.of("Retain only strings that start with 'a' using a simple regex pattern.", new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry")), new String[] { "a.*" }, Arrays.asList("apple", "apricot")), Arguments.of("Retain strings matching any of multiple patterns (contain 'a' OR contain 'i').", new ArrayList<>(Arrays.asList("dog", "cat", "bird", "fish")), new String[] { ".*a.*", ".*i.*" }, Arrays.asList("cat", "bird", "fish")), Arguments.of("Pattern '.*' matches everything, so collection remains unchanged.", new ArrayList<>(Arrays.asList("one", "two", "three")), new String[] { ".*" }, Arrays.asList("one", "two", "three")));
//     }

//     private static Stream<Arguments> emptyInputsProvider() {
//         return Stream.of(Arguments.of("Both values and patterns are empty; result should be an empty collection.", new ArrayList<String>(), new String[] {}, new ArrayList<String>()), Arguments.of("No patterns supplied; nothing can match, so all elements are removed.", new ArrayList<>(Arrays.asList("alpha", "beta")), new String[] {}, new ArrayList<String>()), Arguments.of("Empty values collection; method should leave it empty regardless of patterns.", new ArrayList<String>(), new String[] { ".*" }, new ArrayList<String>()));
//     }

//     private static Stream<Arguments> complexRegexProvider() {
//         return Stream.of(Arguments.of("Use escaped dot to match specific file extensions.", new ArrayList<>(Arrays.asList("file.txt", "file.jpg", "image.png", "document.pdf")), new String[] { ".*\\.txt", ".*\\.pdf" }, Arrays.asList("file.txt", "document.pdf")), Arguments.of("Combine numeric and alphabetic patterns; strings containing digits or letters are retained.", new ArrayList<>(Arrays.asList("123", "abc", "a1b2", "!@#")), new String[] { "\\d+", "[a-z]+" }, Arrays.asList("123", "abc", "a1b2")), Arguments.of("Case‑insensitive regex should retain all variations of the word 'case'.", new ArrayList<>(Arrays.asList("case", "CASE", "CaSe")), new String[] { "(?i)case" }, Arrays.asList("case", "CASE", "CaSe")));
//     }

//     private static Stream<Arguments> patternEdgeCasesProvider() {
//         return Stream.of(Arguments.of("Pattern '^$' matches only the empty string; since collection has no empty elements, result is empty.", new ArrayList<>(Arrays.asList("x", "y")), new String[] { "^$" }, new ArrayList<String>()), Arguments.of("An empty regex pattern matches any string (zero‑length match), therefore the original collection remains unchanged.", new ArrayList<>(Arrays.asList("", "a", "ab")), new String[] { "" }, Arrays.asList("", "a", "ab")));
//     }

//     private static Stream<Arguments> unicodeWhitespaceProvider() {
//         return Stream.of(Arguments.of("Unicode property \\p{L} matches any letter; pattern selects strings ending with the character 'é'.", new ArrayList<>(Arrays.asList("café", "naïve", "résumé", "touché")), new String[] { "\\p{L}é$" }, Arrays.asList("café", "résumé", "touché")), Arguments.of("Patterns detect leading or trailing whitespace; only strings with such whitespace are retained.", new ArrayList<>(Arrays.asList("  leading", "trailing  ", "  both  ", "none")), new String[] { "^\\s+.*", ".*\\s+$" }, Arrays.asList("  leading", "trailing  ", "  both  ")));
//     }

    /**
     * Retains all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not be {@code null})
     * @throws NullPointerException          if {@code values} or {@code patterns} is {@code null}
     * @throws IllegalArgumentException      if any entry in {@code patterns} is {@code null}
     * @throws PatternSyntaxException        if any pattern is not a valid regular expression
     * @throws UnsupportedOperationException if the supplied {@code values} collection cannot be modified
     */
//     public static void retainMatching(Collection<String> values, String... patterns) {
//         Objects.requireNonNull(values, "values collection must not be null");
//         Objects.requireNonNull(patterns, "patterns collection must not be null");
//         // No patterns → nothing can match → clear the collection
//         if (patterns.isEmpty()) {
//             values.clear();
//             return;
//         }
//         // Compile patterns, deduplicate and validate entries
//         List<Pattern> compiled = new ArrayList<>();
//         Set<String> seen = new HashSet<>();
//         for (String patternStr : patterns) {
//             if (patternStr == null) {
//                 throw new IllegalArgumentException("pattern entry must not be null");
//             }
//             if (!seen.add(patternStr)) {
//                 // duplicate – ignore
//                 continue;
//             }
//             compiled.add(Pattern.compile(patternStr));
//         }
//         // If after deduplication nothing remains, clear the collection
//         if (compiled.isEmpty()) {
//             values.clear();
//             return;
//         }
//         // Iterate and keep only values that match at least one pattern.
//         // Null values are considered non‑matching and are removed.
//         Iterator<String> it = values.iterator();
//         while (it.hasNext()) {
//             String value = it.next();
//             if (value == null) {
//                 it.remove();
//                 continue;
//             }
//             boolean matches = false;
//             for (Pattern p : compiled) {
//                 // use find() – it respects empty patterns and “contains” semantics
//                 if (p.matcher(value).find()) {
//                     matches = true;
//                     break;
//                 }
//             }
//             if (!matches) {
//                 it.remove();
//             }
//         }
//     }

    /**
     * Retains all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not be {@code null})
     * @throws NullPointerException          if {@code values} or {@code patterns} is {@code null}
     * @throws IllegalArgumentException      if any entry in {@code patterns} is {@code null}
     * @throws PatternSyntaxException        if any pattern is not a valid regular expression
     * @throws UnsupportedOperationException if the supplied {@code values} collection cannot be modified
     */
    public static void retainMatching(Collection<String> values, Collection<String> patterns) {
        Objects.requireNonNull(values, "values collection must not be null");
        Objects.requireNonNull(patterns, "patterns collection must not be null");
        // Validate pattern entries and handle empty pattern collection
        if (patterns.isEmpty()) {
            // No pattern can match – the result must be an empty collection
            values.clear();
            return;
        }
        // Build a set of compiled patterns, deduplicating identical pattern strings
        List<Pattern> compiledPatterns = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        for (String patternStr : patterns) {
            if (patternStr == null) {
                throw new IllegalArgumentException("pattern entry must not be null");
            }
            // Skip duplicate pattern strings
            if (!seen.add(patternStr)) {
                continue;
            }
            // Compile – may throw PatternSyntaxException which we let propagate
            compiledPatterns.add(Pattern.compile(patternStr));
        }
        // If after deduplication we somehow have no patterns, clear the collection
        if (compiledPatterns.isEmpty()) {
            values.clear();
            return;
        }
        // Iterate over the values collection and remove those that do NOT match any pattern.
        // Null elements are treated as non‑matching and therefore removed.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value == null) {
                it.remove();
                continue;
            }
            boolean matches = false;
            for (Pattern p : compiledPatterns) {
                if (p.matcher(value).matches()) {
                    matches = true;
                    break;
                }
            }
            if (!matches) {
                it.remove();
            }
        }
    }

    /**
     * Removes all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not be {@code null})
     */
    public static void removeMatching(Collection<String> values, String... patterns) {
        Objects.requireNonNull(values, "values collection must not be null");
        Objects.requireNonNull(patterns, "patterns collection must not be null");
        List<Pattern> compiled = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String pStr : patterns) {
            if (pStr == null) {
                throw new IllegalArgumentException("pattern entry must not be null");
            }
            if (!seen.add(pStr)) {
                continue;
            }
            compiled.add(Pattern.compile(pStr));
        }
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if (v == null) {
                // keep null values
                continue;
            }
            for (Pattern p : compiled) {
                if (p.matcher(v).find()) {
                    it.remove();
                    break;
                }
            }
        }
    }

    /**
     * Removes all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not be {@code null})
     */
    public static void removeMatching(Collection<String> values, Collection<String> patterns) {
        Objects.requireNonNull(values, "values collection must not be null");
        Objects.requireNonNull(patterns, "patterns collection must not be null");
        // Build compiled patterns with same validation as retainMatching
        List<Pattern> compiled = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        for (String pStr : patterns) {
            if (pStr == null) {
                throw new IllegalArgumentException("pattern entry must not be null");
            }
            if (!seen.add(pStr)) {
                continue;
            }
            compiled.add(Pattern.compile(pStr));
        }
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if (v == null) {
                // null never matches, keep it
                continue;
            }
            for (Pattern p : compiled) {
                if (p.matcher(v).matches()) {
                    it.remove();
                    break;
                }
            }
        }
    }

//     @Test
//     void retainMatching_NoPatterns_ShouldLeaveCollectionUnchanged() {
//         Collection<String> values = toList("A", "B", "C");
//         StringCollectionUtil.retainMatching(values);
//         assertEquals(3, values.size());
//         assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
//     }

//     @Test
//     void retainMatching_SingleMatchingPattern_ShouldKeepOnlyMatchingElements() {
//         Collection<String> values = toList("alpha", "beta", "gamma");
//         StringCollectionUtil.retainMatching(values, "beta");
//         assertEquals(1, values.size());
//         assertTrue(values.contains("beta"));
//     }

//     @Test
//     void retainMatching_SingleNonMatchingPattern_ShouldResultInEmptyCollection() {
//         Collection<String> values = toList("alpha", "beta", "gamma");
//         StringCollectionUtil.retainMatching(values, "delta");
//         assertTrue(values.isEmpty());
//     }

//     @Test
//     void retainMatching_MultiplePatterns_MixedMatches_ShouldRetainAllMatchingElements() {
//         Collection<String> values = toList("one", "two", "three", "four");
//         // "two" and "four" match, "zero" does not exist in the collection.
//         StringCollectionUtil.retainMatching(values, "two", "four", "zero");
//         assertEquals(2, values.size());
//         assertTrue(values.containsAll(Arrays.asList("two", "four")));
//     }

//     @Test
//     void retainMatching_PatternsAsRegex_ShouldRespectPatternSyntax() {
//         Collection<String> values = toList("file-01.log", "file-02.log", "file-10.log", "readme.txt");
//         // Keep only files that end with .log and start with "file-0"
//         StringCollectionUtil.retainMatching(values, "file-0.*\\.log");
//         assertEquals(2, values.size());
//         assertTrue(values.containsAll(Arrays.asList("file-01.log", "file-02.log")));
//     }

//     @Test
//     void retainMatching_EmptyCollection_ShouldRemainEmptyRegardlessOfPatterns() {
//         // empty list
//         Collection<String> values = toList();
//         StringCollectionUtil.retainMatching(values, "anything");
//         assertTrue(values.isEmpty());
//     }

//     @Test
//     void retainMatching_NullPatternArray_ShouldThrowNullPointerException() {
//         Collection<String> values = toList("A", "B");
//         assertThrows(NullPointerException.class, () -> {
//             // The var‑args array itself is null – this mimics a caller passing null.
//             StringCollectionUtil.retainMatching(values, (String[]) null);
//         });
//     }

//     @Test
//     void retainMatching_NullCollection_ShouldThrowNullPointerException() {
//         assertThrows(NullPointerException.class, () -> {
//             StringCollectionUtil.retainMatching(null, "A");
//         });
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicFunctionalityProvider")
//     void retainMatching_BasicFunctionality(String description, Collection<String> values, String[] patterns, Collection<String> expected) {
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(new HashSet<>(expected), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("emptyInputsProvider")
//     void retainMatching_EmptyInputs(String description, Collection<String> values, String[] patterns, Collection<String> expected) {
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(expected, values);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_NullValuesVarArgs_ShouldThrowNPE() {
//         assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(null, ".*"));
//     }

//     @Test
//     void retainMatching_NullPatternsVarArgs_ShouldThrowNPE() {
//         Collection<String> values = toList("a", "b");
//         assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, (String[]) null));
//     }

//     @Test
//     void retainMatching_NullElementInValues_Ignored() {
//         // The collection contains a null element; it should simply be ignored.
//         Collection<String> values = new ArrayList<>(Arrays.asList("a", null, "c"));
//         StringCollectionUtil.retainMatching(values, "a", "c");
//         assertEquals(Arrays.asList("a", "c"), new ArrayList<>(values));
//     }

//     @Test
//     void retainMatching_NullPatternEntry_ShouldThrowIllegalArgumentException() {
//         Collection<String> values = toList("a", "b");
//         String[] patterns = new String[] { "a", null };
//         assertThrows(IllegalArgumentException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("complexRegexProvider")
//     void retainMatching_ComplexRegex(String description, Collection<String> values, String[] patterns, Collection<String> expected) {
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(new HashSet<>(expected), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_DuplicatePatterns_Ignored() {
//         Collection<String> values = toList("alpha", "beta", "gamma");
//         StringCollectionUtil.retainMatching(values, "a.*", "a.*");
//         // Only strings starting with 'a' should survive.
//         assertEquals(new HashSet<>(Arrays.asList("alpha", "gamma")), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("patternEdgeCasesProvider")
//     void retainMatching_PatternEdgeCases(String description, Collection<String> values, String[] patterns, Collection<String> expected) {
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(new HashSet<>(expected), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_InvalidRegex_ShouldThrowPatternSyntaxException() {
//         Collection<String> values = toList("test");
//         // malformed regex
//         String[] patterns = new String[] { "*invalid" };
//         assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_UnmodifiableValues_ShouldThrowUnsupportedOperationException() {
//         Collection<String> values = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("apple", "banana", "avocado")));
//         assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(values, "a.*"));
//     }

//     @Test
//     void retainMatching_UnmodifiablePatternsCollection_ShouldWork() {
//         Collection<String> values = toList("apple", "banana", "avocado");
//         Collection<String> patterns = Collections.unmodifiableList(Arrays.asList("a.*"));
//         // Call the overload that accepts a Collection<String> for patterns.
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(new HashSet<>(Arrays.asList("apple", "avocado")), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unicodeWhitespaceProvider")
//     void retainMatching_UnicodeAndWhitespace(String description, Collection<String> values, String[] patterns, Collection<String> expected) {
//         StringCollectionUtil.retainMatching(values, patterns);
//         assertEquals(new HashSet<>(expected), new HashSet<>(values));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_CollectionOverload_ConsistentWithVarArgs() {
//         Collection<String> valuesVarArgs = toList("one", "two", "three");
//         Collection<String> valuesCollection = toList("one", "two", "three");
//         // var‑args overload
//         StringCollectionUtil.retainMatching(valuesVarArgs, "t.*");
//         // collection overload
//         StringCollectionUtil.retainMatching(valuesCollection, Collections.singletonList("t.*"));
//         assertEquals(new HashSet<>(valuesVarArgs), new HashSet<>(valuesCollection));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void retainMatching_CollectionOverload_NullValues_ShouldThrowNPE() {
//         Collection<String> patterns = Collections.singletonList(".*");
//         assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(null, patterns));
//     }

//     @Test
//     void retainMatching_CollectionOverload_NullPatterns_ShouldThrowNPE() {
//         Collection<String> values = toList("apple", "banana");
//         assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, (Collection<String>) null));
//     }
}