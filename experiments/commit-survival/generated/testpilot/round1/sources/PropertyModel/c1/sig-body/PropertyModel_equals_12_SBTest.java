package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#equals(Object)}.
 * The test covers the contract requirements:
 * <ul>
 *   <li>reflexivity</li>
 *   <li>symmetry with another instance having identical state</li>
 *   <li>inequality when any significant field differs</li>
 *   <li>inequality with {@code null} and with an object of another type</li>
 * </ul>
 */
public class PropertyModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // create two identical PropertyModel instances
        PropertyModel p1 = new PropertyModel();
        p1.setFile("config.xml");
        p1.setResource("classpath:myresource");
        p1.setScopeStr("context");
        p1.setValue("someValue");

        PropertyModel p2 = new PropertyModel();
        p2.setFile("config.xml");
        p2.setResource("classpath:myresource");
        p2.setScopeStr("context");
        p2.setValue("someValue");

        // reflexivity
        assertTrue(p1.equals(p1));

        // symmetry & equality with identical state
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // inequality when a single field differs – file
        p2.setFile("other.xml");
        assertFalse(p1.equals(p2));
        // restore and change another field – resource
        p2.setFile("config.xml");
        p2.setResource("classpath:otherresource");
        assertFalse(p1.equals(p2));
        // restore and change another field – scopeStr
        p2.setResource("classpath:myresource");
        p2.setScopeStr("different");
        assertFalse(p1.equals(p2));
        // restore and change another field – value
        p2.setScopeStr("context");
        p2.setValue("differentValue");
        assertFalse(p1.equals(p2));

        // inequality with null
        assertFalse(p1.equals(null));

        // inequality with an object of a different class
        assertFalse(p1.equals("a string"));
    }
}
