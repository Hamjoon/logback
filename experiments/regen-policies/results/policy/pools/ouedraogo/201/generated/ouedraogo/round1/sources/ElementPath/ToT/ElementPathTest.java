package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementPath}.
 *
 * Covers:
 * <ul>
 *   <li>All constructors (default, List‑based, String‑based)</li>
 *   <li>duplicate()</li>
 *   <li>equals(Object) – reflexive, symmetric, transitive, null, different type, case‑insensitivity</li>
 *   <li>push / pop / peekLast / get / size</li>
 *   <li>getCopyOfPartList – defensive copy</li>
 *   <li>toStableString / toString</li>
 * </ul>
 *
 * No external mocking frameworks are used; only the public API of {@link ElementPath}
 * and standard JDK classes are exercised.
 */
public class ElementPathTest {

    /* ---------- Constructors ---------- */

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertThat(p.size(), is(0));
        assertThat(p.getCopyOfPartList(), is(empty()));
    }

    @Test
    public void listConstructorCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath p = new ElementPath(src);
        assertThat(p.size(), is(3));
        assertThat(p.getCopyOfPartList(), contains("a", "b", "c"));

        // ensure defensive copy – modifying src does not affect the path
        ((ArrayList<String>) src).add("d");
        assertThat(p.size(), is(3));
    }

    @Test
    public void stringConstructorParsesTypicalPath() {
        ElementPath p = new ElementPath("root/child/grand");
        assertThat(p.size(), is(3));
        assertThat(p.getCopyOfPartList(), contains("root", "child", "grand"));
    }

    @Test
    public void stringConstructorHandlesLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/root/child/");
        assertThat(p.size(), is(2));
        assertThat(p.getCopyOfPartList(), contains("root", "child"));
    }

    @Test
    public void stringConstructorIgnoresEmptySegments() {
        ElementPath p = new ElementPath("///a//b///c//");
        assertThat(p.size(), is(3));
        assertThat(p.getCopyOfPartList(), contains("a", "b", "c"));
    }

    @Test
    public void stringConstructorWithNullReturnsEmptyPath() {
        ElementPath p = new ElementPath((String) null);
        assertThat(p.size(), is(0));
    }

    @Test
    public void stringConstructorWithEmptyStringReturnsEmptyPath() {
        ElementPath p = new ElementPath("");
        assertThat(p.size(), is(0));
    }

    /* ---------- duplicate() ---------- */

    @Test
    public void duplicateCreatesEqualButIndependentInstance() {
        ElementPath original = new ElementPath("x/y");
        ElementPath copy = original.duplicate();

        // equality check
        assertThat(copy, is(equalTo(original)));
        assertThat(copy == original, is(false));

        // modify copy, original must stay unchanged
        copy.push("z");
        assertThat(copy.size(), is(3));
        assertThat(original.size(), is(2));
        assertThat(original.getCopyOfPartList(), not(contains("z")));
    }

    /* ---------- equals(Object) ---------- */

    @Test
    public void equalsIsReflexive() {
        ElementPath p = new ElementPath("a/b");
        assertTrue(p.equals(p));
    }

    @Test
    public void equalsIsSymmetricAndCaseInsensitive() {
        ElementPath p1 = new ElementPath("A/B");
        ElementPath p2 = new ElementPath("a/b");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void equalsReturnsFalseWhenSizesDiffer() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void equalsReturnsFalseWhenAnySegmentDiffers() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void equalsHandlesNullAndDifferentTypesGracefully() {
        ElementPath p = new ElementPath("a");
        assertFalse(p.equals(null));
        assertFalse(p.equals("a"));
    }

    /* ---------- getCopyOfPartList ---------- */

    @Test
    public void getCopyOfPartListIsDefensive() {
        ElementPath p = new ElementPath("x/y");
        List<String> copy = p.getCopyOfPartList();
        assertThat(copy, contains("x", "y"));

        // mutate the returned list
        copy.add("z");
        // internal state must remain unchanged
        assertThat(p.size(), is(2));
        assertThat(p.getCopyOfPartList(), not(contains("z")));
    }

    /* ---------- push / pop / peekLast / get / size ---------- */

    @Test
    public void pushAddsElementAndSizeReflectsIt() {
        ElementPath p = new ElementPath();
        p.push("first");
        assertThat(p.size(), is(1));
        assertThat(p.get(0), is("first"));
    }

    @Test
    public void popRemovesLastElementWhenNotEmpty() {
        ElementPath p = new ElementPath("a/b/c");
        assertThat(p.peekLast(), is("c"));
        p.pop();
        assertThat(p.size(), is(2));
        assertThat(p.peekLast(), is("b"));
    }

    @Test
    public void popOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertThat(p.size(), is(0));
    }

    @Test
    public void peekLastReturnsLastElementOrNullIfEmpty() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());

        p.push("only");
        assertThat(p.peekLast(), is("only"));
    }

    @Test
    public void getRetrievesCorrectElementByIndex() {
        ElementPath p = new ElementPath("alpha/beta/gamma");
        assertThat(p.get(0), is("alpha"));
        assertThat(p.get(1), is("beta"));
        assertThat(p.get(2), is("gamma"));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getThrowsWhenIndexOutOfRange() {
        ElementPath p = new ElementPath("a");
        p.get(5); // should raise
    }

    /* ---------- toStableString / toString ---------- */

    @Test
    public void toStableStringFormatsPartsWithBrackets() {
        ElementPath p = new ElementPath("one/two");
        assertThat(p.toStableString(), is("[one][two]"));
    }

    @Test
    public void toStringDelegatesToToStableString() {
        ElementPath p = new ElementPath("x/y/z");
        assertThat(p.toString(), is(p.toStableString()));
    }

    @Test
    public void toStableStringOnEmptyPathReturnsEmptyString() {
        ElementPath p = new ElementPath();
        assertThat(p.toStableString(), is(""));
        assertThat(p.toString(), is(""));
    }
}
