package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_SBTest {

    @Test
    public void testEquals() {
        // ---- equal selectors (same elements, same order) ----
        ElementSelector s1 = new ElementSelector();
        s1.add("a");
        s1.add("b");
        s1.add("c");

        ElementSelector s2 = new ElementSelector();
        s2.add("a");
        s2.add("b");
        s2.add("c");

        assertTrue("Selectors with identical element sequences must be equal", s1.equals(s2));
        assertTrue("Equality must be symmetric", s2.equals(s1));
        assertTrue("Selector must be equal to itself (reflexive)", s1.equals(s1));

        // ---- not equal to null ----
        assertFalse("Selector must not be equal to null", s1.equals(null));

        // ---- not equal to an object of a different type ----
        assertFalse("Selector must not be equal to an object of another class", s1.equals("some string"));

        // ---- different size ----
        ElementSelector s3 = new ElementSelector();
        s3.add("a");
        s3.add("b");
        assertFalse("Selectors with different sizes must not be equal", s1.equals(s3));

        // ---- same size but different element ----
        ElementSelector s4 = new ElementSelector();
        s4.add("a");
        s4.add("x");
        s4.add("c");
        assertFalse("Selectors with same size but different elements must not be equal", s1.equals(s4));

        // ---- symmetry for false case ----
        assertFalse("Symmetry: s3 must not equal s1", s3.equals(s1));
    }
}
