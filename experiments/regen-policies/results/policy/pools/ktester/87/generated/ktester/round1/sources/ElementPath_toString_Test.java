package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementPath_toString_Test {

    /**
     * Instance used in most tests – created fresh before each test.
     */
    private ElementPath elementPath;

    /* ------------------------------------------------------------
     *  Helper class for parameterised arguments
     *  ------------------------------------------------------------ */
    private static class ArgumentsHolder {

        final String[] parts;

        final String expected;

        ArgumentsHolder(String[] parts, String expected) {
            this.parts = parts;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "[" + String.join(", ", parts) + "] → \"" + expected + "\"";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a new, empty ElementPath for every test case
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        elementPath = null;
    }

    /**
     * Data for simple concatenation tests (1‑3 parts).
     */
    static Stream<ArgumentsHolder> simpleConcatProvider() {
        return Stream.of(new ArgumentsHolder(new String[] { "root" }, "root"), new ArgumentsHolder(new String[] { "root", "child" }, "root/child"), new ArgumentsHolder(new String[] { "root", "child", "grand" }, "root/child/grand"));
    }

    @Test
    @DisplayName("toString() on an empty ElementPath returns an empty string")
    void emptyPathReturnsEmptyString() {
        // given – elementPath is freshly created and empty
        // when
        String result = elementPath.toString();
        // then
        assertEquals("", result, "An empty ElementPath should produce an empty string representation");
    }

    @Test
    @DisplayName("toString() after pushing a single part returns that part")
    void singlePartPath() {
        // given
        elementPath.push("root");
        // when
        String result = elementPath.toString();
        // then
        assertEquals("root", result, "A single‑element path should be represented by the element itself");
    }

    @Test
    @DisplayName("toString() after pushing multiple parts returns a '/'‑joined string")
    void multiplePartsPath() {
        // given
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("leaf");
        // when
        String result = elementPath.toString();
        // then
        assertEquals("root/child/leaf", result, "Multiple parts should be joined with '/' in the stable string");
    }

    @Test
    @DisplayName("toString() on a path created from a String constructor yields the same string")
    void constructedFromString() {
        // given
        String pathStr = "a/b/c/d";
        ElementPath fromString = new ElementPath(pathStr);
        // when
        String result = fromString.toString();
        // then
        assertEquals(pathStr, result, "The string constructor should produce an ElementPath whose toString equals the original string");
    }

    @Test
    @DisplayName("toString() on a path constructed with a null String yields an empty string")
    void constructedFromNullString() {
        // given
        ElementPath fromNull = new ElementPath((String) null);
        // when
        String result = fromNull.toString();
        // then
        assertEquals("", result, "A null argument to the String constructor should result in an empty path representation");
    }

    @Test
    @DisplayName("toString() on a path created from a List yields a '/'‑joined string")
    void constructedFromList() {
        // given
        List<String> parts = new ArrayList<>();
        parts.add("one");
        parts.add("two");
        parts.add("three");
        ElementPath fromList = new ElementPath(parts);
        // when
        String result = fromList.toString();
        // then
        assertEquals("one/two/three", result, "The List constructor should produce a stable string with parts joined by '/'");
    }

    @Test
    @DisplayName("toString() reflects modifications after pop()")
    void popReflectsInString() {
        // given
        elementPath.push("alpha");
        elementPath.push("beta");
        elementPath.push("gamma");
        // when
        // removes "gamma"
        elementPath.pop();
        String result = elementPath.toString();
        // then
        assertEquals("alpha/beta", result, "After popping the last element, the string representation should no longer contain it");
    }

    @ParameterizedTest(name = "toString() with parts {0} → \"{1}\"")
    @MethodSource("simpleConcatProvider")
    void simpleConcatenation(ArgumentsHolder holder) {
        // given
        for (String part : holder.parts) {
            elementPath.push(part);
        }
        // when
        String result = elementPath.toString();
        // then
        assertEquals(holder.expected, result);
    }

    /**
     * Data for pop‑after‑push scenario (case 4 in JSON).
     */
    @Test
    @DisplayName("toString() after pushing three parts and popping once")
    void threePartsThenPop() {
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("grand");
        // remove "grand"
        elementPath.pop();
        assertEquals("root/child", elementPath.toString(), "After popping the last element, the remaining path should be correctly represented");
    }

    /**
     * Data for special‑character handling (case 5).
     */
    @Test
    @DisplayName("toString() includes spaces and special characters verbatim")
    void specialCharactersInParts() {
        elementPath.push("root");
        elementPath.push("space part");
        elementPath.push("!@#$%^&*()");
        assertEquals("root/space part/!@#$%^&*()", elementPath.toString(), "Parts containing spaces or special symbols must appear unchanged in the string");
    }

    /**
     * Data for a long path consisting of the alphabet (case 6).
     */
    @Test
    @DisplayName("toString() correctly joins a long (26‑part) path")
    void longAlphabetPath() {
        StringBuilder expected = new StringBuilder();
        for (char c = 'a'; c <= 'z'; c++) {
            String part = String.valueOf(c);
            elementPath.push(part);
            expected.append(part);
            if (c != 'z') {
                expected.append('/');
            }
        }
        assertEquals(expected.toString(), elementPath.toString(), "A path with 26 parts should be joined without truncation or errors");
    }

    /**
     * Test for duplication semantics (case 7).
     */
    @Test
    @DisplayName("duplicate() creates an independent copy")
    void duplicateIndependence() {
        // given – original path with two parts
        elementPath.push("original");
        elementPath.push("first");
        ElementPath copy = elementPath.duplicate();
        // modify original after duplication
        elementPath.push("second");
        // remove "second" again, leaving original unchanged
        elementPath.pop();
        // when – toString on both instances
        String originalString = elementPath.toString();
        String copyString = copy.toString();
        // then – copy must retain the state at duplication time
        assertEquals("original/first", copyString, "The duplicate should not reflect modifications performed on the original after duplication");
        assertEquals("original/first", originalString, "Original path after push‑pop should still be \"original/first\"");
    }

    @Test
    @DisplayName("toString() throws NullPointerException when a null part is pushed")
    void toStringThrowsWhenNullPartPushed() {
        // given – push a null reference (the API does not forbid it)
        elementPath.push(null);
        // when / then
        assertThrows(NullPointerException.class, elementPath::toString, "toString should throw NPE because toStableString will dereference a null element");
    }

    @Test
    @DisplayName("toString() throws NullPointerException when internal partList is null via reflection")
    void toStringThrowsWhenInternalListIsNull() throws Exception {
        // given – use reflection to corrupt the internal state
        Field listField = ElementPath.class.getDeclaredField("partList");
        listField.setAccessible(true);
        // force partList to null
        listField.set(elementPath, null);
        // when / then
        assertThrows(NullPointerException.class, elementPath::toString, "If partList is null, toString (via toStableString) should raise NPE");
    }
}
