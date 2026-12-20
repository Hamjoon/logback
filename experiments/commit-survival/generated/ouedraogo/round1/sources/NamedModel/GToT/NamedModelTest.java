package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /* -------------------------------------------------------------------- */
    /*  1.  Public methods of NamedModel (including inherited ones)           */
    /* -------------------------------------------------------------------- */
    // public String getName()
    // public void setName(String name)
    // public int hashCode()
    // public boolean equals(Object obj)
    // (plus all public methods inherited from Model – they are not the focus
    //  of these tests but are exercised indirectly via Model.duplicate())

    /* -------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        model.setName("myModel");
        assertEquals("myModel", model.getName());
    }

    @Test
    public void testSetNameNull() {
        NamedModel model = new NamedModel();
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testEqualsSameObject() {
        NamedModel model = new NamedModel();
        model.setName("same");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsDifferentObjectSameName() {
        NamedModel model1 = new NamedModel();
        model1.setName("common");
        NamedModel model2 = new NamedModel();
        model2.setName("common");
        assertTrue(model1.equals(model2));
        assertTrue(model2.equals(model1));
    }

    @Test
    public void testEqualsDifferentObjectDifferentName() {
        NamedModel model1 = new NamedModel();
        model1.setName("first");
        NamedModel model2 = new NamedModel();
        model2.setName("second");
        assertFalse(model1.equals(model2));
        assertFalse(model2.equals(model1));
    }

    @Test
    public void testEqualsWhenNameIsNull() {
        NamedModel model1 = new NamedModel(); // name == null
        NamedModel model2 = new NamedModel(); // name == null
        assertTrue(model1.equals(model2));
    }

    @Test
    public void testEqualsWithNullArgument() {
        NamedModel model = new NamedModel();
        model.setName("anything");
        assertFalse(model.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("test");
        Model other = new Model(); // plain Model, not a NamedModel
        assertFalse(model.equals(other));
    }

    @Test
    public void testHashCodeConsistency() {
        NamedModel model = new NamedModel();
        model.setName("hashTest");
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testHashCodeChangesWhenNameChanges() {
        NamedModel model = new NamedModel();
        model.setName("first");
        int hash1 = model.hashCode();
        model.setName("second");
        int hash2 = model.hashCode();
        assertNotEquals(hash1, hash2);
    }

    /* -------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception‑related tests                               */
    /* -------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualCopy() {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tagValue");
        original.setLineNumber(42);
        Model duplicate = Model.duplicate(original);
        assertNotSame(original, duplicate);
        assertTrue(duplicate instanceof NamedModel);
        NamedModel copy = (NamedModel) duplicate;
        // All public properties should be equal
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        // Equality defined by NamedModel should consider them equal
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));
    }

    @Test
    public void testMirrorCopiesName() throws Exception {
        // Use duplicate (which internally calls makeNewInstance() and mirror())
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        NamedModel target = new NamedModel(); // empty instance
        // Access protected mirror via reflection
        java.lang.reflect.Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);
        assertEquals("sourceName", target.getName());
    }

    @Test
    public void testEqualsConsidersSuperClassFields() {
        // Model defines equals that checks its own fields (e.g., tag, lineNumber)
        NamedModel a = new NamedModel();
        a.setName("same");
        a.setTag("tag");
        a.setLineNumber(10);

        NamedModel b = new NamedModel();
        b.setName("same");
        b.setTag("differentTag");
        b.setLineNumber(10);

        // Since super.equals checks tag, they must not be equal
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeConsidersSuperClassFields() {
        NamedModel a = new NamedModel();
        a.setName("name");
        a.setTag("tag");
        a.setLineNumber(1);

        NamedModel b = new NamedModel();
        b.setName("name");
        b.setTag("tag");
        b.setLineNumber(2); // different line number

        // Hash codes should differ because super.hashCode includes lineNumber
        assertNotEquals(a.hashCode(), b.hashCode());
    }
}
