package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods declared in TimestampModel (excluding inherited) */
    /* ---------------------------------------------------------------------- */
    // String getKey()
    // void setKey(String key)
    // String getDatePattern()
    // void setDatePattern(String datePattern)
    // String getTimeReference()
    // void setTimeReference(String timeReference)
    // String getScopeStr()
    // void setScopeStr(String scopeStr)
    // int hashCode()
    // boolean equals(Object obj)

    /* ---------------------------------------------------------------------- */
    /*  Basic getter / setter tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeyGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial key (name) should be null", tm.getKey());

        tm.setKey("myKey");
        assertEquals("Getter should return the value set via setter", "myKey", tm.getKey());

        // also verify that the underlying NamedModel name is the same
        assertEquals("Underlying name should match key", "myKey", tm.getName());
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getDatePattern());

        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("Date pattern should be stored correctly", "yyyy-MM-dd", tm.getDatePattern());

        // edge case: set to null
        tm.setDatePattern(null);
        assertNull("Date pattern should accept null", tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getTimeReference());

        tm.setTimeReference("epoch");
        assertEquals("Time reference should be stored correctly", "epoch", tm.getTimeReference());

        // edge case: null value
        tm.setTimeReference(null);
        assertNull("Time reference should accept null", tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getScopeStr());

        tm.setScopeStr("local");
        assertEquals("Scope string should be stored correctly", "local", tm.getScopeStr());

        // edge case: null value
        tm.setScopeStr(null);
        assertNull("Scope string should accept null", tm.getScopeStr());
    }

    /* ---------------------------------------------------------------------- */
    /*  Equality and hashCode tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameObject() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("k");
        tm.setDatePattern("p");
        tm.setTimeReference("t");
        tm.setScopeStr("s");

        assertTrue("Object should be equal to itself", tm.equals(tm));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse("Object should not be equal to null", tm.equals(null));
        assertFalse("Object should not be equal to different class", tm.equals("some string"));
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalValues() {
        TimestampModel a = new TimestampModel();
        TimestampModel b = new TimestampModel();

        // identical state
        a.setKey("key");
        a.setDatePattern("pattern");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        b.setKey("key");
        b.setDatePattern("pattern");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        assertTrue("Objects with identical fields should be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));

        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWhenOneFieldDiffers() {
        TimestampModel base = new TimestampModel();
        base.setKey("k");
        base.setDatePattern("p");
        base.setTimeReference("t");
        base.setScopeStr("s");

        // change each field one by one and verify inequality
        TimestampModel diffKey = new TimestampModel();
        diffKey.setKey("different");
        diffKey.setDatePattern("p");
        diffKey.setTimeReference("t");
        diffKey.setScopeStr("s");
        assertFalse("Different key should make objects unequal", base.equals(diffKey));

        TimestampModel diffPattern = new TimestampModel();
        diffPattern.setKey("k");
        diffPattern.setDatePattern("different");
        diffPattern.setTimeReference("t");
        diffPattern.setScopeStr("s");
        assertFalse("Different datePattern should make objects unequal", base.equals(diffPattern));

        TimestampModel diffRef = new TimestampModel();
        diffRef.setKey("k");
        diffRef.setDatePattern("p");
        diffRef.setTimeReference("different");
        diffRef.setScopeStr("s");
        assertFalse("Different timeReference should make objects unequal", base.equals(diffRef));

        TimestampModel diffScope = new TimestampModel();
        diffScope.setKey("k");
        diffScope.setDatePattern("p");
        diffScope.setTimeReference("t");
        diffScope.setScopeStr("different");
        assertFalse("Different scopeStr should make objects unequal", base.equals(diffScope));
    }

    @Test
    public void testEqualsWithNullFields() {
        TimestampModel a = new TimestampModel();
        TimestampModel b = new TimestampModel();

        // both have all fields null – should be equal
        assertTrue("Both objects with all null fields should be equal", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // set one field to non‑null in one instance
        a.setDatePattern("pattern");
        assertFalse("Objects differ when one has a non‑null field", a.equals(b));
        assertFalse("Symmetric inequality", b.equals(a));
    }

    /* ---------------------------------------------------------------------- */
    /*  Mirror method test – verifies deep copy of all mutable fields          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllFields() {
        TimestampModel source = new TimestampModel();
        source.setKey("srcKey");
        source.setDatePattern("srcPattern");
        source.setTimeReference("srcRef");
        source.setScopeStr("srcScope");

        TimestampModel target = new TimestampModel();
        // target initially has different values
        target.setKey("tgtKey");
        target.setDatePattern("tgtPattern");
        target.setTimeReference("tgtRef");
        target.setScopeStr("tgtScope");

        // Perform mirror – protected method, but accessible because test class is in same package
        target.mirror(source);

        // After mirroring, all fields must match source
        assertEquals("Key should be mirrored", source.getKey(), target.getKey());
        assertEquals("Date pattern should be mirrored", source.getDatePattern(), target.getDatePattern());
        assertEquals("Time reference should be mirrored", source.getTimeReference(), target.getTimeReference());
        assertEquals("Scope string should be mirrored", source.getScopeStr(), target.getScopeStr());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case: hashCode stability after mutation                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        TimestampModel tm = new TimestampModel();
        int hashBefore = tm.hashCode();

        tm.setKey("newKey");
        tm.setDatePattern("newPattern");
        tm.setTimeReference("newRef");
        tm.setScopeStr("newScope");

        int hashAfter = tm.hashCode();
        // It's not required that hashCode changes, but very unlikely to stay identical
        // when the underlying state changes – we assert they are not equal to catch
        // accidental constant hash implementations.
        assertNotEquals("Hash code should reflect state change", hashBefore, hashAfter);
    }
}
