package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementPath_toStableString_Test {

    /**
     * Supplies test data for {@link #toStableString_returnsExpectedString(List, String)}.
     *
     * <p>Each {@link Arguments} instance represents a distinct test case:
     * <ul>
     *   <li>Empty list → {@code ""} (covers the JSON case).</li>
     *   <li>Single element → {@code "[root]"}</li>
     *   <li>Multiple elements → {@code "[a][b][c]"}</li>
     *   <li>List containing {@code null} → {@code "[null]"}</li>
     * </ul>
     * </p>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> providePartLists() {
        return Stream.of(// JSON‑derived empty‑list case
        Arguments.of(Collections.emptyList(), ""), // Single‑part case
        Arguments.of(Collections.singletonList("root"), "[root]"), // Multiple‑part case
        Arguments.of(Arrays.asList("a", "b", "c"), "[a][b][c]"), // Edge case: list containing a null element (StringBuilder will append "null")
        Arguments.of(Collections.singletonList(null), "[null]"));
    }

    @Test
    void toStableString_returnsEmptyString_whenNoParts() {
        // given
        // partList is empty
        ElementPath path = new ElementPath();
        // when
        String stable = path.toStableString();
        // then
        assertEquals("", stable, "Stable string should be empty when there are no parts");
    }

    @Test
    void toStableString_formatsSinglePartCorrectly() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[root]", stable);
    }

    @Test
    void toStableString_formatsMultiplePartsCorrectly() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        path.push("leaf");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[root][child][leaf]", stable);
    }

    @Test
    void toStableString_usesConstructorWithStringPath() {
        // given a slash‑separated path string
        ElementPath path = new ElementPath("a/b/c");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[a][b][c]", stable);
    }

    @Test
    void toStableString_usesConstructorWithList() {
        // given a list of parts
        List<String> parts = Arrays.asList("one", "two", "three");
        ElementPath path = new ElementPath(parts);
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[one][two][three]", stable);
    }

    @Test
    void toString_delegatesTo_toStableString() {
        // given
        ElementPath path = new ElementPath();
        path.push("alpha");
        path.push("beta");
        // when
        String viaToString = path.toString();
        String viaStable = path.toStableString();
        // then
        assertEquals(viaStable, viaToString, "toString() should return the same value as toStableString()");
    }

    /**
     * Validates that {@link ElementPath#toStableString()} returns the expected
     * string for the supplied list of parts.
     *
     * <p>The JSON test case provides a single scenario: an empty {@code partList}
     * should produce an empty string (no brackets). The method source also supplies
     * additional representative cases (single and multiple parts) to increase
     * confidence in the implementation.</p>
     *
     * @param parts    the list of path parts to initialise the {@link ElementPath}
     * @param expected the expected stable string representation
     */
    @ParameterizedTest(name = "[{index}] parts={0} => expected=\"{1}\"")
    @MethodSource("providePartLists")
    void toStableString_returnsExpectedString(List<String> parts, String expected) {
        // given – construct an ElementPath using the list‑based constructor
        ElementPath path = new ElementPath(parts);
        // when – invoke the method under test
        String actual = path.toStableString();
        // then – verify the output matches the expectation
        assertEquals(expected, actual, () -> "Stable string mismatch for parts " + parts);
    }
}
