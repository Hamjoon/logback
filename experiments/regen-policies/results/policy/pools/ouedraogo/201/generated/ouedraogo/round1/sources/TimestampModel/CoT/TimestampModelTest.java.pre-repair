package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /** Helper to create a fully‑populated TimestampModel */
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

    /* --------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted from the source)            */
    /* --------------------------------------------------------------------- */
    // public String getKey()
    // public void setKey(String key)
    // public String getDatePattern()
    // public void setDatePattern(String datePattern)
    // public String getTimeReference()
    // public void setTimeReference(String timeReference)
    // public String getScopeStr()
    // public void setScopeStr(String scopeStr)
    // public int hashCode()
    // public boolean equals(Object obj)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultValues() {
        TimestampModel tm = new TimestampModel();
        assertNull("key (name) should be null by default", tm.getKey());
        assertNull("datePattern should be null by default", tm.getDatePattern());
        assertNull("timeReference should be null by default", tm.getTimeReference());
        assertNull("scopeStr should be null by default", tm.getScopeStr());
    }

    @Test
    public void testSetAndGetKey() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("myKey");
        assertEquals("myKey", tm.getKey());

        // also verify that the underlying NamedModel name changes
        assertEquals("myKey", tm.getName());
    }

    @Test
    public void testSetAndGetDatePattern() {
        TimestampModel tm = new TimestampModel();
        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", tm.getDatePattern());
    }

    @Test
    public void testSetAndGetTimeReference() {
        TimestampModel tm = new TimestampModel();
        tm.setTimeReference("contextBirth");
        assertEquals("contextBirth", tm.getTimeReference());
    }

    @Test
    public void testSetAndGetScopeStr() {
        TimestampModel tm = new TimestampModel();
        tm.setScopeStr("LOCAL");
        assertEquals("LOCAL", tm.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCode_SameContent() {
        TimestampModel a = createModel("key1", "yyyy", "ref", "scope");
        TimestampModel b = createModel("key1", "yyyy", "ref", "scope");

        assertTrue("Objects with same content must be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_SameInstance() {
        TimestampModel tm = new TimestampModel();
        assertTrue("Object must be equal to itself", tm.equals(tm));
    }

    @Test
    public void testEquals_Null() {
        TimestampModel tm = new TimestampModel();
        assertFalse("Object must not be equal to null", tm.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse("Object must not be equal to an instance of another class",
                tm.equals("some string"));
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case and null‑handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_AllFieldsNull() {
        TimestampModel a = new TimestampModel(); // all fields default to null
        TimestampModel b = new TimestampModel();

        assertTrue("Both objects have all null fields → should be equal", a.equals(b));
        assertEquals("Hash codes must match when all fields are null",
                a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentDatePattern() {
        TimestampModel a = createModel("k", "patternA", "ref", "scope");
        TimestampModel b = createModel("k", "patternB", "ref", "scope");

        assertFalse("Different datePattern must break equality", a.equals(b));
    }

    @Test
    public void testEquals_DifferentTimeReference() {
        TimestampModel a = createModel("k", "pat", "refA", "scope");
        TimestampModel b = createModel("k", "pat", "refB", "scope");

        assertFalse("Different timeReference must break equality", a.equals(b));
    }

    @Test
    public void testEquals_DifferentScopeStr() {
        TimestampModel a = createModel("k", "pat", "ref", "scopeA");
        TimestampModel b = createModel("k", "pat", "ref", "scopeB");

        assertFalse("Different scopeStr must break equality", a.equals(b));
    }

    @Test
    public void testSetKey_NullAndEmpty() {
        TimestampModel tm = new TimestampModel();

        tm.setKey(null);
        assertNull("Key may be set to null", tm.getKey());

        tm.setKey("");
        assertEquals("Key may be set to empty string", "", tm.getKey());
    }

    @Test
    public void testHashCode_Consistency() {
        TimestampModel tm = createModel("k", "p", "r", "s");
        int first = tm.hashCode();
        int second = tm.hashCode();
        assertEquals("Repeated hashCode calls must return same value", first, second);
    }

    @Test
    public void testHashCode_NullFieldsDoNotThrow() {
        TimestampModel tm = new TimestampModel(); // all fields null
        // simply invoking hashCode should not throw NPE
        int hash = tm.hashCode();
        // No specific value is required; just ensure it is computed
        assertThat(hash, any(Integer.class));
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Mirror functionality is protected – not directly testable here */
    /* --------------------------------------------------------------------- */
}
