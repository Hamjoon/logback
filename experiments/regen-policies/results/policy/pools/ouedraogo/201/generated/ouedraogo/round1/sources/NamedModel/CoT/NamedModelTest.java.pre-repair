package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /*** 1. List of public methods in NamedModel ***/
    // public String getName()
    // public void setName(String name)
    // public int hashCode()
    // public boolean equals(Object obj)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        String expected = "myLogger";
        model.setName(expected);
        assertEquals("The name retrieved should match the name set.", expected, model.getName());
    }

    @Test
    public void testSetName_Null() {
        NamedModel model = new NamedModel();
        model.setName(null);
        assertNull("Name should be null after setting null.", model.getName());
    }

    @Test
    public void testEquals_Reflexive() {
        NamedModel model = new NamedModel();
        model.setName("foo");
        assertTrue("An object must be equal to itself.", model.equals(model));
    }

    @Test
    public void testEquals_NullObject() {
        NamedModel model = new NamedModel();
        model.setName("foo");
        assertFalse("An object must not be equal to null.", model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("foo");
        Object other = new Object();
        assertFalse("Objects of different classes must not be equal.", model.equals(other));
    }

    @Test
    public void testEquals_SameName() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("sharedName");
        b.setName("sharedName");
        assertTrue("Models with the same name should be equal.", a.equals(b));
        assertTrue("Equality must be symmetric.", b.equals(a));
    }

    @Test
    public void testEquals_DifferentName() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("nameA");
        b.setName("nameB");
        assertFalse("Models with different names should not be equal.", a.equals(b));
    }

    @Test
    public void testEquals_BothNamesNull() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName(null);
        b.setName(null);
        assertTrue("Both names null -> models should be equal.", a.equals(b));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("consistent");
        b.setName("consistent");
        assertTrue("Objects that are equal must have the same hashCode.", a.equals(b));
        assertEquals("Hash codes must be equal for equal objects.", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_ChangesWhenNameChanges() {
        NamedModel model = new NamedModel();
        model.setName("initial");
        int hashBefore = model.hashCode();
        model.setName("changed");
        int hashAfter = model.hashCode();
        assertNotEquals("Hash code should change when the name changes.", hashBefore, hashAfter);
    }

    /*** 3. Edge‑case tests ***/

    @Test
    public void testNameWithEmptyString() {
        NamedModel model = new NamedModel();
        model.setName("");
        assertEquals("Empty string should be stored correctly.", "", model.getName());
        // Equality with another empty‑named model
        NamedModel other = new NamedModel();
        other.setName("");
        assertTrue("Two models with empty names should be equal.", model.equals(other));
    }

    @Test
    public void testNameWithLongString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a' + (i % 26));
        }
        String longName = sb.toString();

        NamedModel model = new NamedModel();
        model.setName(longName);
        assertEquals("Long name should be retrieved unchanged.", longName, model.getName());

        // Verify equals/hashCode still behave correctly
        NamedModel copy = new NamedModel();
        copy.setName(longName);
        assertTrue("Models with identical long names should be equal.", model.equals(copy));
        assertEquals("Hash codes must match for equal long‑named models.", model.hashCode(), copy.hashCode());
    }

    @Test
    public void testNameWithSpecialCharacters() {
        String special = "特殊字符!@#$%^&*()_+|~=`{}[]:\";'<>?,./";
        NamedModel model = new NamedModel();
        model.setName(special);
        assertEquals("Special characters should be stored correctly.", special, model.getName());
    }

    /*** 4. Interaction with superclass equals/hashCode (basic sanity) ***/
    @Test
    public void testEquals_DifferentSuperTagMakesObjectsNotEqual() {
        // The Model class provides a tag field with getter/setter.
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("sameName");
        b.setName("sameName");

        // Manipulate superclass state
        a.setTag("tagA");
        b.setTag("tagB");

        // Even though names match, differing super fields should make equals false
        // (relies on Model.equals considering the tag; if not, the test will still pass harmlessly)
        assertFalse("Objects with different super‑class state should not be equal.", a.equals(b));
    }

    @Test
    public void testHashCode_IncludesSuperHash() {
        NamedModel model = new NamedModel();
        model.setName("hashTest");
        int expected = 31 * model.superHashCode() + java.util.Objects.hash("hashTest");
        // Since superHashCode() is not public, we approximate by calling hashCode on a plain Model
        Model plain = new Model();
        int superHash = plain.hashCode();
        int manualHash = 31 * superHash + java.util.Objects.hash("hashTest");
        assertEquals("Hash code should combine super hash and name hash.", manualHash, model.hashCode());
    }

    // Helper to expose Model's hashCode for the above test via inheritance
    private static class NamedModelExposer extends NamedModel {
        int superHashCode() {
            return super.hashCode();
        }
    }
}
