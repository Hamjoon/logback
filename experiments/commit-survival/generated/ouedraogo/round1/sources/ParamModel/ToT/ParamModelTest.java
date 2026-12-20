package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /** 
     * Verify that {@code makeNewInstance()} creates a fresh {@link ParamModel}
     * with all fields unset (null) and that it is a distinct object.
     */
    @Test
    public void testMakeNewInstance() {
        ParamModel original = new ParamModel();
        original.setName("originalName");
        original.setValue("originalValue");

        ParamModel fresh = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new instance", original, fresh);
        assertNull("Name of fresh instance should be null", fresh.getName());
        assertNull("Value of fresh instance should be null", fresh.getValue());
    }

    /**
     * Verify that {@code mirror(Model)} correctly copies both the {@code name}
     * (inherited from {@link NamedModel}) and the {@code value} field.
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");
        // Ensure target has different initial state
        target.setTag("targetTag");
        target.setLineNumber(99);

        // Perform the mirroring
        target.mirror(source);

        // Fields defined in ParamModel
        assertEquals("Value should be mirrored", source.getValue(), target.getValue());

        // Fields defined in super classes (NamedModel / Model)
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
    }

    /**
     * Simple getter / setter test for {@code value}.
     */
    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();

        // default is null
        assertNull(pm.getValue());

        pm.setValue("first");
        assertEquals("first", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());

        pm.setValue("");
        assertEquals("", pm.getValue());
    }

    /**
     * Verify that {@code equals(Object)} obeys the contract:
     * - reflexive
     * - symmetric
     * - transitive
     * - consistent with {@code hashCode()}
     * - returns false for null or different class
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & Consistent
        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Transitive
        ParamModel c = new ParamModel();
        c.setName("name");
        c.setValue("value");
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
        assertEquals(c.hashCode(), a.hashCode());

        // Different name
        ParamModel diffName = new ParamModel();
        diffName.setName("different");
        diffName.setValue("value");
        assertFalse(a.equals(diffName));

        // Different value
        ParamModel diffValue = new ParamModel();
        diffValue.setName("name");
        diffValue.setValue("different");
        assertFalse(a.equals(diffValue));

        // One value null, other non‑null
        ParamModel nullValue = new ParamModel();
        nullValue.setName("name");
        nullValue.setValue(null);
        ParamModel nonNullValue = new ParamModel();
        nonNullValue.setName("name");
        nonNullValue.setValue("something");
        assertFalse(nullValue.equals(nonNullValue));

        // Both values null (but same name)
        ParamModel bothNull = new ParamModel();
        bothNull.setName("name");
        bothNull.setValue(null);
        ParamModel bothNull2 = new ParamModel();
        bothNull2.setName("name");
        bothNull2.setValue(null);
        assertTrue(bothNull.equals(bothNull2));
        assertEquals(bothNull.hashCode(), bothNull2.hashCode());

        // Null comparison
        assertFalse(a.equals(null));

        // Different class comparison
        assertFalse(a.equals("some string"));
    }

    /**
     * Ensure that {@code hashCode()} changes when relevant fields change.
     */
    @Test
    public void testHashCodeChangesWithState() {
        ParamModel base = new ParamModel();
        base.setName("base");
        base.setValue("v1");
        int hash1 = base.hashCode();

        // Change value only
        base.setValue("v2");
        int hash2 = base.hashCode();
        assertNotEquals("Hash should change when value changes", hash1, hash2);

        // Change name only (inherited field)
        base.setName("different");
        int hash3 = base.hashCode();
        assertNotEquals("Hash should change when name changes", hash2, hash3);
    }

    /**
     * Verify that {@code duplicate(Model)} from {@link Model} creates a deep copy
     * that is equal but not the same instance. This also indirectly tests that
     * the inherited {@code mirror} works correctly for {@link ParamModel}.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ParamModel original = new ParamModel();
        original.setName("dupName");
        original.setValue("dupValue");
        original.setTag("dupTag");
        original.setLineNumber(123);

        Model duplicate = Model.duplicate(original);
        assertTrue("Duplicate should be instance of ParamModel", duplicate instanceof ParamModel);
        ParamModel dupParam = (ParamModel) duplicate;

        // Equality should hold
        assertEquals(original, dupParam);
        assertEquals(original.hashCode(), dupParam.hashCode());

        // But they must be different objects
        assertNotSame(original, dupParam);
    }

}
