package ch.qos.logback.core.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SerializeModelModelTest {

    /**
     * Verify that {@link SerializeModelModel#makeNewInstance()} creates a new,
     * distinct instance of the same concrete class with default state.
     */
    @Test
    public void testMakeNewInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("original.xml");
        original.setTag("originalTag");
        original.setLineNumber(10);
        List<Model> subModels = new ArrayList<>();
        subModels.add(new SerializeModelModel());
        original.addSubModel(subModels.get(0));

        SerializeModelModel copy = original.makeNewInstance();

        // Different object reference
        assertNotSame(original, copy);
        // Same concrete class
        assertEquals(SerializeModelModel.class, copy.getClass());
        // New instance should have default (null) values for its own fields
        assertNull(copy.getFile());
        // Inherited fields should also be in their default state
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
    }

    /**
     * Simple getter / setter contract for the {@code file} property.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // default is null
        assertNull(model.getFile());

        // set a normal value
        String path = "logs/output.log";
        model.setFile(path);
        assertEquals(path, model.getFile());

        // set empty string
        model.setFile("");
        assertEquals("", model.getFile());

        // set back to null
        model.setFile(null);
        assertNull(model.getFile());
    }

    /**
     * Equality contract:
     *  - reflexive, symmetric, transitive
     *  - null handling
     *  - different class handling
     *  - super‑class fields participation
     *  - file field participation
     */
    @Test
    public void testEqualsAndHashCode() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        SerializeModelModel c = new SerializeModelModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric and transitive when all fields are equal (all defaults)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(c.equals(a));

        // hashCode must be consistent with equals for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // Different class → false
        Model other = new Model() {
            @Override
            protected Model makeNewInstance() {
                return null;
            }
        };
        assertFalse(a.equals(other));

        // Null → false
        assertFalse(a.equals(null));

        // Change a super‑class property (tag) – should break equality
        a.setTag("tagA");
        b.setTag("tagB");
        assertFalse(a.equals(b));
        // Restore same tag, now they are equal again (still null file)
        b.setTag("tagA");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change file field only
        a.setFile("file1.xml");
        b.setFile("file2.xml");
        assertFalse(a.equals(b));
        // Make files equal again
        b.setFile("file1.xml");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Verify transitivity with three objects sharing same state
        c.setTag("tagA");
        c.setFile("file1.xml");
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(a.equals(b));
    }

    /**
     * Ensure that {@code hashCode()} changes when mutable fields change,
     * which is required for collections that rely on hash codes.
     */
    @Test
    public void testHashCodeChangesWithState() {
        SerializeModelModel model = new SerializeModelModel();

        int initialHash = model.hashCode();

        model.setFile("first.xml");
        int afterFileHash = model.hashCode();
        assertNotEquals(initialHash, afterFileHash);

        model.setTag("myTag");
        int afterTagHash = model.hashCode();
        assertNotEquals(afterFileHash, afterTagHash);

        model.setLineNumber(42);
        int afterLineHash = model.hashCode();
        assertNotEquals(afterTagHash, afterLineHash);
    }

    /**
     * Verify that the {@code duplicate} utility from {@link Model}
     * creates a deep copy that is equal but not the same reference.
     * This also indirectly checks that {@code mirror} and other inherited
     * mechanisms work with {@code SerializeModelModel}.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("dup.xml");
        original.setTag("dupTag");
        original.setLineNumber(7);
        SerializeModelModel child = new SerializeModelModel();
        child.setFile("child.xml");
        original.addSubModel(child);

        Model duplicated = Model.duplicate(original);

        // The duplicate must be a SerializeModelModel (same concrete class)
        assertTrue(duplicated instanceof SerializeModelModel);
        SerializeModelModel copy = (SerializeModelModel) duplicated;

        // Different reference
        assertNotSame(original, copy);
        // Equal according to our equals implementation (includes super state)
        assertEquals(original, copy);
        // Their hashCodes must also match
        assertEquals(original.hashCode(), copy.hashCode());

        // Changing the copy must not affect the original (deep copy)
        copy.setFile("changed.xml");
        assertNotEquals(original.getFile(), copy.getFile());

        // Sub‑model list must be a different list instance
        assertNotSame(original.getSubModels(), copy.getSubModels());
        // But the contained sub‑model should also be equal
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        assertEquals(original.getSubModels().get(0), copy.getSubModels().get(0));
    }
}
