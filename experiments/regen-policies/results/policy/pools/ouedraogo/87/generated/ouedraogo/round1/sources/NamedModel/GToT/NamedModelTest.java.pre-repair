package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /* --------------------------------------------------------------
     *  getName / setName
     * -------------------------------------------------------------- */
    @Test
    public void testSetAndGetName() {
        NamedModel model = new NamedModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("testName");
        assertEquals("Name should be returned as set", "testName", model.getName());

        model.setName(null);
        assertNull("Name should be null after setting null", model.getName());
    }

    /* --------------------------------------------------------------
     *  makeNewInstance
     * -------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        NamedModel original = new NamedModel();
        original.setName("original");

        NamedModel copy = original.makeNewInstance();
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned object must be instance of NamedModel",
                copy instanceof NamedModel);
        // The new instance has no name set yet
        assertNull("New instance should have null name initially", copy.getName());
    }

    /* --------------------------------------------------------------
     *  mirror – normal copy
     * -------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesName() {
        NamedModel source = new NamedModel();
        source.setName("sourceName");

        NamedModel target = new NamedModel();
        target.setName("oldName");

        target.mirror(source);
        assertEquals("After mirror, target name must equal source name",
                "sourceName", target.getName());
    }

    /* --------------------------------------------------------------
     *  mirror – ClassCastException when argument is not NamedModel
     * -------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongTypeThrowsException() {
        NamedModel target = new NamedModel();
        Model wrongType = new Model(); // plain Model, not a NamedModel
        target.mirror(wrongType); // should throw ClassCastException
    }

    /* --------------------------------------------------------------
     *  equals – various scenarios
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        NamedModel model = new NamedModel();
        model.setName("same");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndConsistent() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("value");
        b.setName("value");

        assertTrue("Objects with same name must be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentName() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("foo");
        b.setName("bar");

        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothNamesNull() {
        NamedModel a = new NamedModel(); // name == null
        NamedModel b = new NamedModel(); // name == null
        assertTrue("Both names null -> objects should be equal", a.equals(b));
        assertEquals("Hash codes must match when both names are null", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsOneNameNull() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("notNull");
        b.setName(null);

        assertFalse("One null name and one non‑null -> not equal", a.equals(b));
    }

    @Test
    public void testEqualsWithNullObject() {
        NamedModel model = new NamedModel();
        assertFalse("Comparing with null must return false", model.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        NamedModel named = new NamedModel();
        named.setName("test");

        Model other = new Model(); // plain Model, not NamedModel
        assertFalse("Different runtime class should return false", named.equals(other));
    }

    /* --------------------------------------------------------------
     *  hashCode – consistency & mutation
     * -------------------------------------------------------------- */
    @Test
    public void testHashCodeChangesWhenNameChanges() {
        NamedModel model = new NamedModel();
        model.setName("first");
        int hash1 = model.hashCode();

        model.setName("second");
        int hash2 = model.hashCode();

        assertNotEquals("Hash code must change when name changes", hash1, hash2);
    }

    @Test
    public void testHashCodeConsistentForEqualObjects() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("consistent");
        b.setName("consistent");

        assertTrue("Objects must be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------
     *  toString / other inherited behavior is not exercised here
     *  because the assignment limits us to the methods declared in
     *  NamedModel.
     * -------------------------------------------------------------- */
}
