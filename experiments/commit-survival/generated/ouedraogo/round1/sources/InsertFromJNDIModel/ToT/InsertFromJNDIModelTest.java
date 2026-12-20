package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /**
     * Verify basic getter / setter behaviour for all mutable fields.
     */
    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // initial state should be null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // set values
        model.setAs("myAlias");
        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        model.setScopeStr("application");

        // verify getters return the same values
        assertEquals("myAlias", model.getAs());
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());
        assertEquals("application", model.getScopeStr());

        // set to empty strings and null again to test edge cases
        model.setAs("");
        model.setEnvEntryName("");
        model.setScopeStr("");

        assertEquals("", model.getAs());
        assertEquals("", model.getEnvEntryName());
        assertEquals("", model.getScopeStr());

        model.setAs(null);
        model.setEnvEntryName(null);
        model.setScopeStr(null);

        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());
    }

    /**
     * Verify the contract of {@code equals} and {@code hashCode}.
     */
    @Test
    public void testEqualsAndHashCode() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // both empty -> equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // set identical values
        a.setAs("alias");
        a.setEnvEntryName("entry");
        a.setScopeStr("scope");

        b.setAs("alias");
        b.setEnvEntryName("entry");
        b.setScopeStr("scope");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change one field at a time, ensure inequality
        b.setAs("different");
        assertNotEquals(a, b);
        b.setAs("alias"); // revert

        b.setEnvEntryName("different");
        assertNotEquals(a, b);
        b.setEnvEntryName("entry"); // revert

        b.setScopeStr("different");
        assertNotEquals(a, b);
        b.setScopeStr("scope"); // revert

        // equality must be reflexive, symmetric and transitive
        assertTrue(a.equals(a)); // reflexive
        assertTrue(a.equals(b) == b.equals(a)); // symmetric
        InsertFromJNDIModel c = new InsertFromJNDIModel();
        c.setAs("alias");
        c.setEnvEntryName("entry");
        c.setScopeStr("scope");
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c)); // transitive
    }

    /**
     * Verify that {@code equals} correctly handles null and objects of other types.
     */
    @Test
    public void testEqualsWithNullAndDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertFalse(model.equals(null));

        // a plain Model instance should not be equal
        Model other = new Model();
        assertFalse(model.equals(other));
    }

    /**
     * Ensure {@code mirror} copies all fields from the source model,
     * including fields defined in the superclass {@link Model}.
     */
    @Test
    public void testMirrorCopiesAllFields() {
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAlias");
        source.setEnvEntryName("sourceEntry");
        source.setScopeStr("sourceScope");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        InsertFromJNDIModel target = new InsertFromJNDIModel();
        // target starts with different values to ensure they are overwritten
        target.setAs("targetAlias");
        target.setEnvEntryName("targetEntry");
        target.setScopeStr("targetScope");
        target.setTag("targetTag");
        target.setLineNumber(7);
        target.addText("different text");

        // perform mirroring
        target.mirror(source);

        // verify subclass fields are mirrored
        assertEquals("sourceAlias", target.getAs());
        assertEquals("sourceEntry", target.getEnvEntryName());
        assertEquals("sourceScope", target.getScopeStr());

        // verify superclass fields are mirrored
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
        // Model stores body text as a concatenated string; we just check that it contains the source text
        assertThat(target.getBodyText(), containsString("some body text"));
    }

    /**
     * Verify that {@code makeNewInstance} creates a fresh, independent instance.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("orig");
        original.setEnvEntryName("origEntry");
        original.setScopeStr("origScope");

        InsertFromJNDIModel copy = (InsertFromJNDIModel) original.makeNewInstance();
        assertNotSame(original, copy);

        // the new instance should have default (null) values
        assertNull(copy.getAs());
        assertNull(copy.getEnvEntryName());
        assertNull(copy.getScopeStr());

        // after mirroring, it should become equal to the original
        copy.mirror(original);
        assertEquals(original, copy);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates an equal but distinct copy.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctCopy() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dupAlias");
        original.setEnvEntryName("dupEntry");
        original.setScopeStr("dupScope");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("duplicate body");

        Model duplicated = Model.duplicate(original);
        assertNotSame(original, duplicated);
        assertTrue(duplicated instanceof InsertFromJNDIModel);
        InsertFromJNDIModel dup = (InsertFromJNDIModel) duplicated;

        // fields must be equal
        assertEquals(original.getAs(), dup.getAs());
        assertEquals(original.getEnvEntryName(), dup.getEnvEntryName());
        assertEquals(original.getScopeStr(), dup.getScopeStr());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // modifying the original must not affect the duplicate
        original.setAs("changed");
        assertNotEquals(original.getAs(), dup.getAs());
    }
}
