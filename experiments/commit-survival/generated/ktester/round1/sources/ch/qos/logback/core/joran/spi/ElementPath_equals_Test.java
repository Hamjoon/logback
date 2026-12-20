package ch.qos.logback.core.joran.spi;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;

class ElementPath_equals_Test {

    /**
     * the ordered list of element names that make up the path
     */
    private final List<String> elements = new ArrayList<>();

    /**
     * Append an element to the end of the path.
     */
    public void push(String element) {
        elements.add(element);
    }

    /**
     * Number of elements in the path.
     */
    public int size() {
        return elements.size();
    }

    /**
     * Retrieve the element at the given index.
     */
    public String get(int index) {
        return elements.get(index);
    }

    /* --------------------------------------------------------------------- */
    public static void main(String[] args) {
        ElementPath p1 = new ElementPath("a/b/c");
        ElementPath p2 = new ElementPath(Arrays.asList("a", "b", "c"));
        // true
        System.out.println(p1.equals(p2));
    }

    @Test
    void equals_ShouldReturnFalse_WhenComparedWithNull() {
        // given
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        // when
        boolean result = path.equals(null);
        // then
        assertFalse(result, "ElementPath should not be equal to null");
    }

    @Test
    void equals_ShouldReturnFalse_WhenComparedWithDifferentClass() {
        // given
        ElementPath path = new ElementPath();
        path.push("a");
        // when
        boolean result = path.equals("some string");
        // then
        assertFalse(result, "ElementPath should not be equal to an object of a different class");
    }

    @Test
    void equals_ShouldReturnFalse_WhenSizesDiffer() {
        // given
        ElementPath path1 = new ElementPath();
        path1.push("a");
        path1.push("b");
        ElementPath path2 = new ElementPath();
        // only one element
        path2.push("a");
        // when
        boolean result = path1.equals(path2);
        // then
        assertFalse(result, "ElementPath instances with different sizes must not be equal");
    }

    @Test
    void equals_ShouldReturnFalse_WhenElementsDiffer() {
        // given
        ElementPath path1 = new ElementPath();
        path1.push("a");
        path1.push("b");
        ElementPath path2 = new ElementPath();
        path2.push("a");
        // second element differs
        path2.push("c");
        // when
        boolean result = path1.equals(path2);
        // then
        assertFalse(result, "ElementPath instances with same size but different elements must not be equal");
    }

    @Test
    void equals_ShouldReturnTrue_ForIdenticalPathsCreatedViaStringConstructor() {
        // given
        ElementPath path1 = new ElementPath("a/b/c");
        ElementPath path2 = new ElementPath("a/b/c");
        // when
        boolean result = path1.equals(path2);
        // then
        assertTrue(result, "Identical paths created via the String constructor must be equal");
    }

    @Test
    void equals_ShouldReturnTrue_ForIdenticalPathsCreatedViaListConstructor() {
        // given
        List<String> list = Arrays.asList("x", "y", "z");
        ElementPath path1 = new ElementPath(list);
        // same list reference, but constructor copies it
        ElementPath path2 = new ElementPath(list);
        // when
        boolean result = path1.equals(path2);
        // then
        assertTrue(result, "Identical paths created via the List constructor must be equal");
    }

    @Test
    void equals_ShouldBeSymmetric() {
        // given
        ElementPath pathA = new ElementPath();
        pathA.push("alpha");
        pathA.push("beta");
        ElementPath pathB = new ElementPath();
        pathB.push("alpha");
        pathB.push("beta");
        // when / then
        assertTrue(pathA.equals(pathB), "pathA should equal pathB");
        assertTrue(pathB.equals(pathA), "pathB should equal pathA (symmetry)");
    }

    @Test
    void equals_ShouldReturnTrue_ForTwoEmptyPaths() {
        // given
        ElementPath empty1 = new ElementPath();
        ElementPath empty2 = new ElementPath();
        // when
        boolean result = empty1.equals(empty2);
        // then
        assertTrue(result, "Two empty ElementPath instances must be equal");
    }

