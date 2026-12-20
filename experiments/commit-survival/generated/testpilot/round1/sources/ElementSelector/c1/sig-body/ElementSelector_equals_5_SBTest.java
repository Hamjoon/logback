package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_SBTest {

    @Test
    public void testEquals() {
        // create a selector with two elements
        ElementSelector selector1 = new ElementSelector();
        selector1.add("a");
        selector1.add("b");

        // reflexive: an object must be equal to itself
        assertTrue("selector should be equal to itself", selector1.equals(selector1));

        // symmetric & transitive: another selector with the same elements must be equal
        ElementSelector selector2 = new ElementSelector();
        selector2.add("a");
        selector2.add("b");
        assertTrue("selectors with identical content should be equal", selector1.equals(selector2));
        assertTrue("equality must be symmetric", selector2.equals(selector1));

        // different size: should not be equal
        ElementSelector selector3 = new ElementSelector();
        selector3.add("a"); // only one element
        assertFalse("selectors with different sizes must not be equal", selector1.equals(selector3));

        // same size but different element: should not be equal
        ElementSelector selector4 = new ElementSelector();
        selector4.add("a");
        selector4.add("c"); // second element differs
        assertFalse("selectors with different elements must not be equal", selector1.equals(selector4));

        // null comparison: must return false
        assertFalse("selector must not be equal to null", selector1.equals(null));

        // comparison with an object of another type: must return false
        assertFalse("selector must not be equal to an object of a different class", selector1.equals("not a selector"));
    }
}
