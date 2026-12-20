// Use this package and copy the imports your test needs.
package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_STest {

    @Test
    public void testGetTailMatchLength() {
        // 1. Full tail match: selector "a/b/c" matches the last three elements of the path.
        ElementSelector selector1 = new ElementSelector("a/b/c");
        ElementPath path1 = new ElementPath();
        path1.addElement("x");
        path1.addElement("a");
        path1.addElement("b");
        path1.addElement("c");
        assertEquals("Full tail match should be 3", 3, selector1.getTailMatchLength(path1));

        // 2. No match at all: selector "a/b" does not match any tail of the path.
        ElementSelector selector2 = new ElementSelector("a/b");
        ElementPath path2 = new ElementPath();
        path2.addElement("c");
        path2.addElement("d");
        assertEquals("No tail match should be 0", 0, selector2.getTailMatchLength(path2));

        // 3. Selector longer than path but tail matches: selector "a/b/c" vs path "b/c".
        ElementSelector selector3 = new ElementSelector("a/b/c");
        ElementPath path3 = new ElementPath();
        path3.addElement("b");
        path3.addElement("c");
        assertEquals("Tail match of length 2 expected", 2, selector3.getTailMatchLength(path3));

        // 4. Partial mismatch at the last element: selector "a/b/c" vs path "a/b/d".
        ElementSelector selector4 = new ElementSelector("a/b/c");
        ElementPath path4 = new ElementPath();
        path4.addElement("a");
        path4.addElement("b");
        path4.addElement("d");
        assertEquals("Mismatching last element should yield 0", 0, selector4.getTailMatchLength(path4));
    }
}
