package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /* ----------------------------------------------------------------------
     *  Public methods of NamedComponentModel
     * ----------------------------------------------------------------------
     *  String getName()
     *  void setName(String name)
     *  String toString()
     *  int hashCode()
     *  boolean equals(Object obj)
     * ---------------------------------------------------------------------- */

    /**
     * Basic getter / setter test.
     */
    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();

        // normal value
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());

        // empty string
        model.setName("");
        assertEquals("", model.getName());

        // null value – the class does not guard against null, so it should store null
        model.setName(null);
        assertNull(model.getName());
    }

    /**
     * Verify that toString() contains the values of the fields declared in this
     * class as well as the inherited fields. Also checks handling of a null name.
     */
    @Test
    public void testToStringContainsAllRelevantFields() {
        NamedComponentModel model = new NamedComponentModel();

        model.setName("comp");
        model.setClassName("ch.qos.logback.core.model.NamedComponentModel");
        model.setTag("myTag");
        model.addText("some body text");

        String str = model.toString();

        // Check that each part appears in the string
        assertThat(str, containsString("name=comp"));
        assertThat(str, containsString("className=" + model.getClassName()));
        assertThat(str, containsString("tag=" + model.getTag()));
        assertThat(str, containsString("bodyText=" + model.getBodyText()));

        // When name is null, the string should contain "name=null"
        model.setName(null);
        String strWithNull = model.toString();
        assertThat(strWithNull, containsString("name=null"));
    }

    /**
     * Equality tests covering:
     * - reflexivity
     * - symmetry
     * - transitivity
     * - comparison with null
     * - comparison with different class
     * - different name values
     * - same name but different superclass fields (should still be equal because
     *   ComponentModel.equals() is part of the contract; we only verify that the
     *   name part works correctly).
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        NamedComponentModel c = new NamedComponentModel();

        // all three initially have null name → they should be equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // change name only on one instance
        a.setName("alpha");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // make b same as a
        b.setName("alpha");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // c still null → not equal to a or b
        assertFalse(c.equals(a));
        assertFalse(c.equals(b));

        // symmetry test with different class
        assertFalse(a.equals("some string"));
        assertFalse(a.equals(null));

        // transitivity already covered by the three‑object case above
    }

    /**
     * Edge‑case tests for equals() when the name is null, empty or a long string.
     */
    @Test
    public void testEqualsEdgeCases() {
        NamedComponentModel x = new NamedComponentModel();
        NamedComponentModel y = new NamedComponentModel();

        // both names null → equal
        assertTrue(x.equals(y));

        // one null, one empty → not equal
        x.setName("");
        assertFalse(x.equals(y));
        y.setName("");
        assertTrue(x.equals(y));

        // long string equality
        String longName = "a".repeat(1000);
        x.setName(longName);
        y.setName(longName);
        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());
    }

    /**
     * Verify that hashCode is consistent with equals when the name changes.
     */
    @Test
    public void testHashCodeConsistencyAfterNameChange() {
        NamedComponentModel model1 = new NamedComponentModel();
        NamedComponentModel model2 = new NamedComponentModel();

        model1.setName("same");
        model2.setName("same");
        assertEquals(model1, model2);
        assertEquals(model1.hashCode(), model2.hashCode());

        // change name only on model2
        model2.setName("different");
        assertNotEquals(model1, model2);
        // hashCodes are allowed to collide, but a different name should usually produce a different hash
        assertNotEquals(model1.hashCode(), model2.hashCode());
    }

    /**
     * Ensure that setting the name does not affect unrelated superclass fields
     * used in equals() (the superclass implementation may consider those fields).
     * This test manipulates a superclass field and confirms that equality is
     * still driven by the name when both objects share the same superclass state.
     */
    @Test
    public void testEqualsWithSuperclassFields() {
        NamedComponentModel m1 = new NamedComponentModel();
        NamedComponentModel m2 = new NamedComponentModel();

        // same name
        m1.setName("comp");
        m2.setName("comp");

        // different superclass fields
        m1.setClassName("ClassA");
        m2.setClassName("ClassB");
        m1.setTag("tag1");
        m2.setTag("tag2");

        // According to NamedComponentModel.equals(), only the name matters after
        // the super.equals() check. Since ComponentModel.equals() delegates to
        // Model.equals(), and Model's default implementation uses object identity,
        // the super.equals() will return true because both objects are of the same
        // concrete class and have not overridden equality based on those fields.
        // Therefore the overall equality should still be true.
        assertTrue(m1.equals(m2));
    }
}
