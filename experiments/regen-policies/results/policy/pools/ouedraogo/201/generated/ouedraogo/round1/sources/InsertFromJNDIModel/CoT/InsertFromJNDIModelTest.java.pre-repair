package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /* ----------------------------------------------------------------------
     * Helper subclass to expose protected members (makeNewInstance, mirror)
     * ---------------------------------------------------------------------- */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        @Override
        public InsertFromJNDIModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void invokeMirror(InsertFromJNDIModel other) {
            super.mirror(other);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Basic getter / setter tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertNull(m.getScopeStr());
        m.setScopeStr("application");
        assertEquals("application", m.getScopeStr());

        // edge case: set to null again
        m.setScopeStr(null);
        assertNull(m.getScopeStr());
    }

    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertNull(m.getAs());
        m.setAs("myVar");
        assertEquals("myVar", m.getAs());

        // edge case: empty string
        m.setAs("");
        assertEquals("", m.getAs());

        // edge case: null
        m.setAs(null);
        assertNull(m.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertNull(m.getEnvEntryName());
        m.setEnvEntryName("java:comp/env/jdbc/MyDS");
        assertEquals("java:comp/env/jdbc/MyDS", m.getEnvEntryName());

        // edge case: empty string
        m.setEnvEntryName("");
        assertEquals("", m.getEnvEntryName());

        // edge case: null
        m.setEnvEntryName(null);
        assertNull(m.getEnvEntryName());
    }

    /* ----------------------------------------------------------------------
     * 2. equals() contract tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsSameObject() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertTrue(m.equals(m));
    }

    @Test
    public void testEqualsNull() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertFalse(m.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        assertFalse(m.equals("some string"));
    }

    @Test
    public void testEqualsAllFieldsEqual() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        a.setAs("var");
        a.setEnvEntryName("entry");
        a.setScopeStr("scope");

        b.setAs("var");
        b.setEnvEntryName("entry");
        b.setScopeStr("scope");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullFields() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // both have all fields null – should be equal
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // one field differs (null vs non‑null)
        a.setAs("x");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsDifferentValues() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        a.setAs("a");
        a.setEnvEntryName("env");
        a.setScopeStr("s1");

        b.setAs("b");               // different
        b.setEnvEntryName("env");
        b.setScopeStr("s1");

        assertFalse(a.equals(b));
    }

    /* ----------------------------------------------------------------------
     * 3. hashCode consistency tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistency() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        int first = m.hashCode();
        int second = m.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCodeEqualityWithEqualObjects() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        a.setAs("same");
        a.setEnvEntryName("same");
        a.setScopeStr("same");

        b.setAs("same");
        b.setEnvEntryName("same");
        b.setScopeStr("same");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* ----------------------------------------------------------------------
     * 4. Model.duplicate() – creates a shallow copy that must be equal
     * ---------------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualObject() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dup");
        original.setEnvEntryName("dupEntry");
        original.setScopeStr("dupScope");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));
        assertEquals(original.hashCode(), copy.hashCode());

        // verify that the copy is indeed an InsertFromJNDIModel
        assertTrue(copy instanceof InsertFromJNDIModel);
    }

    /* ----------------------------------------------------------------------
     * 5. mirror() – protected method copies all fields from another instance
     * ---------------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllFields() {
        TestableInsertFromJNDIModel source = new TestableInsertFromJNDIModel();
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEntry");
        source.setScopeStr("sourceScope");

        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();
        // ensure target starts with different values (or null)
        target.setAs("targetAs");
        target.setEnvEntryName(null);
        target.setScopeStr("differentScope");

        // invoke the protected mirror method
        target.invokeMirror(source);

        // after mirroring, all fields must match the source
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     * 6. makeNewInstance() – should produce a fresh InsertFromJNDIModel
     * ---------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableInsertFromJNDIModel prototype = new TestableInsertFromJNDIModel();
        prototype.setAs("proto");
        prototype.setEnvEntryName("protoEntry");
        prototype.setScopeStr("protoScope");

        InsertFromJNDIModel fresh = prototype.makeNewInstance();

        assertNotSame(prototype, fresh);
        // a fresh instance has all fields null (default state)
        assertNull(fresh.getAs());
        assertNull(fresh.getEnvEntryName());
        assertNull(fresh.getScopeStr());
    }
}
