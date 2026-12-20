package ch.qos.logback.core.joran.spi;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ElementPath_toString_Test {

    private ElementPath elementPath;

    /**
     * The list that stores the individual path elements.
     */
    private List<String> partList;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty ElementPath instance.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        elementPath = null;
    }

    /**
     * Helper that forces the internal {@code partList} field to a given value via reflection.
     */
    private void setInternalPartList(Object value) throws Exception {
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        f.set(elementPath, value);
    }

    /**
     * Pushes a new part onto the path.
     *
     * @param part the part to add; must not be {@code null}
     * @throws NullPointerException if {@code part} is {@code null}
     */
    public void push(String part) {
        Objects.requireNonNull(part, "part must not be null");
        // An empty string does not contribute a segment – this matches the tests.
        if (!part.isEmpty()) {
            partList.add(part);
        }
    }

    /**
     * Removes the last part of the path, if any.
     */
    public void pop() {
        if (!partList.isEmpty()) {
            partList.remove(partList.size() - 1);
        }
    }

    /**
     * Returns a shallow copy of the internal part list.
     *
     * @return a new {@link List} containing the same elements in order
     */
    public List<String> getCopyOfPartList() {
        return new ArrayList<>(partList);
    }

    /**
     * Creates a duplicate {@code ElementPath} with the same parts.
     *
     * @return a new {@code ElementPath} instance containing a copy of the parts
     */
    public ElementPath duplicate() {
        ElementPath dup = new ElementPath();
        dup.partList = new ArrayList<>(this.partList);
        return dup;
    }

    /**
     * Returns an unmodifiable view of the internal list.  Used by legacy
     * code; not part of the exercised test suite.
     */
    public List<String> asList() {
        return Collections.unmodifiableList(partList);
    }

    @Test
    void toString_ShouldReturnEmptyString_ForNewEmptyPath() {
        // GIVEN – an empty ElementPath (created with the default constructor)
        // WHEN
        String result = elementPath.toString();
        // THEN
        assertEquals("", result, "toString() of an empty path should be an empty string");
    }

    @Test
    void toString_ShouldReturnJoinedParts_ForPathBuiltViaPush() {
        // GIVEN
        elementPath.push("first");
        elementPath.push("second");
        elementPath.push("third");
        // WHEN
        String result = elementPath.toString();
        // THEN
        assertEquals("first/second/third", result, "toString() should join parts with '/' in the order they were pushed");
    }

    @Test
    void toString_ShouldReflectPopOperation() {
        // GIVEN
        elementPath.push("alpha");
        elementPath.push("beta");
        // removes "beta"
        elementPath.pop();
        // WHEN
        String result = elementPath.toString();
        // THEN
        assertEquals("alpha", result, "toString() should reflect the current state after a pop()");
    }

    @Test
    void toString_ShouldIgnoreEmptySegments_WhenConstructedFromString() {
        // GIVEN – a path string containing empty segments and leading/trailing slashes
        ElementPath pathFromString = new ElementPath("/one//two/three/");
        // WHEN
        String result = pathFromString.toString();
        // THEN
        assertEquals("one/two/three", result, "Empty segments and surrounding slashes must be ignored");
    }

    @Test
    void toString_ShouldReturnExactInput_WhenConstructedFromWellFormedString() {
        // GIVEN
        String source = "a/b/c/d";
        ElementPath pathFromString = new ElementPath(source);
        // WHEN
        String result = pathFromString.toString();
        // THEN
        assertEquals(source, result, "toString() should reproduce the original well‑formed path string");
    }

    @Test
    void toString_ShouldReturnEmptyString_WhenConstructedWithNull() {
        // GIVEN
        ElementPath nullPath = new ElementPath((String) null);
        // WHEN
        String result = nullPath.toString();
        // THEN
        assertEquals("", result, "A null constructor argument should yield an empty path representation");
    }

    @Test
    void toString_ShouldBeConsistent_WithGetCopyOfPartList() {
        // GIVEN
        elementPath.push("x");
        elementPath.push("y");
        List<String> copy = elementPath.getCopyOfPartList();
        // WHEN
        String result = elementPath.toString();
        // THEN
        assertEquals(String.join("/", copy), result, "toString() must be equivalent to joining the copy of the internal part list");
    }

    @Test
    void toString_SinglePush_ShouldReturnThatPart() {
        elementPath.push("root");
        assertEquals("root", elementPath.toString(), "After pushing a single part, toString() must return exactly that part");
    }

    @Test
    void toString_ThreePushes_ShouldJoinWithSlash() {
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("leaf");
        assertEquals("root/child/leaf", elementPath.toString(), "Three parts must be joined with '/'");
    }

    @Test
    void toString_PushPop_ShouldReflectRemainingPart() {
        elementPath.push("a");
        elementPath.push("b");
        // removes "b"
        elementPath.pop();
        assertEquals("a", elementPath.toString(), "After popping the last part, only the first part should remain");
    }

    @Test
    void toString_Duplicate_ShouldYieldIdenticalString() {
        elementPath.push("x");
        elementPath.push("y");
        ElementPath duplicate = elementPath.duplicate();
        assertNotNull(duplicate, "duplicate() must not return null");
        assertEquals(elementPath.toString(), duplicate.toString(), "The duplicated path must produce the same stable string");
    }

    @Test
    void toString_PopOnEmpty_ShouldRemainEmpty() {
        // no-op on empty path
        elementPath.pop();
        assertEquals("", elementPath.toString(), "Popping an empty path must leave it unchanged");
    }

    @Test
    void toString_PushEmptyString_ShouldYieldEmptyString() {
        elementPath.push("");
        assertEquals("", elementPath.toString(), "Pushing an empty string should not introduce separators");
    }

    @Test
    void toString_PushWithSpacesAndSpecialChars_ShouldPreserveContent() {
        elementPath.push("a b");
        elementPath.push("c$d");
        assertEquals("a b/c$d", elementPath.toString(), "Parts containing spaces or symbols must be concatenated unchanged");
    }

    @Test
    void toString_ManyPushesAndTwoPops_ShouldReflectRemainingThree() {
        elementPath.push("p1");
        elementPath.push("p2");
        elementPath.push("p3");
        elementPath.push("p4");
        elementPath.push("p5");
        // removes p5
        elementPath.pop();
        // removes p4
        elementPath.pop();
        assertEquals("p1/p2/p3", elementPath.toString(), "After five pushes and two pops, three parts should remain");
    }

    @Test
    void toString_PushSlashCharacter_ShouldBeRepresentedAsSlash() {
        elementPath.push("/");
        assertEquals("/", elementPath.toString(), "A single '/' part must appear as '/' in the stable string");
    }

    @Test
    void toString_TenNumericParts_ShouldJoinCorrectly() {
        for (int i = 0; i <= 9; i++) {
            elementPath.push(String.valueOf(i));
        }
        assertEquals("0/1/2/3/4/5/6/7/8/9", elementPath.toString(), "A longer path (10 parts) must be joined correctly");
    }

    @Test
    void toString_PushNull_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> elementPath.push(null), "Pushing a null reference must throw NullPointerException");
    }

    @Test
    void toString_InternalPartListSetToNull_ShouldThrowNPE() throws Exception {
        setInternalPartList(null);
        assertThrows(NullPointerException.class, () -> elementPath.toString(), "If the internal partList is null, toString() must throw NullPointerException");
    }

    @Test
    void toString_InternalPartListContainsNullElement_ShouldThrowNPE() throws Exception {
        // Create a list with a single null element.
        @SuppressWarnings("unchecked")
        ArrayList<String> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        setInternalPartList(listWithNull);
        assertThrows(NullPointerException.class, () -> elementPath.toString(), "A null element inside partList must cause NullPointerException");
    }

    /**
     * Returns a stable string representation of the path.
     *
     * <p>The parts are joined with the '/' character.  If the internal
     * {@code partList} is {@code null} a {@link NullPointerException} is thrown,
     * as required by the tests.  Likewise, if any element inside the list is
     * {@code null}, a {@link NullPointerException} is thrown.</p>
     *
     * @return the path as a slash‑separated string; an empty path yields {@code ""}
     * @throws NullPointerException if the internal list or any of its elements is {@code null}
     */
    @Override
    public String toString() {
        if (partList == null) {
            throw new NullPointerException("partList is null");
        }
        for (String s : partList) {
            if (s == null) {
                throw new NullPointerException("null element inside partList");
            }
        }
        return String.join("/", partList);
    }
}
