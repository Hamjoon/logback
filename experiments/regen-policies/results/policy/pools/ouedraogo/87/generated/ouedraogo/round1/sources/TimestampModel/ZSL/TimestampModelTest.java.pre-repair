package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * JUnit4 test suite for {@link TimestampModel}.
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behavior (including {@code getKey}/{@code setKey})</li>
 *   <li>{@code equals} and {@code hashCode} contracts</li>
 *   <li>Protected {@code makeNewInstance} and {@code mirror} methods via reflection</li>
 *   <li>Inheritance aspects inherited from {@link NamedModel}</li>
 * </ul>
 */
public class TimestampModelTest {

    /**
     * Helper to invoke the protected {@code makeNewInstance} method via reflection.
     */
    private TimestampModel invokeMakeNewInstance(TimestampModel caller) throws Exception {
        Method m = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (TimestampModel) m.invoke(caller);
    }

    /**
     * Helper to invoke the protected {@code mirror} method via reflection.
     */
    private void invokeMirror(TimestampModel target, Model source) throws Exception {
        Method m = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        m.setAccessible(true);
        m.invoke(target, source);
    }

    @Test
    public void testGettersAndSetters() {
        TimestampModel tm = new TimestampModel();

        // default values should be null
        assertNull(tm.getDatePattern());
        assertNull(tm.getTimeReference());
        assertNull(tm.getScopeStr());
        assertNull(tm.getKey());

        // set and retrieve values
        tm.setDatePattern("yyyy-MM-dd");
        tm.setTimeReference("contextBirth");
        tm.setScopeStr("myScope");
        tm.setKey("myKey");

        assertEquals("yyyy-MM-dd", tm.getDatePattern());
        assertEquals("contextBirth", tm.getTimeReference());
        assertEquals("myScope", tm.getScopeStr());
        assertEquals("myKey", tm.getKey());

        // verify that setKey really delegates to setName (inherited)
        assertEquals("myKey", tm.getName());
    }

    @Test
    public void testEqualsAndHashCode_SameValues() throws Exception {
        TimestampModel a = new TimestampModel();
        a.setName("id1");
        a.setDatePattern("yyyy");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        TimestampModel b = new TimestampModel();
        b.setName("id1");
        b.setDatePattern("yyyy");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        // Objects with identical state must be equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // hashCode must be identical for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentName() {
        TimestampModel a = new TimestampModel();
        a.setName("id1");
        a.setDatePattern("yyyy");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        TimestampModel b = new TimestampModel();
        b.setName("different");
        b.setDatePattern("yyyy");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentFields() {
        TimestampModel a = new TimestampModel();
        a.setName("id");
        a.setDatePattern("yyyy");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        TimestampModel b = new TimestampModel();
        b.setName("id");
        b.setDatePattern("dd-MM");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        assertFalse(a.equals(b));

        b.setDatePattern("yyyy");
        b.setTimeReference("otherRef");
        assertFalse(a.equals(b));

        b.setTimeReference("ref");
        b.setScopeStr("otherScope");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse(tm.equals(null));
        assertFalse(tm.equals("a string"));
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        TimestampModel original = new TimestampModel();
        original.setName("original");
        original.setDatePattern("pattern");

        TimestampModel copy = invokeMakeNewInstance(original);

        assertNotNull(copy);
        assertNotSame(original, copy);
        // By default a fresh instance has no state copied; we only test the creation here.
        assertNull(copy.getName());
        assertNull(copy.getDatePattern());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() throws Exception {
        // Prepare source with full state
        TimestampModel source = new TimestampModel();
        source.setName("sourceName");
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        source.setScopeStr("global");

        // Create a fresh target via makeNewInstance
        TimestampModel target = invokeMakeNewInstance(source);
        // Ensure target is empty before mirroring
        assertNull(target.getName());
        assertNull(target.getDatePattern());
        assertNull(target.getTimeReference());
        assertNull(target.getScopeStr());

        // Perform mirroring
        invokeMirror(target, source);

        // Verify that all fields, including the inherited name, were copied
        assertEquals("sourceName", target.getName());
        assertEquals("yyyy-MM-dd", target.getDatePattern());
        assertEquals(TimestampModel.CONTEXT_BIRTH, target.getTimeReference());
        assertEquals("global", target.getScopeStr());

        // The target should now be equal to the source (all fields match)
        assertTrue(source.equals(target));
        assertTrue(target.equals(source));
        assertEquals(source.hashCode(), target.hashCode());
    }

    @Test
    public void testMirrorDoesNotAffectUnrelatedTargetFields() throws Exception {
        TimestampModel source = new TimestampModel();
        source.setName("src");
        source.setDatePattern("srcPattern");

        TimestampModel target = new TimestampModel();
        target.setName("tgt");
        target.setDatePattern("tgtPattern");
        target.setTimeReference("tgtRef");
        target.setScopeStr("tgtScope");

        // Mirror source onto target
        invokeMirror(target, source);

        // Fields present in source must be overwritten
        assertEquals("src", target.getName());
        assertEquals("srcPattern", target.getDatePattern());

        // Fields not present in source (null) should become null in target
        assertNull(target.getTimeReference());
        assertNull(target.getScopeStr());
    }

    @Test
    public void testHashCodeConsistencyAfterStateChange() {
        TimestampModel tm = new TimestampModel();
        int initialHash = tm.hashCode();

        tm.setName("name");
        tm.setDatePattern("pattern");
        tm.setTimeReference("ref");
        tm.setScopeStr("scope");

        // Changing state should change hashCode (not required by contract but typical)
        int changedHash = tm.hashCode();
        assertNotEquals(initialHash, changedHash);
    }
}
