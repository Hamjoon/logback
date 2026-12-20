package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    @Test
    public void testEquals() {
        // same instance
        ElementPath pathA = new ElementPath();
        pathA.addElement("root");
        pathA.addElement("child");
        assertTrue("An object must be equal to itself", pathA.equals(pathA));

        // different instance, same content
        ElementPath pathB = new ElementPath();
        pathB.addElement("root");
        pathB.addElement("child");
        assertTrue("Different instances with identical element sequences must be equal", pathA.equals(pathB));
        assertTrue("Equality must be symmetric", pathB.equals(pathA));

        // different content
        ElementPath pathC = new ElementPath();
        pathC.addElement("root");
        pathC.addElement("differentChild");
        assertFalse("Paths with different elements must not be equal", pathA.equals(pathC));

        // different length
        ElementPath pathD = new ElementPath();
        pathD.addElement("root");
        assertFalse("Paths with different lengths must not be equal", pathA.equals(pathD));

        // null comparison
        assertFalse("Path must not be equal to null", pathA.equals(null));

        // comparison with unrelated type
        assertFalse("Path must not be equal to an object of another class", pathA.equals("some string"));
    }
}
