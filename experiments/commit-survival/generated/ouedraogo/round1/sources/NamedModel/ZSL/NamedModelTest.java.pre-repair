package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /**
     * Verify that a newly created NamedModel has a null name and that
     * the getter/setter work as expected.
     */
    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        assertNull("Name should be null initially", model.getName());

        model.setName("myLogger");
        assertEquals("myLogger", model.getName());

        model.setName(null);
        assertNull("Name should be null after setting to null", model.getName());
    }

    /**
     * makeNewInstance must return a fresh NamedModel instance that is
     * not the same object as the caller and whose fields are at their
     * defaults.
     */
    @Test
    public void testMakeNewInstance() {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tag");
        original.setLineNumber(42);

        NamedModel fresh = original.makeNewInstance();
        assertNotSame("makeNewInstance should create a new instance", original, fresh);
        assertTrue("Returned instance should be a NamedModel", fresh instanceof NamedModel);
        assertNull("Fresh instance should have null name", fresh.getName());
        assertNull("Fresh instance should have null tag", fresh.getTag());
        assertEquals("Fresh instance should have default line number (0)", 0, fresh.getLineNumber());
    }

    /**
     * Mirror must copy all fields from the source model, including the
     * name defined in NamedModel and the fields defined in the superclass
     * Model (tag, lineNumber, etc.).
     */
    @Test
    public void testMirrorCopiesAllFields() {
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("some body text");
        source.addSubModel(new NamedModel());

        NamedModel target = new NamedModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(999);
        target.addText("old text");

        // Perform mirror
        target.mirror(source);

        // Verify NamedModel specific field
        assertEquals("Name should be mirrored", "sourceName", target.getName());

        // Verify Model fields are mirrored
        assertEquals("Tag should be mirrored", "sourceTag", target.getTag());
        assertEquals("Line number should be mirrored", 123, target.getLineNumber());
        assertEquals("Body text should be mirrored", "some body text", target.getBodyText());

        // Sub‑model list should be the same size (deep copy semantics are not required here)
        assertEquals("Sub‑model count should be mirrored", 
                     source.getSubModels().size(), 
                     target.getSubModels().size());
    }

    /**
     * Equality tests:
     * - reflexive, symmetric, transitive
     * - different class returns false
     * - null returns false
     * - different name returns false
     * - same name and same superclass fields returns true
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedModel a = new NamedModel();
        a.setName("logger");
        a.setTag("myTag");
        a.setLineNumber(10);
        a.addText("text");

        NamedModel b = new NamedModel();
        b.setName("logger");
        b.setTag("myTag");
        b.setLineNumber(10);
        b.addText("text");

        NamedModel c = new NamedModel();
        c.setName("logger");
        c.setTag("myTag");
        c.setLineNumber(10);
        c.addText("text");

        // Reflexive
        assertTrue("Object should be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // Transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // Consistent hashCode with equals
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());
        assertEquals("Hash codes must match for equal objects", a.hashCode(), c.hashCode());

        // Different name
        NamedModel differentName = new NamedModel();
        differentName.setName("different");
        differentName.setTag("myTag");
        differentName.setLineNumber(10);
        differentName.addText("text");
        assertFalse("Objects with different names should not be equal", a.equals(differentName));

        // Different superclass field (tag)
        NamedModel differentTag = new NamedModel();
        differentTag.setName("logger");
        differentTag.setTag("otherTag");
        differentTag.setLineNumber(10);
        differentTag.addText("text");
        assertFalse("Objects with different tags should not be equal", a.equals(differentTag));

        // Null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // Different class comparison
        Model plainModel = new Model();
        plainModel.setTag("myTag");
        plainModel.setLineNumber(10);
        plainModel.addText("text");
        assertFalse("NamedModel should not be equal to a plain Model", a.equals(plainModel));
    }

    /**
     * Verify that duplicate (static method from Model) creates a deep copy
     * that is equal but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        NamedModel original = new NamedModel();
        original.setName("dupName");
        original.setTag("dupTag");
        original.setLineNumber(55);
        original.addText("dupBody");
        original.addSubModel(new NamedModel());

        Model copy = Model.duplicate(original);
        assertNotSame("Duplicate should return a different instance", original, copy);
        assertTrue("Duplicate should be equal to original", original.equals(copy));
        assertTrue("Copy should be an instance of NamedModel", copy instanceof NamedModel);
        NamedModel copyNamed = (NamedModel) copy;
        assertEquals("Name should be duplicated", original.getName(), copyNamed.getName());
    }

    /**
     * Ensure that the toString implementation (inherited from Model) does not
     * throw and returns a non‑null value. This is a sanity check for the
     * integration with Model's implementation.
     */
    @Test
    public void testToStringIsNonNull() {
        NamedModel model = new NamedModel();
        model.setName("stringTest");
        assertNotNull("toString should not return null", model.toString());
    }
}
