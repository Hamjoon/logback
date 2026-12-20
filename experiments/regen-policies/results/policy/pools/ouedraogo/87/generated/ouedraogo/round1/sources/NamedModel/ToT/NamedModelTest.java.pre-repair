package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /* -------------------------------------------------------------
     *  getName() / setName()
     * ------------------------------------------------------------- */
    @Test
    public void testSetAndGetName_normalValue() {
        NamedModel model = new NamedModel();
        String expected = "myModel";
        model.setName(expected);
        assertEquals("The name returned by getName() should match the value set via setName()", 
                     expected, model.getName());
    }

    @Test
    public void testSetAndGetName_nullValue() {
        NamedModel model = new NamedModel();
        model.setName(null);
        assertNull("getName() should return null when setName(null) is called", model.getName());
    }

    /* -------------------------------------------------------------
     *  makeNewInstance()
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance_returnsDistinctNamedModel() {
        NamedModel original = new NamedModel();
        original.setName("original");
        // protected method – accessible because test is in the same package
        NamedModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance() should return a new instance, not the original", original, copy);
        assertTrue("makeNewInstance() should return an instance of NamedModel", copy instanceof NamedModel);
        // By default the new instance has no name set
        assertNull("New instance should have a null name initially", copy.getName());
    }

    /* -------------------------------------------------------------
     *  mirror(Model)
     * ------------------------------------------------------------- */
    @Test
    public void testMirror_copiesNameAndSuperFields() {
        // source model
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model with different initial state
        NamedModel target = new NamedModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(0);

        // perform mirroring
        target.mirror(source);

        // verify that NamedModel specific field is copied
        assertEquals("Name should be mirrored from source to target", source.getName(), target.getName());

        // verify that super class fields are also mirrored (via super.mirror)
        assertEquals("Tag should be mirrored from source to target", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored from source to target", source.getLineNumber(), target.getLineNumber());
    }

    /* -------------------------------------------------------------
     *  equals(Object)
     * ------------------------------------------------------------- */
    @Test
    public void testEquals_sameInstance() {
        NamedModel model = new NamedModel();
        model.setName("same");
        assertTrue("An object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_null() {
        NamedModel model = new NamedModel();
        assertFalse("An object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        NamedModel model = new NamedModel();
        Model other = new Model(); // plain Model, not a NamedModel
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    @Test
    public void testEquals_differentSuperStateButSameName() {
        NamedModel a = new NamedModel();
        a.setName("common");
        a.setTag("tagA");

        NamedModel b = new NamedModel();
        b.setName("common");
        b.setTag("tagB");

        // Model.equals (super) takes super fields into account; we expect overall equality to be false
        // because the tags differ.
        assertFalse("Objects with different super state should not be equal even if name matches", a.equals(b));
    }

    @Test
    public void testEquals_sameState() {
        NamedModel a = new NamedModel();
        a.setName("identical");
        a.setTag("sharedTag");
        a.setLineNumber(10);

        NamedModel b = new NamedModel();
        b.setName("identical");
        b.setTag("sharedTag");
        b.setLineNumber(10);

        assertTrue("Objects with identical state (including super fields) must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_nameNullComparison() {
        NamedModel a = new NamedModel();
        a.setName(null);
        a.setTag("tag");

        NamedModel b = new NamedModel();
        b.setName(null);
        b.setTag("tag");

        assertTrue("Both names null and same super state should be equal", a.equals(b));
    }

    /* -------------------------------------------------------------
     *  hashCode()
     * ------------------------------------------------------------- */
    @Test
    public void testHashCode_consistencyWithEquals() {
        NamedModel a = new NamedModel();
        a.setName("hashTest");
        a.setTag("hashTag");
        a.setLineNumber(5);

        NamedModel b = new NamedModel();
        b.setName("hashTest");
        b.setTag("hashTag");
        b.setLineNumber(5);

        assertTrue("Objects that are equal must have the same hashCode",
                a.equals(b) && a.hashCode() == b.hashCode());
    }

    @Test
    public void testHashCode_changesWhenNameChanges() {
        NamedModel model = new NamedModel();
        model.setName("first");
        int hashFirst = model.hashCode();

        model.setName("second");
        int hashSecond = model.hashCode();

        assertNotEquals("Changing the name should change the hashCode", hashFirst, hashSecond);
    }

    @Test
    public void testHashCode_nullName() {
        NamedModel model = new NamedModel();
        model.setName(null);
        // Ensure that calling hashCode does not throw NPE when name is null
        int hash = model.hashCode();
        // No specific expected value; just verify that a hash is produced
        assertThat("hashCode should produce an int even when name is null", hash, any(Integer.class));
    }
}
