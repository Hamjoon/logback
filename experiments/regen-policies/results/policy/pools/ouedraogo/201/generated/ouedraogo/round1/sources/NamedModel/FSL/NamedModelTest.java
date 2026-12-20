package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    // -------------------------------------------------------------------------
    // Basic getter / setter
    // -------------------------------------------------------------------------
    @Test
    public void testGetSetName() {
        NamedModel nm = new NamedModel();
        assertNull("name should be null initially", nm.getName());

        nm.setName("myName");
        assertEquals("myName", nm.getName());

        nm.setName(null);
        assertNull(nm.getName());
    }

    // -------------------------------------------------------------------------
    // makeNewInstance – protected, but visible because test class is in the same
    // package
    // -------------------------------------------------------------------------
    @Test
    public void testMakeNewInstanceCreatesFreshInstance() {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tag");
        original.setLineNumber(42);

        NamedModel fresh = original.makeNewInstance();

        // fresh must be a different object
        assertNotSame(original, fresh);
        // fields inherited from Model are not initialised by makeNewInstance,
        // they stay at their default values (null / 0)
        assertNull(fresh.getName());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
    }

    // -------------------------------------------------------------------------
    // mirror – copies both super‑class state and the name field
    // -------------------------------------------------------------------------
    @Test
    public void testMirrorCopiesAllRelevantState() {
        // source model with a bunch of state
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("some body text");
        source.addSubModel(new Model()); // add a dummy sub‑model

        // target model with different initial state
        NamedModel target = new NamedModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("different text");

        // perform the mirror operation
        target.mirror(source);

        // verify that super class fields have been copied
        assertEquals("sourceTag", target.getTag());
        assertEquals(99, target.getLineNumber());
        assertEquals("some body text", target.getBodyText());
        assertEquals(1, target.getSubModels().size()); // the sub‑model added above

        // verify that the NamedModel specific field has been copied
        assertEquals("sourceName", target.getName());
    }

    // -------------------------------------------------------------------------
    // equals – contract checks
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        NamedModel nm = new NamedModel();
        nm.setName("alpha");
        assertTrue(nm.equals(nm));
    }

    @Test
    public void testEqualsSymmetric() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        a.setName("same");
        b.setName("same");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        NamedModel c = new NamedModel();
        a.setName("x");
        b.setName("x");
        c.setName("x");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        NamedModel nm = new NamedModel();
        nm.setName("foo");

        assertFalse(nm.equals(null));

        Model plainModel = new Model();
        plainModel.setTag("foo");
        assertFalse(nm.equals(plainModel)); // different runtime class
    }

    @Test
    public void testEqualsConsidersNameOnly() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        // same super‑class state (default values) – only name matters
        a.setName("name1");
        b.setName("name2");
        assertFalse(a.equals(b));

        b.setName("name1");
        assertTrue(a.equals(b));
    }

    // -------------------------------------------------------------------------
    // hashCode – must be consistent with equals
    // -------------------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("hashTest");
        b.setName("hashTest");

        // equal objects must have identical hash codes
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // change one field – hash codes should diverge (not required but likely)
        b.setName("different");
        assertFalse(a.equals(b));
        // Not asserting inequality of hash codes because collisions are allowed,
        // but we check that recomputed hash code reflects the change.
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    // -------------------------------------------------------------------------
    // Model.duplicate – indirect test that it uses makeNewInstance and mirror
    // -------------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesEqualCopy() {
        NamedModel original = new NamedModel();
        original.setName("dupName");
        original.setTag("dupTag");
        original.setLineNumber(123);
        original.addText("dup body");

        Model copy = Model.duplicate(original);

        // The duplicate should be a distinct instance but equal according to equals()
        assertNotSame(original, copy);
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));

        // Verify that the copy retains the name (INamedModel contract)
        assertTrue(copy instanceof INamedModel);
        assertEquals("dupName", ((INamedModel) copy).getName());

        // Verify that super‑class state was also duplicated
        assertEquals("dupTag", copy.getTag());
        assertEquals(123, copy.getLineNumber());
        assertEquals("dup body", copy.getBodyText());
    }

    // -------------------------------------------------------------------------
    // toString – basic sanity (non‑null, contains class name)
    // -------------------------------------------------------------------------
    @Test
    public void testToStringContainsClassName() {
        NamedModel nm = new NamedModel();
        nm.setName("toStringTest");
        String s = nm.toString();
        assertNotNull(s);
        assertThat(s, containsString("NamedModel"));
        // the name should appear somewhere in the string representation
        assertThat(s, containsString("toStringTest"));
    }
}
