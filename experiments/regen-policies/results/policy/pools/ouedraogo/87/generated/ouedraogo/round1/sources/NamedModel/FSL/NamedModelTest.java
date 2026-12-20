package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Unit tests for {@link NamedModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter for {@code name}</li>
 *   <li>Protected {@code makeNewInstance} behaviour</li>
 *   <li> {@code mirror} copies the {@code name} field</li>
 *   <li>{@code equals} contract (reflexive, symmetric, transitive, null handling, type checking)</li>
 *   <li>{@code hashCode} consistency with {@code equals}</li>
 * </ul>
 */
public class NamedModelTest {

    /**
     * Helper subclass that makes the protected {@code makeNewInstance}
     * method publicly accessible for testing.
     */
    private static class TestableNamedModel extends NamedModel {
        @Override
        public NamedModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        assertNull("Name should be null initially", model.getName());

        model.setName("testName");
        assertEquals("Name should be set correctly", "testName", model.getName());

        model.setName(null);
        assertNull("Name should be reset to null", model.getName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableNamedModel prototype = new TestableNamedModel();
        prototype.setName("original");
        prototype.setTag("originalTag");
        prototype.setLineNumber(42);

        NamedModel newInstance = prototype.makeNewInstance();

        // New instance must be a distinct object
        assertNotSame("makeNewInstance should return a new instance", prototype, newInstance);

        // Fields inherited from Model are freshly initialised (default values)
        assertNull("Tag should be null in the new instance", newInstance.getTag());
        assertEquals("Line number should be 0 in the new instance", 0, newInstance.getLineNumber());

        // NamedModel specific field should be null as well
        assertNull("Name should be null in the new instance", newInstance.getName());
    }

    @Test
    public void testMirrorCopiesNameAndSuperFields() {
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(10);

        NamedModel target = new NamedModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(99);

        // Perform mirroring
        target.mirror(source);

        // Name must be copied
        assertEquals("Name should be copied from source", "sourceName", target.getName());

        // Superclass fields are also expected to be copied (Model.mirror does that)
        assertEquals("Tag should be copied from source", "sourceTag", target.getTag());
        assertEquals("Line number should be copied from source", 10, target.getLineNumber());
    }

    @Test
    public void testMirrorHandlesNullName() {
        NamedModel source = new NamedModel();
        source.setName(null);
        source.setTag("tag");

        NamedModel target = new NamedModel();
        target.setName("nonNull");
        target.setTag("oldTag");

        target.mirror(source);

        assertNull("Name should become null after mirroring a null name", target.getName());
        assertEquals("Tag should still be copied", "tag", target.getTag());
    }

    @Test
    public void testEqualsReflexive() {
        NamedModel model = new NamedModel();
        model.setName("same");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        NamedModel a = new NamedModel();
        a.setName("alpha");
        a.setTag("tag");
        a.setLineNumber(1);

        NamedModel b = new NamedModel();
        b.setName("alpha");
        b.setTag("tag");
        b.setLineNumber(1);

        NamedModel c = new NamedModel();
        c.setName("alpha");
        c.setTag("tag");
        c.setLineNumber(1);

        // Symmetric
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));

        // Transitive
        assertTrue("b should equal c", b.equals(c));
        assertTrue("a should equal c", a.equals(c));
    }

    @Test
    public void testEqualsDifferentName() {
        NamedModel a = new NamedModel();
        a.setName("first");

        NamedModel b = new NamedModel();
        b.setName("second");

        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("name");

        assertFalse("Model must not be equal to null", model.equals(null));

        // Different class (use Model directly)
        Model other = new Model();
        assertFalse("Model must not be equal to a different class", model.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedModel x = new NamedModel();
        x.setName("hash");
        x.setTag("t");
        x.setLineNumber(5);

        NamedModel y = new NamedModel();
        y.setName("hash");
        y.setTag("t");
        y.setLineNumber(5);

        assertTrue("Objects that are equal must have same hashCode", x.equals(y));
        assertEquals("Hash codes must be equal for equal objects", x.hashCode(), y.hashCode());

        // Change a field that participates in equals/hashCode
        y.setName("different");
        assertFalse("Objects with different names must not be equal", x.equals(y));
        // hashCodes may differ; we just ensure they are not required to be equal
        // (no assertion needed)
    }

    @Test
    public void testHashCodeChangesWhenNameChanges() {
        NamedModel model = new NamedModel();
        model.setName("initial");
        int hash1 = model.hashCode();

        model.setName("changed");
        int hash2 = model.hashCode();

        assertNotEquals("Hash code should change when name changes", hash1, hash2);
    }
}
