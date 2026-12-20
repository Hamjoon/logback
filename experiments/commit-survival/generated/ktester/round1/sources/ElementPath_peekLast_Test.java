package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class ElementPath_peekLast_Test {

    private ElementPath elementPath;

    /**
     * Simple immutable holder for the arguments of the parameterized test.
     */
    private static final class ArgumentsHolder {

        final String[] parts;

        final String expected;

        final String description;

        ArgumentsHolder(String[] parts, String expected, String description) {
            this.parts = parts;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty ElementPath instance.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        elementPath = null;
    }

    /**
     * Supplies the two JSON test cases:
     * <ul>
     *   <li>push two elements → expect the second</li>
     *   <li>push a single element → expect that element</li>
     * </ul>
     */
    static Stream<ArgumentsHolder> nonEmptyProvider() {
        return Stream.of(new ArgumentsHolder(new String[] { "first", "second" }, "second", "Push two elements ('first', 'second') and verify peekLast() returns 'second'."), new ArgumentsHolder(new String[] { "only" }, "only", "Push a single element ('only') and verify peekLast() returns 'only'."));
    }

    @Test
    void peekLast_ShouldReturnNull_WhenPartListIsEmpty() {
        // Given: a newly created ElementPath (its part list is empty)
        // When
        String result = elementPath.peekLast();
        // Then
        assertNull(result, "peekLast() should return null when the path is empty");
    }

    @Test
    void peekLast_ShouldReturnOnlyElement_WhenPartListHasSingleItem() {
        // Given
        elementPath.push("root");
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("root", result, "peekLast() should return the sole element in the list");
        // Verify that the internal list still contains exactly one element
        assertEquals(1, elementPath.size(), "The size should remain unchanged after peekLast()");
    }

    @Test
    void peekLast_ShouldReturnLastElement_WhenPartListHasMultipleItems() {
        // Given
        List<String> parts = Arrays.asList("configuration", "appender", "encoder");
        // Use the constructor that accepts a List to pre‑populate the path
        elementPath = new ElementPath(parts);
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("encoder", result, "peekLast() should return the last element of the list");
        // Ensure the list content is unchanged
        assertEquals(3, elementPath.size(), "The size should remain unchanged after peekLast()");
        assertEquals("configuration", elementPath.get(0));
        assertEquals("appender", elementPath.get(1));
        assertEquals("encoder", elementPath.get(2));
    }

    @Test
    void peekLast_ShouldWorkWithPathStringConstructor() {
        // Given a path string that contains empty segments (e.g., leading/trailing slashes)
        ElementPath pathFromString = new ElementPath("/a/b//c/");
        // When
        String result = pathFromString.peekLast();
        // Then
        assertEquals("c", result, "peekLast() should ignore empty segments and return the last non‑empty part");
        assertEquals(3, pathFromString.size(), "Only non‑empty segments should be stored");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nonEmptyProvider")
    void peekLast_ShouldReturnLastElement_ForVariousNonEmptyLists(ArgumentsHolder holder) {
        // Given: push the supplied elements
        for (String part : holder.parts) {
            elementPath.push(part);
        }
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals(holder.expected, result, "peekLast() should return the last pushed element");
        // Verify that the internal list size is unchanged
        assertEquals(holder.parts.length, elementPath.size(), "The size should remain unchanged after peekLast()");
        // Verify the internal state via reflection (ensuring no accidental mutation)
        try {
            Field partListField = ElementPath.class.getDeclaredField("partList");
            partListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ArrayList<String> internalList = (ArrayList<String>) partListField.get(elementPath);
            assertEquals(Arrays.asList(holder.parts), internalList, "Internal partList must retain the original order and content");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting partList: " + e.getMessage());
        }
    }

    /**
     * --------------------------------------------------------------------- **
     */
    @Test
    void peekLast_ShouldReflectNewLastElement_AfterPop() {
        // Given
        elementPath.push("a");
        elementPath.push("b");
        // list = [a, b, c]
        elementPath.push("c");
        // When: remove the last element
        // now list = [a, b]
        elementPath.pop();
        // Then
        assertEquals("b", elementPath.peekLast(), "After pop(), peekLast() must return the new last element");
        assertEquals(2, elementPath.size(), "Size should be decremented after pop()");
    }

    /**
     * --------------------------------------------------------------------- **
     */
    @Test
    void peekLast_OnDuplicate_ShouldReturnSameLastElement() {
        // Given
        elementPath.push("x");
        elementPath.push("y");
        elementPath.push("z");
        // When
        ElementPath duplicate = elementPath.duplicate();
        // Then
        assertNotSame(elementPath, duplicate, "duplicate() should return a distinct instance");
        assertEquals("z", duplicate.peekLast(), "peekLast() on the duplicate must return the same last element as the original");
        assertEquals(elementPath.size(), duplicate.size(), "Duplicate must have the same size as the original");
    }
}
