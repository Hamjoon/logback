package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimestampModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter pairs for all mutable properties.</li>
 *   <li>Key handling (delegates to {@link NamedModel#getName}/{@link NamedModel#setName}).</li>
 *   <li>Correct behaviour of {@code makeNewInstance()} (protected).</li>
 *   <li>Correct copying performed by {@code mirror(Model)} (protected).</li>
 *   <li>Equality and hash‑code contracts, including null handling and
 *       field‑by‑field differences.</li>
 *   <li>Interaction with {@link Model#duplicate(Model)} which internally
 *       uses {@code makeNewInstance()} and {@code mirror(..)}.</li>
 * </ul>
 */
public class TimestampModelTest {

    /** Helper to invoke a protected method via reflection. */
    private Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, new Object[paramTypes.length]);
    }

    @Test
    public void testKeyDelegatesToName() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("myKey");
        assertEquals("myKey", tm.getName());
        assertEquals("myKey", tm.getKey());

        tm.setName("anotherKey");
        assertEquals("anotherKey", tm.getKey());
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getDatePattern());

        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", tm.getDatePattern());

        tm.setDatePattern(null);
        assertNull(tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getTimeReference());

        tm.setTimeReference("epoch");
        assertEquals("epoch", tm.getTimeReference());

        tm.setTimeReference("");
        assertEquals("", tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull(tm.getScopeStr());

        tm.setScopeStr("local");
        assertEquals("local", tm.getScopeStr());

        tm.setScopeStr("global");
        assertEquals("global", tm.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        TimestampModel original = new TimestampModel();
        original.setKey("orig");
        original.setDatePattern("yyyy");
        original.setTimeReference("ref");
        original.setScopeStr("scope");

        // invoke protected makeNewInstance()
        TimestampModel copy = (TimestampModel) invokeProtected(original, "makeNewInstance");

        assertNotSame(original, copy);
        // All fields should be at their default (null) because makeNewInstance only creates a new instance.
        assertNull(copy.getKey());
        assertNull(copy.getDatePattern());
        assertNull(copy.getTimeReference());
        assertNull(copy.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() throws Exception {
        TimestampModel source = new TimestampModel();
        source.setKey("sourceKey");
        source.setDatePattern("dd/MM/yyyy");
        source.setTimeReference("start");
        source.setScopeStr("session");

        TimestampModel target = new TimestampModel();
        target.setKey("targetKey"); // different initial value
        target.setDatePattern("mm-dd");
        target.setTimeReference("end");
        target.setScopeStr("global");

        // invoke protected mirror()
        invokeProtected(target, "mirror", Model.class, source.getClass());

        // After mirroring, all fields (including the name handled by super.mirror) must match the source.
        assertEquals(source.getKey(), target.getKey());
        assertEquals(source.getDatePattern(), target.getDatePattern());
        assertEquals(source.getTimeReference(), target.getTimeReference());
        assertEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testDuplicateUsesMakeNewInstanceAndMirror() {
        TimestampModel original = new TimestampModel();
        original.setKey("dupKey");
        original.setDatePattern("yyyyMMdd");
        original.setTimeReference("now");
        original.setScopeStr("app");

        Model duplicated = Model.duplicate(original);
        assertTrue(duplicated instanceof TimestampModel);
        TimestampModel copy = (TimestampModel) duplicated;

        // The duplicate should be equal but not the same instance.
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        TimestampModel a = new TimestampModel();
        a.setKey("id");
        a.setDatePattern("p1");
        a.setTimeReference("t1");
        a.setScopeStr("s1");

        TimestampModel b = new TimestampModel();
        b.setKey("id");
        b.setDatePattern("p1");
        b.setTimeReference("t1");
        b.setScopeStr("s1");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Comparison with null / different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));

        // Change each field one by one and ensure inequality
        TimestampModel modified = new TimestampModel();
        modified.setKey("id");
        modified.setDatePattern("different");
        modified.setTimeReference("t1");
        modified.setScopeStr("s1");
        assertFalse(a.equals(modified));

        modified.setDatePattern("p1");
        modified.setTimeReference("different");
        assertFalse(a.equals(modified));

        modified.setTimeReference("t1");
        modified.setScopeStr("different");
        assertFalse(a.equals(modified));

        modified.setScopeStr("s1");
        modified.setKey("differentKey");
        assertFalse(a.equals(modified));
    }

    @Test
    public void testEqualsHandlesNullFieldsGracefully() {
        TimestampModel a = new TimestampModel();
        a.setKey(null);
        a.setDatePattern(null);
        a.setTimeReference(null);
        a.setScopeStr(null);

        TimestampModel b = new TimestampModel();
        b.setKey(null);
        b.setDatePattern(null);
        b.setTimeReference(null);
        b.setScopeStr(null);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        b.setDatePattern("nonNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeConsidersAllFields() {
        TimestampModel base = new TimestampModel();
        base.setKey("k");
        base.setDatePattern("dp");
        base.setTimeReference("tr");
        base.setScopeStr("sc");

        TimestampModel variant = new TimestampModel();
        variant.setKey("k");
        variant.setDatePattern("dp");
        variant.setTimeReference("tr");
        variant.setScopeStr("sc");

        assertEquals(base.hashCode(), variant.hashCode());

        variant.setScopeStr("different");
        assertNotEquals(base.hashCode(), variant.hashCode());
    }
}