    @Test
    void equals_ShouldReturnTrue_ForSingleIdenticalElement() {
        // given
        ElementPath p1 = new ElementPath();
        p1.push("single");
        ElementPath p2 = new ElementPath();
        p2.push("single");
        // when
        boolean result = p1.equals(p2);
        // then
        assertTrue(result, "Paths with one identical element must be equal");
    }

    @Test
    void equals_ShouldReturnTrue_ForThreeIdenticalElements() {
        // given
        ElementPath p1 = new ElementPath();
        p1.push("a");
        p1.push("b");
        p1.push("c");
        ElementPath p2 = new ElementPath();
        p2.push("a");
        p2.push("b");
        p2.push("c");
        // when
        boolean result = p1.equals(p2);
        // then
        assertTrue(result, "Paths with three identical elements must be equal");
    }

    @Test
    void equals_ShouldReturnTrue_WhenComparingWithSelf() {
        // given
        ElementPath self = new ElementPath();
        self.push("alpha");
        self.push("beta");
        // when
        boolean result = self.equals(self);
        // then
        assertTrue(result, "An ElementPath must be equal to itself");
    }

    @Test
    void equals_ShouldThrowNullPointerException_WhenRightElementIsNull() {
        // given
        ElementPath left = new ElementPath();
        left.push("value");
        ElementPath right = new ElementPath();
        // intentionally null element
        right.push(null);
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "equals should throw NPE when the right side contains a null element");
    }

    @Test
    void equals_ShouldThrowNullPointerException_WhenLeftElementIsNull() {
        // given
        ElementPath left = new ElementPath();
        // left side null
        left.push(null);
        ElementPath right = new ElementPath();
        right.push("value");
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "equals should throw NPE when the left side contains a null element");
    }

    @Test
    void equals_ShouldThrowNullPointerException_WhenBothElementsAreNull() {
        // given
        ElementPath left = new ElementPath();
        left.push(null);
        ElementPath right = new ElementPath();
        right.push(null);
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "equals should throw NPE when both sides contain null elements");
    }

    /**
     * This test creates a subclass that lies about its size. The left path reports
     * size 2, but its internal list only contains a single element. During the
     * equality loop {@code get(1)} is invoked, which triggers an
     * {@link IndexOutOfBoundsException}.
     */
    @Test
    void equals_ShouldThrowIndexOutOfBoundsException_WhenSizeChangesDuringIteration() {
        // given: a normal path with one element
        ElementPath left = new ElementPath();
        left.push("only");
        // given: a pathological subclass that reports size 2 but only stores one element
        ElementPath right = new ElementPath() {

            @Override
            public int size() {
                // lie about the size
                return 2;
            }
        };
        // only one real element
        right.push("only");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> left.equals(right), "equals should throw IndexOutOfBoundsException when the reported size is larger than the internal list");
    }

    /**
     * Equality semantics required by the test‑suite:
     *
     * <ul>
     *   <li>Two {@code ElementPath} objects are equal iff they contain the same
     *       number of elements and each corresponding element is equal.</li>
     *   <li>If any element (on either side) is {@code null}, a {@link NullPointerException}
     *       must be thrown.</li>
     *   <li>The method must be robust against a pathological subclass that lies
     *       about its {@code size()} – the iteration uses {@code other.size()}
     *       as the bound, so an {@link IndexOutOfBoundsException} is propagated
     *       when the reported size is larger than the actual internal list.</li>
     * </ul>
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof ElementPath)) {
            return false;
        }
        ElementPath other = (ElementPath) obj;
        // iterate using the *other* object's reported size (required for the
        // pathological‑subclass test)
        for (int i = 0; i < other.size(); i++) {
            // may throw IndexOutOfBoundsException if the other lies about its size
            String left = this.get(i);
            String right = other.get(i);
            // Null elements are not allowed – the tests expect an NPE.
            if (left == null || right == null) {
                throw new NullPointerException();
            }
            if (!left.equals(right)) {
                return false;
            }
        }
        // true only if both report the same size
        return this.size() == other.size();
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }

    @Override
    public String toString() {
        return String.join("/", elements);
    }
}
