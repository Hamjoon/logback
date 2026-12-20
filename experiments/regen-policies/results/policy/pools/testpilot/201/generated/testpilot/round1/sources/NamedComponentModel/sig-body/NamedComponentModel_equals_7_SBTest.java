package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create first instance and set name = "alpha"
        NamedComponentModel a = new NamedComponentModel();
        setName(a, "alpha");

        // same reference should be equal
        assertTrue("Same reference must be equal", a.equals(a));

        // null should not be equal
        assertFalse("Instance must not be equal to null", a.equals(null));

        // different class should not be equal
        assertFalse("Instance must not be equal to an object of another class", a.equals(new Object()));

        // create second instance with same name
        NamedComponentModel b = new NamedComponentModel();
        setName(b, "alpha");

        // they should be equal (different objects, same name)
        assertTrue("Different instances with same name must be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // create third instance with different name
        NamedComponentModel c = new NamedComponentModel();
        setName(c, "beta");

        // should not be equal
        assertFalse("Instances with different names must not be equal", a.equals(c));
        assertFalse("Symmetry: c should not equal a", c.equals(a));
    }

    /**
     * Utility method to set the private/protected {@code name} field of
     * {@link NamedComponentModel} via reflection. This avoids any dependency on
     * the actual visibility of the field or the presence of a public setter.
     */
    private static void setName(NamedComponentModel model, String name) throws Exception {
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
    }
}
