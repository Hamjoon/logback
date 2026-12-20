package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial datePattern should be null", tm.getDatePattern());

        String pattern = "yyyy-MM-dd HH:mm:ss";
        tm.setDatePattern(pattern);
        assertEquals("Getter should return the value set by setter", pattern, tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial timeReference should be null", tm.getTimeReference());

        String ref = TimestampModel.CONTEXT_BIRTH;
        tm.setTimeReference(ref);
        assertEquals("Getter should return the value set by setter", ref, tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial scopeStr should be null", tm.getScopeStr());

        String scope = "someScope";
        tm.setScopeStr(scope);
        assertEquals("Getter should return the value set by setter", scope, tm.getScopeStr());
    }

    @Test
    public void testKeyDelegatesToName() {
        TimestampModel tm = new TimestampModel();

        // Initially both are null
        assertNull(tm.getKey());
        assertNull(tm.getName());

        String key = "myTimestamp";
        tm.setKey(key);
        assertEquals("setKey should delegate to setName", key, tm.getName());
        assertEquals("getKey should delegate to getName", key, tm.getKey());

        // Change via setName and verify getKey reflects it
        tm.setName("anotherKey");
        assertEquals("getKey should reflect changes made via setName", "anotherKey", tm.getKey());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() {
        TimestampModel tm = new TimestampModel();
        tm.setName("original");
        tm.setDatePattern("pattern");
        tm.setTimeReference("ref");
        tm.setScopeStr("scope");

        TimestampModel newInstance = tm.makeNewInstance();
        assertNotSame("makeNewInstance should return a different object", tm, newInstance);
        assertTrue("New instance should be of type TimestampModel", newInstance instanceof TimestampModel);

        // All fields should be null/empty because the constructor does not copy any state
        assertNull(newInstance.getName());
        assertNull(newInstance.getDatePattern());
        assertNull(newInstance.getTimeReference());
        assertNull(newInstance.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuper() {
        TimestampModel source = new TimestampModel();
        source.setName("sourceName");
        source.setDatePattern("yyyy/MM/dd");
        source.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        source.setScopeStr("sourceScope");

        TimestampModel target = new TimestampModel();
        // Ensure target starts with different values
        target.setName("targetName");
        target.setDatePattern("dd-MM-yyyy");
        target.setTimeReference("otherRef");
        target.setScopeStr("targetScope");

        // Perform mirroring
        target.mirror(source);

        // Verify that all fields now match the source
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("DatePattern should be mirrored", source.getDatePattern(), target.getDatePattern());
        assertEquals("TimeReference should be mirrored", source.getTimeReference(), target.getTimeReference());
        assertEquals("ScopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodePositive() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("sameName");
        tm1.setDatePattern("pattern");
        tm1.setTimeReference("ref");
        tm1.setScopeStr("scope");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("sameName");
        tm2.setDatePattern("pattern");
        tm2.setTimeReference("ref");
        tm2.setScopeStr("scope");

        assertTrue("Objects with same state should be equal", tm1.equals(tm2));
        assertTrue("Equality should be symmetric", tm2.equals(tm1));
        assertEquals("Equal objects must have same hashCode", tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testEqualsNegativeDifferentName() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("name1");
        tm1.setDatePattern("pattern");
        tm1.setTimeReference("ref");
        tm1.setScopeStr("scope");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("name2"); // different name
        tm2.setDatePattern("pattern");
        tm2.setTimeReference("ref");
        tm2.setScopeStr("scope");

        assertFalse("Objects with different name should not be equal", tm1.equals(tm2));
    }

    @Test
    public void testEqualsNegativeDifferentDatePattern() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("name");
        tm1.setDatePattern("pattern1");
        tm1.setTimeReference("ref");
        tm1.setScopeStr("scope");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("name");
        tm2.setDatePattern("pattern2"); // different pattern
        tm2.setTimeReference("ref");
        tm2.setScopeStr("scope");

        assertFalse("Objects with different datePattern should not be equal", tm1.equals(tm2));
    }

    @Test
    public void testEqualsNegativeDifferentTimeReference() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("name");
        tm1.setDatePattern("pattern");
        tm1.setTimeReference("ref1");
        tm1.setScopeStr("scope");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("name");
        tm2.setDatePattern("pattern");
        tm2.setTimeReference("ref2"); // different reference
        tm2.setScopeStr("scope");

        assertFalse("Objects with different timeReference should not be equal", tm1.equals(tm2));
    }

    @Test
    public void testEqualsNegativeDifferentScopeStr() {
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("name");
        tm1.setDatePattern("pattern");
        tm1.setTimeReference("ref");
        tm1.setScopeStr("scope1");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("name");
        tm2.setDatePattern("pattern");
        tm2.setTimeReference("ref");
        tm2.setScopeStr("scope2"); // different scope

        assertFalse("Objects with different scopeStr should not be equal", tm1.equals(tm2));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse("Object should not be equal to null", tm.equals(null));
        assertFalse("Object should not be equal to an instance of a different class", tm.equals("some string"));
    }

    @Test
    public void testHashCodeConsistencyWithSuperImplementation() {
        // Since we cannot inspect NamedModel's hashCode directly, we ensure that
        // two objects that are equal (including super fields) produce the same hash.
        TimestampModel tm1 = new TimestampModel();
        tm1.setName("superName");
        tm1.setDatePattern("p1");
        tm1.setTimeReference("r1");
        tm1.setScopeStr("s1");

        TimestampModel tm2 = new TimestampModel();
        tm2.setName("superName");
        tm2.setDatePattern("p1");
        tm2.setTimeReference("r1");
        tm2.setScopeStr("s1");

        assertEquals("Hash codes must be equal for equal objects", tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testToStringDoesNotThrow() {
        TimestampModel tm = new TimestampModel();
        tm.setName("name");
        tm.setDatePattern("pattern");
        tm.setTimeReference("ref");
        tm.setScopeStr("scope");

        // The toString method is inherited from Model; we only verify that it returns a non‑null string.
        String representation = tm.toString();
        assertNotNull("toString should never return null", representation);
        // Basic sanity check that the string contains the class name
        assertThat(representation, containsString("TimestampModel"));
    }
}
