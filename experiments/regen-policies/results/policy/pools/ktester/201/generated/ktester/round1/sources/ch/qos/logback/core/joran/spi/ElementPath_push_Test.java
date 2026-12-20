package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests for {@link ElementPath#push(String)}.
 *
 * The tests verify that the {@code push} method correctly adds elements to the
 * internal path representation and that the public accessor methods reflect the
 * expected state after each operation.
 */
class ElementPath_push_Test{

    private ElementPath elementPath;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guard against accidental reuse.
        elementPath = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("push adds a single element to an empty path")
    void pushAddsSingleElement() {
        // given
        String element = "configuration";

        // when
        elementPath.push(element);

        // then
        assertEquals(1, elementPath.size(), "size should be 1 after one push");
        assertEquals(element, elementPath.get(0), "first element should match the pushed value");
        assertEquals(element, elementPath.peekLast(), "peekLast should return the pushed element");
        List<String> copy = elementPath.getCopyOfPartList();
        assertNotNull(copy, "copy of part list should not be null");
        assertEquals(1, copy.size(), "copy size should reflect one element");
        assertEquals(element, copy.get(0), "copy content should match the pushed element");
    }

    @Test
    @DisplayName("push preserves order when adding multiple elements")
    void pushPreservesOrder() {
        // given
        String[] elements = {"configuration", "appender", "file"};

        // when
        for (String e : elements) {
            elementPath.push(e);
        }

        // then
        assertEquals(elements.length, elementPath.size(), "size should match number of pushes");
        for (int i = 0; i < elements.length; i++) {
            assertEquals(elements[i], elementPath.get(i), "element at index " + i + " should match");
        }
        assertEquals(elements[elements.length - 1], elementPath.peekLast(),
                "peekLast should return the last pushed element");
    }

    @Test
    @DisplayName("push accepts null values")
    void pushAcceptsNull() {
        // given
        String element = null;

        // when
        elementPath.push(element);

        // then
        assertEquals(1, elementPath.size(), "size should be 1 after pushing null");
        assertNull(elementPath.get(0), "the stored element should be null");
        assertNull(elementPath.peekLast(), "peekLast should return null when the last element is null");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(1, copy.size(), "copy should contain exactly one entry");
        assertNull(copy.get(0), "copy entry should be null");
    }
}