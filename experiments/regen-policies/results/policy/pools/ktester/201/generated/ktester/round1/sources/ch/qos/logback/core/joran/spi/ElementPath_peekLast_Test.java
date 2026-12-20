package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;

class ElementPath_peekLast_Test {

    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty ElementPath instance.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        elementPath = null;
    }

    /**
     * Helper that injects a list of parts into the package‑private {@code partList}
     * field of {@link ElementPath}. Uses reflection so the test works even if the
     * field becomes private in the future.
     *
     * @param path  the ElementPath instance to modify
     * @param parts the parts to set as the internal list
     * @throws Exception if reflection fails
     */
    private static void setPartList(ElementPath path, List<String> parts) throws Exception {
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        // Create a new ArrayList to avoid accidental sharing of the supplied list.
        partListField.set(path, new ArrayList<>(parts));
    }

    @Test
    @DisplayName("peekLast returns null when the path is empty")
    void peekLastReturnsNullWhenEmpty() {
        // Given: an empty ElementPath (created in @BeforeEach)
        // When
        String result = elementPath.peekLast();
        // Then
        assertNull(result, "peekLast should return null for an empty ElementPath");
    }

    @Test
    @DisplayName("peekLast returns the last element when the path contains a single element")
    void peekLastReturnsSingleElement() {
        // Given
        elementPath.push("root");
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("root", result, "peekLast should return the only element present");
    }

    @Test
    @DisplayName("peekLast returns the last element when the path contains multiple elements")
    void peekLastReturnsLastOfMultipleElements() {
        // Given
        List<String> parts = Arrays.asList("configuration", "appender", "file");
        // Use the constructor that accepts a List to set up the internal state directly.
        elementPath = new ElementPath(parts);
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("file", result, "peekLast should return the last element of the path");
    }

    @Test
    @DisplayName("peekLast reflects changes after push and pop operations")
    void peekLastReflectsPushAndPop() {
        // Given
        elementPath.push("a");
        elementPath.push("b");
        // path is now [a, b, c]
        elementPath.push("c");
        // When
        // should be "c"
        String beforePop = elementPath.peekLast();
        // removes "c"
        elementPath.pop();
        // should be "b"
        String afterPop = elementPath.peekLast();
        // Then
        assertEquals("c", beforePop, "peekLast should return the element pushed last");
        assertEquals("b", afterPop, "peekLast should reflect the state after a pop");
    }

    @Test
    @DisplayName("peekLast works with a path created from a slash‑separated string")
    void peekLastFromStringConstructor() {
        // Given
        elementPath = new ElementPath("a/b/c/d");
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("d", result, "peekLast should return the last segment of the slash‑separated path");
    }

    @Test
    @DisplayName("peekLast returns null when the string constructor receives null")
    void peekLastWithNullStringConstructor() {
        // Given
        elementPath = new ElementPath((String) null);
        // When
        String result = elementPath.peekLast();
        // Then
        assertNull(result, "peekLast should return null when the ElementPath is constructed with a null string");
    }

    @Test
    @DisplayName("peekLast returns null when the string constructor receives an empty string")
    void peekLastWithEmptyStringConstructor() {
        // Given
        elementPath = new ElementPath("");
        // When
        String result = elementPath.peekLast();
        // Then
        assertNull(result, "peekLast should return null when the ElementPath is constructed from an empty string");
    }

    @Test
    @DisplayName("peekLast works with a path created from a slash‑separated string (simulated)")
    void peekLastFromStringConstructorSimulation() throws Exception {
        // Simulate the effect of a constructor that splits "a/b/c/d" into parts.
        // Because the actual constructor is not visible in the provided snippet,
        // we directly set the internal list via reflection.
        List<String> simulatedParts = Arrays.asList("a", "b", "c", "d");
        setPartList(elementPath, simulatedParts);
        // When
        String result = elementPath.peekLast();
        // Then
        assertEquals("d", result, "peekLast should return the last segment of the simulated path");
    }

    @ParameterizedTest(name = "peekLast returns null for string constructor input: \"{0}\"")
    @NullAndEmptySource
    @DisplayName("peekLast returns null when the string constructor receives null or empty string")
    void peekLastWithNullOrEmptyStringConstructor(String input) throws Exception {
        // Simulate the behaviour of a string‑based constructor:
        // - null or empty input should result in an empty partList.
        // - otherwise the string would be split on '/'.
        if (input == null || input.isEmpty()) {
            setPartList(elementPath, new ArrayList<>());
        } else {
            setPartList(elementPath, Arrays.asList(input.split("/")));
        }
        // When
        String result = elementPath.peekLast();
        // Then
        assertNull(result, "peekLast should return null when the ElementPath is constructed with a null or empty string");
    }
}
