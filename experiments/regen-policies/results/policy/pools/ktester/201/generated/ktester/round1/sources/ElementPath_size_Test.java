package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementPath_size_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor yields an empty path.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        elementPath = null;
    }

    @Test
    @DisplayName("size() returns 0 for a newly created ElementPath")
    void sizeIsZeroForEmptyPath() {
        assertEquals(0, elementPath.size(), "A newly constructed ElementPath should contain no parts.");
    }

    @Test
    @DisplayName("size() reflects the number of elements supplied via List constructor")
    void sizeMatchesListConstructor() {
        List<String> parts = Arrays.asList("a", "b", "c");
        elementPath = new ElementPath(parts);
        assertEquals(parts.size(), elementPath.size(), "size() should equal the number of strings provided to the List constructor.");
    }

    @Test
    @DisplayName("size() correctly counts non‑empty segments from a slash‑separated string")
    void sizeParsesStringConstructor() {
        // Leading, trailing and consecutive slashes should be ignored.
        elementPath = new ElementPath("/root//child/sub/");
        // Expected parts: "root", "child", "sub"
        assertEquals(3, elementPath.size(), "size() should count only non‑empty path segments from the input string.");
    }

    @Test
    @DisplayName("size() updates after push and pop operations")
    void sizeChangesWithPushAndPop() {
        assertEquals(0, elementPath.size(), "Initially empty.");
        elementPath.push("first");
        assertEquals(1, elementPath.size(), "After one push, size should be 1.");
        elementPath.push("second");
        elementPath.push("third");
        assertEquals(3, elementPath.size(), "After three pushes, size should be 3.");
        elementPath.pop();
        assertEquals(2, elementPath.size(), "After one pop, size should decrease to 2.");
    }

    @Test
    @DisplayName("size() returns 0 when the string constructor receives null")
    void sizeWithNullStringConstructor() {
        elementPath = new ElementPath((String) null);
        assertEquals(0, elementPath.size(), "A null argument to the String constructor should result in an empty path.");
    }

    @Test
    @DisplayName("size() after pushing three distinct strings")
    void sizeAfterPush() {
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        assertEquals(3, elementPath.size(), "After pushing three distinct strings, size() must report 3.");
    }

    @Test
    @DisplayName("size() after pushing three strings then popping once")
    void sizeAfterPushAndPop() {
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        elementPath.pop();
        assertEquals(2, elementPath.size(), "After three pushes and one pop, size() must be 2.");
    }

    @Test
    @DisplayName("size() of a duplicate after pushing four strings")
    void sizeAfterDuplicate() {
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        elementPath.push("d");
        ElementPath duplicate = elementPath.duplicate();
        assertEquals(4, duplicate.size(), "Duplicate should contain the same number of elements (4).");
    }

    @Test
    @DisplayName("size() after a sequence of mixed push/pop operations")
    void sizeAfterMultipleOperations() {
        elementPath.push("x");
        elementPath.push("y");
        // list now: ["x"]
        elementPath.pop();
        elementPath.push("z");
        elementPath.push("w");
        elementPath.push("v");
        assertEquals(5, elementPath.size(), "After the described sequence, size() must be 5.");
    }

    @Test
    @DisplayName("size() after popping all previously pushed elements")
    void sizeAfterAllPops() {
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        elementPath.pop();
        elementPath.pop();
        elementPath.pop();
        assertEquals(0, elementPath.size(), "After pushing three elements and popping three times, size() must be 0.");
    }

    @Test
    @DisplayName("size() after pushing 1,000 distinct strings")
    void sizeAfterLargeNumberOfPushes() {
        for (int i = 0; i < 1000; i++) {
            elementPath.push("elem" + i);
        }
        assertEquals(1000, elementPath.size(), "After 1,000 pushes, size() should report 1,000.");
    }

    @Test
    @DisplayName("duplicate remains unchanged after original path is modified")
    void sizeDuplicateUnchangedAfterOriginalModification() {
        elementPath.push("first");
        elementPath.push("second");
        ElementPath duplicate = elementPath.duplicate();
        // Modify the original after duplication.
        elementPath.push("third");
        assertEquals(2, duplicate.size(), "Duplicate should keep its original size (2) after original is changed.");
        assertEquals(3, elementPath.size(), "Original should now report size 3.");
    }

    @Test
    @DisplayName("original remains unchanged after duplicate path is modified")
    void sizeDuplicateUnchangedAfterDuplicateModification() {
        elementPath.push("first");
        elementPath.push("second");
        ElementPath duplicate = elementPath.duplicate();
        // Modify the duplicate, not the original.
        duplicate.push("third");
        assertEquals(2, elementPath.size(), "Original should stay at size 2 after duplicate is changed.");
        assertEquals(3, duplicate.size(), "Duplicate should now report size 3.");
    }

    @Test
    @DisplayName("size() after pushing a null value")
    void sizeAfterPushNull() {
        elementPath.push(null);
        assertEquals(1, elementPath.size(), "Pushing null should increase size to 1.");
    }

    @Test
    @DisplayName("size() after pushing an empty string")
    void sizeAfterPushEmptyString() {
        elementPath.push("");
        assertEquals(1, elementPath.size(), "Pushing an empty string should increase size to 1.");
    }
}
