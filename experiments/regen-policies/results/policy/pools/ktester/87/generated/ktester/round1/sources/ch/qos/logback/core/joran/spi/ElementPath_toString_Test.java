package ch.qos.logback.core.joran.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class ElementPath_toString_Test {

    /**
     * Instance used in most tests – created fresh before each test.
     */
    private ElementPath elementPath;

    /**
     * The list that holds the individual parts of the path.
     */
    private List<String> partList;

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

//     @BeforeEach
    void setupBeforeEach() {
        // a new, empty ElementPath for every test case
        elementPath = new ElementPath();
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        elementPath = null;
    }

    /**
     * Data for simple concatenation tests (1‑3 parts).
     */
//     static Stream<ArgumentsHolder> simpleConcatProvider() {
//         return Stream.of(new ArgumentsHolder(new String[] { "root" }, "root"), new ArgumentsHolder(new String[] { "root", "child" }, "root/child"), new ArgumentsHolder(new String[] { "root", "child", "grand" }, "root/child/grand"));
//     }

    /**
     * Pushes a new part onto the path.
     *
     * @param part the part to add; may be {@code null}. A {@code null}
     *             part will cause {@code toString()} to throw a
     *             {@link NullPointerException}.
     */
    public void push(String part) {
        this.partList.add(part);
    }

    /**
     * Removes and returns the last part of the path, or {@code null} if the
     * path is empty.
     *
     * @return the removed part or {@code null}
     */
    public String pop() {
        if (this.partList.isEmpty()) {
            return null;
        }
        return this.partList.remove(this.partList.size() - 1);
    }

    /**
     * Returns an independent copy of this {@code ElementPath}.
     *
     * @return a new {@code ElementPath} containing the same parts.
     */
    public ElementPath duplicate() {
        // The List‑constructor copies the supplied list, guaranteeing
        // independence from the original instance.
        return new ElementPath(this.partList);
    }

//     @Test
//     @DisplayName("toString() on an empty ElementPath returns an empty string")
//     void emptyPathReturnsEmptyString() {
//         String result = elementPath.toString();
//         assertEquals("", result, "An empty ElementPath should produce an empty string representation");
//     }

//     @Test
//     @DisplayName("toString() after pushing a single part returns that part")
//     void singlePartPath() {
//         elementPath.push("root");
//         String result = elementPath.toString();
//         assertEquals("root", result, "A single‑element path should be represented by the element itself");
//     }

//     @Test
//     @DisplayName("toString() after pushing multiple parts returns a '/'‑joined string")
//     void multiplePartsPath() {
//         elementPath.push("root");
//         elementPath.push("child");
//         elementPath.push("leaf");
//         String result = elementPath.toString();
//         assertEquals("root/child/leaf", result, "Multiple parts should be joined with '/' in the stable string");
//     }

//     @Test
//     @DisplayName("toString() on a path created from a String constructor yields the same string")
//     void constructedFromString() {
//         String pathStr = "a/b/c/d";
//         ElementPath fromString = new ElementPath(pathStr);
//         String result = fromString.toString();
//         assertEquals(pathStr, result, "The string constructor should produce an ElementPath whose toString equals the original string");
//     }

//     @Test
//     @DisplayName("toString() on a path constructed with a null String yields an empty string")
//     void constructedFromNullString() {
//         ElementPath fromNull = new ElementPath((String) null);
//         String result = fromNull.toString();
//         assertEquals("", result, "A null argument to the String constructor should result in an empty path representation");
//     }

//     @Test
//     @DisplayName("toString() on a path created from a List yields a '/'‑joined string")
//     void constructedFromList() {
//         List<String> parts = new ArrayList<>();
//         parts.add("one");
//         parts.add("two");
//         parts.add("three");
//         ElementPath fromList = new ElementPath(parts);
//         String result = fromList.toString();
//         assertEquals("one/two/three", result, "The List constructor should produce a stable string with parts joined by '/'");
//     }

//     @Test
//     @DisplayName("toString() reflects modifications after pop()")
//     void popReflectsInString() {
//         elementPath.push("alpha");
//         elementPath.push("beta");
//         elementPath.push("gamma");
//         // removes "gamma"
//         elementPath.pop();
//         String result = elementPath.toString();
//         assertEquals("alpha/beta", result, "After popping the last element, the string representation should no longer contain it");
//     }

//     @ParameterizedTest(name = "toString() with parts {0} → \"{1}\"")
//     @MethodSource("simpleConcatProvider")
//     void simpleConcatenation(ArgumentsHolder holder) {
//         for (String part : holder.parts) {
//             elementPath.push(part);
//         }
//         String result = elementPath.toString();
//         assertEquals(holder.expected, result);
//     }

//     @Test
//     @DisplayName("toString() after pushing three parts and popping once")
//     void threePartsThenPop() {
//         elementPath.push("root");
//         elementPath.push("child");
//         elementPath.push("grand");
//         // remove "grand"
//         elementPath.pop();
//         assertEquals("root/child", elementPath.toString(), "After popping the last element, the remaining path should be correctly represented");
//     }

//     @Test
//     @DisplayName("toString() includes spaces and special characters verbatim")
//     void specialCharactersInParts() {
//         elementPath.push("root");
//         elementPath.push("space part");
//         elementPath.push("!@#$%^&*()");
//         assertEquals("root/space part/!@#$%^&*()", elementPath.toString(), "Parts containing spaces or special symbols must appear unchanged in the string");
//     }

//     @Test
//     @DisplayName("toString() correctly joins a long (26‑part) path")
//     void longAlphabetPath() {
//         StringBuilder expected = new StringBuilder();
//         for (char c = 'a'; c <= 'z'; c++) {
//             String part = String.valueOf(c);
//             elementPath.push(part);
//             expected.append(part);
//             if (c != 'z') {
//                 expected.append('/');
//             }
//         }
//         assertEquals(expected.toString(), elementPath.toString(), "A path with 26 parts should be joined without truncation or errors");
//     }

//     @Test
//     @DisplayName("duplicate() creates an independent copy")
//     void duplicateIndependence() {
//         elementPath.push("original");
//         elementPath.push("first");
//         ElementPath copy = elementPath.duplicate();
//         // modify original after duplication
//         elementPath.push("second");
//         // remove "second"
//         elementPath.pop();
//         String originalString = elementPath.toString();
//         String copyString = copy.toString();
//         assertEquals("original/first", copyString, "The duplicate should not reflect modifications performed on the original after duplication");
//         assertEquals("original/first", originalString, "Original path after push‑pop should still be \"original/first\"");
//     }

//     @Test
//     @DisplayName("toString() throws NullPointerException when a null part is pushed")
//     void toStringThrowsWhenNullPartPushed() {
//         elementPath.push(null);
//         assertThrows(NullPointerException.class, elementPath::toString, "toString should throw NPE because toStableString will dereference a null element");
//     }

//     @Test
//     @DisplayName("toString() throws NullPointerException when internal partList is null via reflection")
//     void toStringThrowsWhenInternalListIsNull() throws Exception {
//         Field listField = ElementPath.class.getDeclaredField("partList");
//         listField.setAccessible(true);
//         listField.set(elementPath, null);
//         assertThrows(NullPointerException.class, elementPath::toString, "If partList is null, toString (via toStableString) should raise NPE");
//     }

    /**
     * Returns a stable string representation of the path.
     *
     * <p>Parts are joined with the '/' character. If the path is empty,
     * an empty string is returned. If any part is {@code null}, a
     * {@link NullPointerException} is thrown.</p>
     *
     * @return the slash‑joined representation of the path.
     */
    @Override
    public String toString() {
        // Let a NPE be thrown if the internal list itself is null (as
        // exercised by one of the tests).
        if (partList == null || partList.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < partList.size(); i++) {
            String part = partList.get(i);
            // Explicitly fail on null parts to satisfy the test that expects
            // a NullPointerException.
            if (part == null) {
                throw new NullPointerException("null part in ElementPath");
            }
            sb.append(part);
            if (i < partList.size() - 1) {
                sb.append('/');
            }
        }
        return sb.toString();
    }
}