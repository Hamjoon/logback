package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /** Helper to create a TimestampModel with supplied values. */
    private TimestampModel createModel(String key,
                                       String datePattern,
                                       String timeReference,
                                       String scopeStr) {
        TimestampModel tm = new TimestampModel();
        tm.setKey(key);
        tm.setDatePattern(datePattern);
        tm.setTimeReference(timeReference);
        tm.setScopeStr(scopeStr);
        return tm;
    }

    /* ----------------------------------------------------------------------
     *  Basic getter / setter tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSetKey() {
        TimestampModel tm = new TimestampModel();
        String key = "myKey";
        tm.setKey(key);
        assertEquals("getKey should return the value set by setKey", key, tm.getKey());
        // also verify that the underlying NamedModel name is the same
        assertEquals("Underlying name should match key", key, tm.getName());
    }

    @Test
    public void testGetSetDatePattern() {
        TimestampModel tm = new TimestampModel();
        String pattern = "yyyy-MM-dd";
        tm.setDatePattern(pattern);
        assertEquals(pattern, tm.getDatePattern());
    }

    @Test
    public void testGetSetTimeReference() {
        TimestampModel tm = new TimestampModel();
        String ref = TimestampModel.CONTEXT_BIRTH;
        tm.setTimeReference(ref);
        assertEquals(ref, tm.getTimeReference());
    }

    @Test
    public void testGetSetScopeStr() {
        TimestampModel tm = new TimestampModel();
        String scope = "LOCAL";
        tm.setScopeStr(scope);
        assertEquals(scope, tm.getScopeStr());
    }

    @Test
    public void testSettersAcceptNull() {
        TimestampModel tm = new TimestampModel();
        // All setters should accept null without throwing NPE
        tm.setKey(null);
        tm.setDatePattern(null);
        tm.setTimeReference(null);
        tm.setScopeStr(null);

        assertNull(tm.getKey());
        assertNull(tm.getDatePattern());
        assertNull(tm.getTimeReference());
        assertNull(tm.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     *  equals() and hashCode() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_SameValues() {
        TimestampModel tm1 = createModel("k1", "p1", "r1", "s1");
        TimestampModel tm2 = createModel("k1", "p1", "r1", "s1");

        // Equality
        assertTrue("Objects with same field values should be equal", tm1.equals(tm2));
        assertTrue("Symmetric equality", tm2.equals(tm1));

        // hashCode consistency
        assertEquals("Equal objects must have same hashCode", tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_WithNullFields() {
        TimestampModel tm1 = createModel(null, null, null, null);
        TimestampModel tm2 = createModel(null, null, null, null);

        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testEquals_DifferentKey() {
        TimestampModel tm1 = createModel("k1", "p", "r", "s");
        TimestampModel tm2 = createModel("k2", "p", "r", "s");

        assertFalse("Different keys should make objects unequal", tm1.equals(tm2));
    }

    @Test
    public void testEquals_DifferentDatePattern() {
        TimestampModel tm1 = createModel("k", "p1", "r", "s");
        TimestampModel tm2 = createModel("k", "p2", "r", "s");

        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void testEquals_DifferentTimeReference() {
        TimestampModel tm1 = createModel("k", "p", "r1", "s");
        TimestampModel tm2 = createModel("k", "p", "r2", "s");

        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void testEquals_DifferentScopeStr() {
        TimestampModel tm1 = createModel("k", "p", "r", "s1");
        TimestampModel tm2 = createModel("k", "p", "r", "s2");

        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void testEquals_NullOther() {
        TimestampModel tm = createModel("k", "p", "r", "s");
        assertFalse("equals(null) should return false", tm.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        TimestampModel tm = createModel("k", "p", "r", "s");
        Object other = new Object();
        assertFalse("equals(Object of different class) should return false", tm.equals(other));
    }

    @Test
    public void testHashCode_Consistency() {
        TimestampModel tm = createModel("k", "p", "r", "s");
        int first = tm.hashCode();
        int second = tm.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", first, second);
    }

    /* ----------------------------------------------------------------------
     *  Mirror and makeNewInstance are protected – we test them indirectly via
     *  inheritance behavior (equals & hashCode already cover the state copy).
     * ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateViaModelDuplicate() {
        // Model.duplicate creates a deep copy using protected mirror internally.
        TimestampModel original = createModel("dupKey", "dupPattern", "dupRef", "dupScope");
        Model copy = Model.duplicate(original);
        assertTrue("Duplicate should be equal to original", original.equals(copy));
        assertNotSame("Duplicate should be a different instance", original, copy);
    }
}
