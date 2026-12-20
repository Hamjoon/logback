package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class TimestampModelTest {

    /** Helper to invoke the protected makeNewInstance() method via reflection. */
    private TimestampModel invokeMakeNewInstance(TimestampModel tm) throws Exception {
        Method m = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (TimestampModel) m.invoke(tm);
    }

    @Test
    public void testGetSetDatePattern() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getDatePattern());

        String pattern = "yyyy-MM-dd HH:mm:ss";
        tm.setDatePattern(pattern);
        assertEquals(pattern, tm.getDatePattern());
    }

    @Test
    public void testGetSetTimeReference() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getTimeReference());

        String ref = TimestampModel.CONTEXT_BIRTH;
        tm.setTimeReference(ref);
        assertEquals(ref, tm.getTimeReference());
    }

    @Test
    public void testGetSetScopeStr() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getScopeStr());

        String scope = "someScope";
        tm.setScopeStr(scope);
        assertEquals(scope, tm.getScopeStr());
    }

    @Test
    public void testKeyDelegatesToName() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getKey());

        String key = "myKey";
        tm.setKey(key);
        assertEquals(key, tm.getKey());
        assertEquals(key, tm.getName());

        // change name via super method, key should reflect it
        tm.setName("newKey");
        assertEquals("newKey", tm.getKey());
    }

    @Test
    public void testEqualsAndHashCode_ReflexiveSymmetricTransitive() {
        TimestampModel a = new TimestampModel();
        a.setName("name");
        a.setDatePattern("pattern");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        TimestampModel b = new TimestampModel();
        b.setName("name");
        b.setDatePattern("pattern");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        TimestampModel c = new TimestampModel();
        c.setName("name");
        c.setDatePattern("pattern");
        c.setTimeReference("ref");
        c.setScopeStr("scope");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEquals_DifferentValues() {
        TimestampModel base = new TimestampModel();
        base.setName("base");
        base.setDatePattern("p1");
        base.setTimeReference("r1");
        base.setScopeStr("s1");

        // Different name
        TimestampModel diffName = new TimestampModel();
        diffName.setName("other");
        diffName.setDatePattern("p1");
        diffName.setTimeReference("r1");
        diffName.setScopeStr("s1");
        assertFalse(base.equals(diffName));

        // Different datePattern
        TimestampModel diffPattern = new TimestampModel();
        diffPattern.setName("base");
        diffPattern.setDatePattern("p2");
        diffPattern.setTimeReference("r1");
        diffPattern.setScopeStr("s1");
        assertFalse(base.equals(diffPattern));

        // Different timeReference
        TimestampModel diffRef = new TimestampModel();
        diffRef.setName("base");
        diffRef.setDatePattern("p1");
        diffRef.setTimeReference("r2");
        diffRef.setScopeStr("s1");
        assertFalse(base.equals(diffRef));

        // Different scopeStr
        TimestampModel diffScope = new TimestampModel();
        diffScope.setName("base");
        diffScope.setDatePattern("p1");
        diffScope.setTimeReference("r1");
        diffScope.setScopeStr("s2");
        assertFalse(base.equals(diffScope));
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse(tm.equals(null));

        // Different class (use Model directly)
        Model other = new Model();
        assertFalse(tm.equals(other));
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingName() throws Exception {
        TimestampModel source = new TimestampModel();
        source.setName("sourceName");
        source.setDatePattern("sourcePattern");
        source.setTimeReference("sourceRef");
        source.setScopeStr("sourceScope");

        TimestampModel target = new TimestampModel();
        // ensure target starts with different values
        target.setName("targetName");
        target.setDatePattern("targetPattern");
        target.setTimeReference("targetRef");
        target.setScopeStr("targetScope");

        // invoke protected mirror()
        Method mirrorMethod = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        assertEquals(source.getName(), target.getName());
        assertEquals(source.getDatePattern(), target.getDatePattern());
        assertEquals(source.getTimeReference(), target.getTimeReference());
        assertEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        TimestampModel original = new TimestampModel();
        original.setName("orig");
        original.setDatePattern("origPattern");

        TimestampModel newInstance = invokeMakeNewInstance(original);
        assertNotNull(newInstance);
        assertNotSame(original, newInstance);

        // New instance should have default (null) values, not copy from original
        assertNull(newInstance.getName());
        assertNull(newInstance.getDatePattern());
        assertNull(newInstance.getTimeReference());
        assertNull(newInstance.getScopeStr());
    }
}
