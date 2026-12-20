package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /* -----------------------------------------------------------
     *  Public methods of NamedComponentModel (extracted)
     * -----------------------------------------------------------
     * String getName()
     * void setName(String name)
     * String toString()
     * int hashCode()
     * boolean equals(Object obj)
     * ----------------------------------------------------------- */

    /**
     * Basic test for getter and setter of the {@code name} property.
     */
    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myComponent");
        assertEquals("Getter should return the value set by setter", "myComponent", model.getName());

        model.setName(null);
        assertNull("Getter should return null after setting null", model.getName());
    }

    /**
     * Verify that {@code toString()} contains all relevant fields, including
     * those inherited from {@link ComponentModel}.
     */
    @Test
    public void testToStringIncludesAllFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("testName");
        model.setClassName("com.example.TestClass");
        model.setTag("testTag");
        model.addText("some body text");

        String s = model.toString();

        assertThat(s, allOf(
                containsString("name=testName"),
                containsString("className=com.example.TestClass"),
                containsString("tag=testTag"),
                containsString("bodyText=some body text")
        ));
    }

    /**
     * {@code toString()} should gracefully handle a null {@code name}.
     */
    @Test
    public void testToStringWithNullName() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName(null);
        model.setClassName("Cls");
        model.setTag("Tag");
        model.addText("Body");

        String s = model.toString();
        assertThat(s, containsString("name=null"));
    }

    /**
     * Reflexive equality – an object must be equal to itself.
     */
    @Test
    public void testEqualsReflexive() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("same");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    /**
     * Equality with another instance that has identical state (including
     * inherited fields).
     */
    @Test
    public void testEqualsIdenticalState() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("id");
        a.setClassName("Cls");
        a.setTag("Tag");
        a.addText("Body");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("id");
        b.setClassName("Cls");
        b.setTag("Tag");
        b.addText("Body");

        assertTrue("Objects with identical state should be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));
    }

    /**
     * Equality must return false when the other object is null.
     */
    @Test
    public void testEqualsNull() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("something");
        assertFalse("Equality with null must be false", model.equals(null));
    }

    /**
     * Equality must return false when the other object is of a different class.
     */
    @Test
    public void testEqualsDifferentClass() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("name");
        ComponentModel other = new ComponentModel(); // different concrete class
        other.setClassName("Cls");
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    /**
     * Objects with different {@code name} values must not be equal,
     * even if other fields match.
     */
    @Test
    public void testEqualsDifferentName() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("first");
        a.setClassName("Cls");
        a.setTag("Tag");
        a.addText("Body");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("second"); // different name
        b.setClassName("Cls");
        b.setTag("Tag");
        b.addText("Body");

        assertFalse("Objects with different names should not be equal", a.equals(b));
    }

    /**
     * Equality when both {@code name}s are {@code null}.
     */
    @Test
    public void testEqualsBothNamesNull() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName(null);
        NamedComponentModel b = new NamedComponentModel();
        b.setName(null);
        assertTrue("Both names null should be considered equal (super fields are also equal)", a.equals(b));
    }

    /**
     * Verify that {@code hashCode()} is consistent with {@code equals()}.
     * Equal objects must have the same hash code.
     */
    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("hashTest");
        a.setClassName("Cls");
        a.setTag("Tag");
        a.addText("Body");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("hashTest");
        b.setClassName("Cls");
        b.setTag("Tag");
        b.addText("Body");

        assertTrue("Objects are equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    /**
     * Verify that {@code hashCode()} does not change when the mutable state
     * (name) changes – this is the expected behaviour for the current
     * implementation (hash is recomputed each call). The test simply ensures
     * that calling hashCode() after a mutation yields a value that matches the
     * new state.
     */
    @Test
    public void testHashCodeAfterNameChange() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("first");
        int hash1 = model.hashCode();

        model.setName("second");
        int hash2 = model.hashCode();

        assertNotEquals("Hash code should reflect the new name value", hash1, hash2);
    }

    /**
     * Edge case: very long name string.
     */
    @Test
    public void testLongName() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();

        NamedComponentModel model = new NamedComponentModel();
        model.setName(longName);
        assertEquals("Getter should return the long name unchanged", longName, model.getName());
        assertThat(model.toString(), containsString(longName));
    }

    /**
     * Edge case: name containing special characters and whitespace.
     */
    @Test
    public void testNameWithSpecialCharacters() {
        String special = " \t\n\r!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        NamedComponentModel model = new NamedComponentModel();
        model.setName(special);
        assertEquals("Getter should preserve special characters", special, model.getName());
        assertThat(model.toString(), containsString(special));
    }
}
