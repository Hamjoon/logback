package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /* --------------------------------------------------------------
     *  Basic getters / setters
     * ------------------------------------------------------------ */

    @Test
    public void testGetSetKey() {
        TimestampModel tm = new TimestampModel();
        // default key (name) should be null
        assertNull(tm.getKey());

        tm.setKey("myKey");
        assertEquals("myKey", tm.getKey());

        // Changing the key should reflect in the underlying NamedModel name
        tm.setName("anotherKey");
        assertEquals("anotherKey", tm.getKey());
    }

    @Test
    public void testGetSetDatePattern() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getDatePattern());

        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", tm.getDatePattern());

        // Edge case: empty string
        tm.setDatePattern("");
        assertEquals("", tm.getDatePattern());

        // Edge case: null
        tm.setDatePattern(null);
        assertNull(tm.getDatePattern());
    }

    @Test
    public void testGetSetTimeReference() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getTimeReference());

        tm.setTimeReference("contextBirth");
        assertEquals("contextBirth", tm.getTimeReference());

        // Edge case: empty string
        tm.setTimeReference("");
        assertEquals("", tm.getTimeReference());

        // Edge case: null
        tm.setTimeReference(null);
        assertNull(tm.getTimeReference());
    }

    @Test
    public void testGetSetScopeStr() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getScopeStr());

        tm.setScopeStr("LOCAL");
        assertEquals("LOCAL", tm.getScopeStr());

        // Edge case: empty string
        tm.setScopeStr("");
        assertEquals("", tm.getScopeStr());

        // Edge case: null
        tm.setScopeStr(null);
        assertNull(tm.getScopeStr());
    }

    /* --------------------------------------------------------------
     *  equals() and hashCode()
     * ------------------------------------------------------------ */

    @Test
    public void testEqualsReflexive() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("k");
        tm.setDatePattern("p");
        tm.setTimeReference("r");
        tm.setScopeStr("s");
        assertTrue(tm.equals(tm));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        TimestampModel a = new TimestampModel();
        TimestampModel b = new TimestampModel();
        TimestampModel c = new TimestampModel();

        a.setKey("k");
        a.setDatePattern("p");
        a.setTimeReference("r");
        a.setScopeStr("s");

        b.setKey("k");
        b.setDatePattern("p");
        b.setTimeReference("r");
        b.setScopeStr("s");

        c.setKey("k");
        c.setDatePattern("p");
        c.setTimeReference("r");
        c.setScopeStr("s");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse(tm.equals(null));
        assertFalse(tm.equals("some string"));
    }

    @Test
    public void testEqualsDifferentFieldValues() {
        TimestampModel base = new TimestampModel();
        base.setKey("k");
        base.setDatePattern("p");
        base.setTimeReference("r");
        base.setScopeStr("s");

        TimestampModel diffName = new TimestampModel();
        diffName.setKey("different");
        diffName.setDatePattern("p");
        diffName.setTimeReference("r");
        diffName.setScopeStr("s");
        assertFalse(base.equals(diffName));

        TimestampModel diffPattern = new TimestampModel();
        diffPattern.setKey("k");
        diffPattern.setDatePattern("different");
        diffPattern.setTimeReference("r");
        diffPattern.setScopeStr("s");
        assertFalse(base.equals(diffPattern));

        TimestampModel diffReference = new TimestampModel();
        diffReference.setKey("k");
        diffReference.setDatePattern("p");
        diffReference.setTimeReference("different");
        diffReference.setScopeStr("s");
        assertFalse(base.equals(diffReference));

        TimestampModel diffScope = new TimestampModel();
        diffScope.setKey("k");
        diffScope.setDatePattern("p");
        diffScope.setTimeReference("r");
        diffScope.setScopeStr("different");
        assertFalse(base.equals(diffScope));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        TimestampModel a = new TimestampModel();
        TimestampModel b = new TimestampModel();

        a.setKey("k");
        a.setDatePattern("p");
        a.setTimeReference("r");
        a.setScopeStr("s");

        b.setKey("k");
        b.setDatePattern("p");
        b.setTimeReference("r");
        b.setScopeStr("s");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field and ensure hash codes diverge
        a.setScopeStr("changed");
        assertNotEquals(a, b);
        // Not required to be different, but very likely; we assert inequality of hashCodes only when objects are not equal
        if (!a.equals(b)) {
            assertNotEquals(a.hashCode(), b.hashCode());
        }
    }

    /* --------------------------------------------------------------
     *  Model duplication (mirror) behaviour
     * ------------------------------------------------------------ */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        TimestampModel original = new TimestampModel();
        original.setKey("dupKey");
        original.setDatePattern("yyyy/MM/dd");
        original.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        original.setScopeStr("GLOBAL");

        Model copyModel = Model.duplicate(original);
        assertTrue(copyModel instanceof TimestampModel);
        TimestampModel copy = (TimestampModel) copyModel;

        // Verify fields are equal
        assertEquals(original.getKey(), copy.getKey());
        assertEquals(original.getDatePattern(), copy.getDatePattern());
        assertEquals(original.getTimeReference(), copy.getTimeReference());
        assertEquals(original.getScopeStr(), copy.getScopeStr());

        // Verify they are distinct objects
        assertNotSame(original, copy);

        // Changing the copy must not affect the original (deep copy semantics)
        copy.setKey("newKey");
        copy.setDatePattern("MM-dd-yyyy");
        copy.setTimeReference(null);
        copy.setScopeStr(null);

        assertNotEquals(original.getKey(), copy.getKey());
        assertNotEquals(original.getDatePattern(), copy.getDatePattern());
        assertNotEquals(original.getTimeReference(), copy.getTimeReference());
        assertNotEquals(original.getScopeStr(), copy.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingInheritedName() {
        TimestampModel src = new TimestampModel();
        src.setKey("srcKey");
        src.setDatePattern("srcPattern");
        src.setTimeReference("srcRef");
        src.setScopeStr("srcScope");

        TimestampModel dest = new TimestampModel();
        // Ensure dest starts with different values
        dest.setKey("destKey");
        dest.setDatePattern("destPattern");
        dest.setTimeReference("destRef");
        dest.setScopeStr("destScope");

        // Use Model.duplicate to invoke protected mirror indirectly
        Model duplicated = Model.duplicate(src);
        assertTrue(duplicated instanceof TimestampModel);
        TimestampModel duplicatedTm = (TimestampModel) duplicated;

        // Verify duplicated instance matches source
        assertEquals(src.getKey(), duplicatedTm.getKey());
        assertEquals(src.getDatePattern(), duplicatedTm.getDatePattern());
        assertEquals(src.getTimeReference(), duplicatedTm.getTimeReference());
        assertEquals(src.getScopeStr(), duplicatedTm.getScopeStr());
    }

    /* --------------------------------------------------------------
     *  Edge Cases for large / unusual strings
     * ------------------------------------------------------------ */

    @Test
    public void testLargeStringValues() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a' + (i % 26));
        }
        String hugeString = sb.toString();

        TimestampModel tm = new TimestampModel();
        tm.setDatePattern(hugeString);
        tm.setTimeReference(hugeString);
        tm.setScopeStr(hugeString);
        tm.setKey(hugeString);

        assertEquals(hugeString, tm.getDatePattern());
        assertEquals(hugeString, tm.getTimeReference());
        assertEquals(hugeString, tm.getScopeStr());
        assertEquals(hugeString, tm.getKey());

        // Equality with another instance having the same huge strings
        TimestampModel other = new TimestampModel();
        other.setDatePattern(hugeString);
        other.setTimeReference(hugeString);
        other.setScopeStr(hugeString);
        other.setKey(hugeString);

        assertEquals(tm, other);
        assertEquals(tm.hashCode(), other.hashCode());
    }
}
