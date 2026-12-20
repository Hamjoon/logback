package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

// kept for consistency with the template; not used here
@ExtendWith(MockitoExtension.class)
class ElementSelector_isContainedIn_Test {

    /**
     * Supplies the data for {@link #testIsContainedIn_withStableStrings}.
     *
     * <p>Each argument is:
     * <ul>
     *   <li>selectorStable – the string returned by {@code selector.toStableString()}</li>
     *   <li>targetStable   – the string returned by {@code p.toStableString()}</li>
     *   <li>expectedResult – what {@code isContainedIn} should return</li>
     *   <li>description    – a human readable description used as the test name</li>
     * </ul>
     */
    private static Stream<Arguments> provideStringBasedCases() {
        String largeTarget = "a".repeat(5000);
        String largeSelector = "a".repeat(1000);
        return Stream.of(// Contained Substring
        Arguments.of("child", "root/child/grand", true, "Contained Substring – selector appears inside target"), // Not Contained Substring
        Arguments.of("child", "root/parent/grand", false, "Not Contained Substring – selector does not appear inside target"), // Exact Match
        Arguments.of("node", "node", true, "Exact Match – selector and target are identical"), // Empty Selector String (empty string is a substring of any string)
        Arguments.of("", "any/string", true, "Empty Selector String – should be considered contained"), // Empty Target String (non‑empty selector cannot be contained)
        Arguments.of("nonEmpty", "", false, "Empty Target String – selector cannot be contained"), // Both Empty Strings
        Arguments.of("", "", true, "Both Empty Strings – empty contains empty"), // Selector Longer Than Target
        Arguments.of("muchLongerString", "short", false, "Selector Longer Than Target – cannot be a substring"), // Multiple Occurrences
        Arguments.of("abc", "abcabcabc", true, "Multiple Occurrences – selector appears several times"), // Case Sensitivity
        Arguments.of("casesensitive", "CaseSensitive", false, "Case Sensitivity – String.contains is case‑sensitive"), // Unicode Characters
        Arguments.of("é/na", "café/naïve", true, "Unicode Characters – substring with accented characters"), // Whitespace Sensitivity
        Arguments.of("b ", "a b c", true, "Whitespace Sensitivity – spaces are significant"), // Large Strings Performance (sanity check that the method works with big data)
        Arguments.of(largeSelector, largeTarget, true, "Large Strings Performance – long strings should still work"));
    }

    @Test
    void whenArgumentIsNull_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.isContainedIn(null), "isContainedIn should return false when the supplied ElementPath is null");
    }

    @Test
    void whenSelectorEqualsPath_thenReturnsTrue() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.isContainedIn(path), "Exact match should be reported as contained");
    }

    @Test
    void whenSelectorIsSubPathOfPath_thenReturnsTrue() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath path = new ElementPath("a/b/c/d");
        assertTrue(selector.isContainedIn(path), "Selector that appears as a sub‑path of the supplied path should be contained");
    }

    @Test
    void whenSelectorLongerThanPath_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath path = new ElementPath("a/b");
        assertFalse(selector.isContainedIn(path), "A selector longer than the supplied path cannot be contained");
    }

    @Test
    void whenDifferentSlashRepresentations_thenStillWorks() {
        // The constructors normalise leading and duplicate slashes.
        ElementSelector selector = new ElementSelector("/a/b");
        ElementPath path = new ElementPath("//a/b/");
        assertTrue(selector.isContainedIn(path), "Different textual representations that resolve to the same stable string should match");
    }

    @Test
    void whenWildcardIsPresent_thenTreatedAsLiteral() {
        // The method does not interpret '*' specially; it is just part of the string.
        ElementSelector selector = new ElementSelector("*");
        ElementPath path = new ElementPath("a/*/c");
        assertTrue(selector.isContainedIn(path), "Wildcard characters are treated as literals in the containment check");
    }

    @Test
    void whenSelectorNotPresentInPath_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.isContainedIn(path), "Selector that does not occur in the path should not be considered contained");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests for normal string handling
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("provideStringBasedCases")
    void testIsContainedIn_withStableStrings(String selectorStable, String targetStable, boolean expectedResult, String description) {
        // Stub the target ElementPath
        ElementPath mockPath = mock(ElementPath.class);
        when(mockPath.toStableString()).thenReturn(targetStable);
        // Create a real selector instance but stub its toStableString()
        ElementSelector selector = spy(new ElementSelector("dummy"));
        when(selector.toStableString()).thenReturn(selectorStable);
        // Execute the method under test
        boolean actual = selector.isContainedIn(mockPath);
        // Verify the outcome
        assertEquals(expectedResult, actual, () -> "Unexpected result for case: " + description);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for null stable strings – expect NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    void whenTargetStableStringIsNull_thenThrowsNullPointerException() {
        // Target's toStableString() returns null
        ElementPath mockPath = mock(ElementPath.class);
        when(mockPath.toStableString()).thenReturn(null);
        // Selector returns a non‑null stable string
        ElementSelector selector = spy(new ElementSelector("any"));
        when(selector.toStableString()).thenReturn("any");
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(mockPath), "When the target's stable string is null, a NPE should be thrown");
    }

    @Test
    void whenSelectorStableStringIsNull_thenThrowsNullPointerException() {
        // Target returns a normal stable string
        ElementPath mockPath = mock(ElementPath.class);
        when(mockPath.toStableString()).thenReturn("any");
        // Selector's toStableString() returns null
        ElementSelector selector = spy(new ElementSelector("dummy"));
        when(selector.toStableString()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(mockPath), "When the selector's stable string is null, a NPE should be thrown");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for RuntimeException propagation from toStableString()
     * --------------------------------------------------------------------- */
    @Test
    void whenTargetToStableStringThrowsRuntimeException_thenPropagates() {
        // Simulate a runtime exception from the target
        ElementPath mockPath = mock(ElementPath.class);
        when(mockPath.toStableString()).thenThrow(new RuntimeException("target failure"));
        ElementSelector selector = spy(new ElementSelector("any"));
        when(selector.toStableString()).thenReturn("any");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> selector.isContainedIn(mockPath), "RuntimeException from target should propagate");
        assertEquals("target failure", thrown.getMessage());
    }

    @Test
    void whenSelectorToStableStringThrowsRuntimeException_thenPropagates() {
        // Normal target
        ElementPath mockPath = mock(ElementPath.class);
        when(mockPath.toStableString()).thenReturn("any");
        // Selector throws when its stable string is requested
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.toStableString()).thenThrow(new RuntimeException("selector failure"));
        // isContainedIn is a real method – we need a partial mock that calls the real code
        when(selector.isContainedIn(any())).thenCallRealMethod();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> selector.isContainedIn(mockPath), "RuntimeException from selector should propagate");
        assertEquals("selector failure", thrown.getMessage());
    }
}