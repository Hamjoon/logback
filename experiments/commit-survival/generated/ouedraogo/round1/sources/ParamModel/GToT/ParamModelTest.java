package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */
    private ParamModel createParam(String name, String value) {
        ParamModel p = new ParamModel();
        p.setName(name);
        p.setValue(value);
        return p;
    }

    /* -------------------------------------------------------------
     *  1. Basic getter / setter tests
     * ------------------------------------------------------------- */
    @Test
    public void testGetSetValue_basic() {
        ParamModel p = new ParamModel();
        String val = "someValue";
        p.setValue(val);
        assertEquals(val, p.getValue());
    }

    @Test
    public void testGetSetValue_null() {
        ParamModel p = new ParamModel();
        p.setValue(null);
        assertNull(p.getValue());
    }

    @Test
    public void testGetSetValue_emptyString() {
        ParamModel p = new ParamModel();
        p.setValue("");
        assertEquals("", p.getValue());
    }

    /* -------------------------------------------------------------
     *  2. makeNewInstance() – protected, but accessible from same package
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance() {
        ParamModel original = new ParamModel();
        original.setName("orig");
        original.setValue("origValue");

        ParamModel copy = original.makeNewInstance(); // protected, same package
        assertNotSame(original, copy);
        assertTrue(copy instanceof ParamModel);
        // New instance should have default (null) fields
        assertNull(copy.getName());
        assertNull(copy.getValue());
    }

    /* -------------------------------------------------------------
     *  3. mirror() – copies state from another ParamModel
     * ------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesFields() {
        ParamModel source = createParam("sourceName", "sourceValue");
        ParamModel target = createParam("targetName", "targetValue");

        // Perform mirroring
        target.mirror(source);

        // After mirroring, both name and value must match the source
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
    }

    @Test
    public void testMirrorWithNullValue() {
        ParamModel source = createParam("src", null);
        ParamModel target = createParam("tgt", "nonNull");

        target.mirror(source);
        assertEquals("src", target.getName());
        assertNull(target.getValue());
    }

    /* -------------------------------------------------------------
     *  4. equals() tests – covering contract and edge cases
     * ------------------------------------------------------------- */
    @Test
    public void testEquals_sameObject() {
        ParamModel p = createParam("name", "value");
        assertTrue(p.equals(p));
    }

    @Test
    public void testEquals_nullObject() {
        ParamModel p = createParam("name", "value");
        assertFalse(p.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        ParamModel p = createParam("name", "value");
        Model other = new Model(); // different class
        assertFalse(p.equals(other));
    }

    @Test
    public void testEquals_sameValuesAndName() {
        ParamModel p1 = createParam("commonName", "commonValue");
        ParamModel p2 = createParam("commonName", "commonValue");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void testEquals_differentValue() {
        ParamModel p1 = createParam("sameName", "value1");
        ParamModel p2 = createParam("sameName", "value2");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEquals_differentName() {
        ParamModel p1 = createParam("name1", "sameValue");
        ParamModel p2 = createParam("name2", "sameValue");
        // NamedModel's equals includes name, so they should not be equal
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEquals_oneValueNull() {
        ParamModel p1 = createParam("name", null);
        ParamModel p2 = createParam("name", "notNull");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEquals_bothValuesNull() {
        ParamModel p1 = createParam("name", null);
        ParamModel p2 = createParam("name", null);
        assertTrue(p1.equals(p2));
    }

    /* -------------------------------------------------------------
     *  5. hashCode() tests – must be consistent with equals()
     * ------------------------------------------------------------- */
    @Test
    public void testHashCode_consistency() {
        ParamModel p = createParam("name", "value");
        int first = p.hashCode();
        int second = p.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCode_equalityContract() {
        ParamModel p1 = createParam("name", "value");
        ParamModel p2 = createParam("name", "value");
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void testHashCode_differentValue() {
        ParamModel p1 = createParam("name", "value1");
        ParamModel p2 = createParam("name", "value2");
        assertNotEquals(p1, p2);
        // hash codes may collide by chance, but a difference is expected most of the time
        // we assert that they are not equal to catch obvious implementation errors
        assertNotEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void testHashCode_nullValue() {
        ParamModel p1 = createParam("name", null);
        ParamModel p2 = createParam("name", null);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    /* -------------------------------------------------------------
     *  6. toString() inherited – sanity check (optional)
     * ------------------------------------------------------------- */
    @Test
    public void testToString_notNull() {
        ParamModel p = createParam("n", "v");
        assertNotNull(p.toString());
    }
}
