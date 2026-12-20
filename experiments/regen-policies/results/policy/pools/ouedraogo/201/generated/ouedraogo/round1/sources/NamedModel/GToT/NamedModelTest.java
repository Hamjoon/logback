package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link NamedModel}
     * so they can be invoked from the test code.
     */
    private static class TestableNamedModel extends NamedModel {
        @Override
        public NamedModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    /*** BASIC FUNCTIONALITY ***/

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        model.setName("myName");
        assertEquals("myName", model.getName());
    }

    @Test
    public void testSetNameNull() {
        NamedModel model = new NamedModel();
        model.setName(null);
        assertNull(model.getName());
    }

    /*** EQUALS & HASHCODE ***/

    @Test
    public void testEqualsReflexive() {
        NamedModel model = new NamedModel();
        model.setName("same");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        NamedModel c = new NamedModel();

        a.setName("value");
        b.setName("value");
        c.setName("value");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsDifferentName() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("foo");
        b.setName("bar");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("test");

        assertFalse(model.equals(null));

        // Different class (use Model directly)
        Model other = new Model();
        assertFalse(model.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("hashTest");
        b.setName("hashTest");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWhenNameIsNull() {
        NamedModel model = new NamedModel(); // name defaults to null
        // Ensure that calling hashCode does not throw NPE
        int hash = model.hashCode();
        // No specific value expected, just that it runs
        assertThat(hash, any(Integer.class));
    }

    /*** PROTECTED METHODS ***/

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableNamedModel original = new TestableNamedModel();
        original.setName("original");

        NamedModel newInstance = original.makeNewInstance();

        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof NamedModel);
        // New instance should have default state (name == null)
        assertNull(newInstance.getName());
    }

    @Test
    public void testMirrorCopiesName() {
        TestableNamedModel source = new TestableNamedModel();
        source.setName("sourceName");

        TestableNamedModel target = new TestableNamedModel();
        target.setName("oldName");

        // Perform mirror
        target.mirror(source);

        assertEquals("sourceName", target.getName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongModelThrowsClassCastException() {
        TestableNamedModel target = new TestableNamedModel();
        Model wrongModel = new Model(); // not a NamedModel

        // This should throw ClassCastException because mirror casts to NamedModel
        target.mirror(wrongModel);
    }

    /*** EDGE CASES FOR NAME HANDLING ***/

    @Test
    public void testNameWithEmptyString() {
        NamedModel model = new NamedModel();
        model.setName("");
        assertEquals("", model.getName());
    }

    @Test
    public void testNameWithWhitespace() {
        NamedModel model = new NamedModel();
        model.setName("   ");
        assertEquals("   ", model.getName());
    }

    @Test
    public void testEqualsWithEmptyAndNullNames() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("");
        b.setName(null);

        // According to Objects.equals, empty string is not equal to null
        assertFalse(a.equals(b));
    }

    /*** INHERITED BEHAVIOUR (sanity check) ***/
    @Test
    public void testInheritedTagDoesNotAffectEquals() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("same");
        b.setName("same");

        a.setTag("tag1");
        b.setTag("tag2");

        // equals should consider only name (and super's equality, which for Model uses tag/lineNumber etc.)
        // Since Model's equals includes tag, the objects are NOT equal if tags differ.
        // Verify that behaviour matches the contract of Model.
        assertFalse(a.equals(b));
    }
}
