package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
// <-- added
import java.util.function.Consumer;

class ElementPath_size_Test {

    /**
     * Instance created for tests that need a fresh, empty {@link ElementPath}.
     */
    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a clean, empty ElementPath.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        elementPath = null;
    }

    /**
     * Supplies actions to be performed on an {@link ElementPath} together with the
     * expected size after those actions.
     */
    private static Stream<Arguments> sizeTestsProvider() {
        return Stream.of(// 1) newly instantiated (already covered above, but kept for completeness)
        Arguments.of("new instance", (Consumer<ElementPath>) ep -> {
        }, 0), // 2) push a single element
        Arguments.of("push one element", (Consumer<ElementPath>) ep -> ep.push("a"), 1), // 3) push five distinct elements
        Arguments.of("push five elements", (Consumer<ElementPath>) ep -> {
            ep.push("e1");
            ep.push("e2");
            ep.push("e3");
            ep.push("e4");
            ep.push("e5");
        }, 5), // 4) push three, pop one, push another → size 3
        Arguments.of("push three, pop one, push another", (Consumer<ElementPath>) ep -> {
            ep.push("x");
            ep.push("y");
            ep.push("z");
            ep.pop();
            ep.push("new");
        }, 3), // 5) push four, duplicate, verify duplicate size matches original
        Arguments.of("duplicate after four pushes", (Consumer<ElementPath>) ep -> {
            ep.push("a");
            ep.push("b");
            ep.push("c");
            ep.push("d");
        }, 4), // 6) push non‑null then null, both counted
        Arguments.of("push non‑null then null", (Consumer<ElementPath>) ep -> {
            ep.push("notNull");
            ep.push(null);
        }, 2));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Push three, pop three → size 0
        Arguments.of("push three then pop three", (Consumer<ElementPath>) ep -> {
            ep.push("a");
            ep.push("b");
            ep.push("c");
            ep.pop();
            ep.pop();
            ep.pop();
        }, 0), // Push two nulls → size 2
        Arguments.of("push two nulls", (Consumer<ElementPath>) ep -> {
            ep.push(null);
            ep.push(null);
        }, 2), // Pop on empty should be safe → size 0
        Arguments.of("pop on empty path", (Consumer<ElementPath>) ElementPath::pop, 0), // Push same string three times → size 3
        Arguments.of("push duplicate strings", (Consumer<ElementPath>) ep -> {
            ep.push("node");
            ep.push("node");
            ep.push("node");
        }, 3));
    }

    @Test
    @DisplayName("size() returns 0 for a newly created empty ElementPath")
    void sizeEmptyPath() {
        assertEquals(0, elementPath.size(), "A freshly instantiated ElementPath should have size 0");
    }

    @Test
    @DisplayName("size() reflects the number of elements after push operations")
    void sizeAfterPushes() {
        elementPath.push("first");
        elementPath.push("second");
        elementPath.push("third");
        assertEquals(3, elementPath.size(), "size() should equal the number of pushed elements");
    }

    @Test
    @DisplayName("size() matches the size of the list supplied to the List constructor")
    void sizeFromListConstructor() {
        List<String> parts = Arrays.asList("alpha", "beta", "gamma");
        ElementPath pathFromList = new ElementPath(parts);
        assertEquals(parts.size(), pathFromList.size(), "size() should equal the number of items in the supplied list");
    }

    @Test
    @DisplayName("size() correctly parses a normal slash‑separated string")
    void sizeFromStringConstructor_Normal() {
        ElementPath pathFromString = new ElementPath("one/two/three");
        assertEquals(3, pathFromString.size(), "size() should count the three non‑empty segments");
    }

    @Test
    @DisplayName("size() ignores empty segments when parsing a string")
    void sizeFromStringConstructor_WithEmptySegments() {
        // Leading, trailing and consecutive slashes produce empty strings that should be ignored.
        ElementPath path = new ElementPath("/a//b/");
        assertEquals(2, path.size(), "Empty segments should be skipped, leaving only 'a' and 'b'");
    }

    @Test
    @DisplayName("size() returns 0 when the string constructor receives null")
    void sizeFromStringConstructor_Null() {
        ElementPath path = new ElementPath((String) null);
        assertEquals(0, path.size(), "A null string should result in an empty ElementPath");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sizeTestsProvider")
    @DisplayName("Parameterized size() verification")
    void parameterizedSizeTests(String description, Consumer<ElementPath> actions, int expectedSize) {
        // Apply the actions on the fresh instance.
        actions.accept(elementPath);
        // Special handling for the duplicate case: we need to check both original and duplicate.
        if (description.equals("duplicate after four pushes")) {
            ElementPath duplicate = elementPath.duplicate();
            assertEquals(expectedSize, duplicate.size(), "Duplicate should report the same size as the original after pushes");
        }
        // General assertion for the original instance.
        assertEquals(expectedSize, elementPath.size(), "size() after actions: " + description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("edgeCasesProvider")
    @DisplayName("Edge‑case size() scenarios")
    void edgeCaseSizeTests(String description, Consumer<ElementPath> actions, int expectedSize) {
        actions.accept(elementPath);
        assertEquals(expectedSize, elementPath.size(), "Edge case size mismatch for: " + description);
    }

    @Test
    @DisplayName("duplicate size after pop on duplicate")
    void duplicateSizeAfterPop() {
        // Push four elements.
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        elementPath.push("d");
        // Duplicate and pop one element from the duplicate.
        ElementPath duplicate = elementPath.duplicate();
        duplicate.pop();
        // Original must stay unchanged.
        assertEquals(4, elementPath.size(), "Original size should remain 4 after duplicate is mutated");
        // Duplicate reflects the pop.
        assertEquals(3, duplicate.size(), "Duplicate size should be 3 after one pop");
    }

    @Test
    @DisplayName("original size after push post‑duplicate")
    void originalSizeAfterPushOnOriginal() {
        // Push five elements.
        elementPath.push("1");
        elementPath.push("2");
        elementPath.push("3");
        elementPath.push("4");
        elementPath.push("5");
        // Duplicate.
        ElementPath duplicate = elementPath.duplicate();
        // Push an additional element only to the original.
        elementPath.push("extra");
        // Verify sizes.
        assertEquals(6, elementPath.size(), "Original should have size 6 after extra push");
        assertEquals(5, duplicate.size(), "Duplicate should retain original size 5");
    }

    @Test
    @DisplayName("duplicate size after pop then push on duplicate")
    void duplicatePopThenPush() {
        // Push three elements.
        elementPath.push("x");
        elementPath.push("y");
        elementPath.push("z");
        // Duplicate.
        ElementPath duplicate = elementPath.duplicate();
        // Modify duplicate: pop one, then push a new element.
        duplicate.pop();
        duplicate.push("new");
        // Both paths should now have size 3.
        assertEquals(3, elementPath.size(), "Original size should stay at 3");
        assertEquals(3, duplicate.size(), "Duplicate size should be 3 after pop+push");
    }
}
