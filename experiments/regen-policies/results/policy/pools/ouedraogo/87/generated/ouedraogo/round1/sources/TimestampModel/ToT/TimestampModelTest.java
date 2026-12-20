package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /** Helper subclass that makes the protected methods of TimestampModel accessible for testing. */
    private static class TestableTimestampModel extends TimestampModel {
        @Override
        public TimestampModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial datePattern should be null", tm.getDatePattern());

        String pattern = "yyyy-MM-dd";
        tm.setDatePattern(pattern);
        assertEquals("datePattern getter should return the value set", pattern, tm.getDatePattern());

        tm.setDatePattern(null);
        assertNull("datePattern should accept null", tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial timeReference should be null", tm.getTimeReference());

        String ref = "epoch";
        tm.setTimeReference(ref);
        assertEquals("timeReference getter should return the value set", ref, tm.getTimeReference());

        tm.setTimeReference(null);
        assertNull("timeReference should accept null", tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial scopeStr should be null", tm.getScopeStr());

        String scope = "global";
        tm.setScopeStr(scope);
        assertEquals("scopeStr getter should return the value set", scope, tm.getScopeStr());

        tm.setScopeStr(null);
        assertNull("scopeStr should accept null", tm.getScopeStr());
    }

    @Test
    public void testKeyDelegatesToName() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial name/key should be null", tm.getKey());

        String name = "myTimestamp";
        tm.setName(name);
        assertEquals("key should reflect name set via setName()", name, tm.getKey());

        String newKey = "newTimestamp";
        tm.setKey(newKey);
        assertEquals("name should reflect key set via setKey()", newKey, tm.getName());
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableTimestampModel tm = new TestableTimestampModel();
        tm.setName("original");
        tm.setDatePattern("yyyy");
        tm.setTimeReference("ref");
        tm.setScopeStr("scope");

        TimestampModel newInstance = tm.makeNewInstance();
        assertNotSame("makeNewInstance should return a new object", tm, newInstance);
        assertTrue("new instance must be of type TimestampModel", newInstance instanceof TimestampModel);

        // All fields should be null/default in the freshly created instance
        assertNull(newInstance.getName());
        assertNull(newInstance.getDatePattern());
        assertNull(newInstance.getTimeReference());
        assertNull(newInstance.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        TestableTimestampModel source = new TestableTimestampModel();
        source.setName("sourceName");
        source.setDatePattern("dd/MM/yyyy");
        source.setTimeReference("now");
        source.setScopeStr("local");

        TestableTimestampModel target = new TestableTimestampModel();
        target.setName("targetName"); // different initial value to ensure overwrite
        target.setDatePattern("oldPattern");
        target.setTimeReference("oldRef");
        target.setScopeStr("oldScope");

        target.mirror(source);

        // Verify that all fields have been copied from source
        assertEquals("name should be mirrored", source.getName(), target.getName());
        assertEquals("datePattern should be mirrored", source.getDatePattern(), target.getDatePattern());
        assertEquals("timeReference should be mirrored", source.getTimeReference(), target.getTimeReference());
        assertEquals("scopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricTransitive() {
        TimestampModel a = new TimestampModel();
        a.setName("same");
        a.setDatePattern("p1");
        a.setTimeReference("t1");
        a.setScopeStr("s1");

        TimestampModel b = new TimestampModel();
        b.setName("same");
        b.setDatePattern("p1");
        b.setTimeReference("t1");
        b.setScopeStr("s1");

        TimestampModel c = new TimestampModel();
        c.setName("same");
        c.setDatePattern("p1");
        c.setTimeReference("t1");
        c.setScopeStr("s1");

        // Reflexive
        assertTrue("object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // Transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals("hashCode must be equal for equal objects", a.hashCode(), b.hashCode());
        assertEquals("hashCode must be equal for equal objects", b.hashCode(), c.hashCode());

        // Change one field and verify inequality
        b.setScopeStr("different");
        assertFalse("objects with different scopeStr must not be equal", a.equals(b));
        // hashCodes may differ, but contract does not require they be different; we just check they are not equal in this case
        assertNotEquals("hashCode should differ after field change", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        tm.setName("name");
        tm.setDatePattern("pattern");
        tm.setTimeReference("ref");
        tm.setScopeStr("scope");

        // Comparison with null
        assertFalse("object must not be equal to null", tm.equals(null));

        // Comparison with different class
        Model otherModel = new Model() {}; // anonymous subclass of Model
        assertFalse("object must not be equal to instance of different class", tm.equals(otherModel));
    }

    @Test
    public void testEqualsConsidersSuperclassFields() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("commonName");
        tm1.setDatePattern("p");
        tm1.setTimeReference("t");
        tm1.setScopeStr("s");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("differentName"); // different name, same other fields
        tm2.setDatePattern("p");
        tm2.setTimeReference("t");
        tm2.setScopeStr("s");

        // Name is part of NamedModel's equals implementation, therefore objects must not be equal
        assertFalse("different name should make objects unequal", tm1.equals(tm2));
    }

    @Test
    public void testHashCodeConsistencyWithSuperHashCode() {
        TimestampModel tm = new TimestampModel();
        tm.setName("n");
        tm.setDatePattern("d");
        tm.setTimeReference("t");
        tm.setScopeStr("s");

        int hash1 = tm.hashCode();
        int hash2 = tm.hashCode();
        assertEquals("hashCode must be consistent across multiple calls", hash1, hash2);
    }

    @Test
    public void testToStringDoesNotThrow() {
        TimestampModel tm = new TimestampModel();
        tm.setName("test");
        // toString is inherited from Model; we only verify it does not throw and returns a non‑null string
        assertNotNull("toString should never return null", tm.toString());
    }
}
