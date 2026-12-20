package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link DefineModel}
     * visible for testing.
     */
    private static class TestableDefineModel extends DefineModel {
        @Override
        public DefineModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    /* -------------------------------------------------------------
     *  Public method tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetSetScopeStr_basic() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("myScope");
        assertEquals("myScope", dm.getScopeStr());
    }

    @Test
    public void testGetSetScopeStr_null() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr(null);
        assertNull(dm.getScopeStr());
    }

    @Test
    public void testEquals_sameObject() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("scope");
        dm.setName("name");
        dm.setClassName("class");
        assertTrue(dm.equals(dm));
    }

    @Test
    public void testEquals_null() {
        DefineModel dm = new DefineModel();
        assertFalse(dm.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        DefineModel dm = new DefineModel();
        assertFalse(dm.equals("a string"));
    }

    @Test
    public void testEquals_differentScopeStr() {
        DefineModel a = new DefineModel();
        a.setScopeStr("A");
        DefineModel b = new DefineModel();
        b.setScopeStr("B");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_sameScopeStr_andSuperFields() {
        DefineModel a = new DefineModel();
        a.setScopeStr("shared");
        a.setName("myName");
        a.setClassName("myClass");

        DefineModel b = new DefineModel();
        b.setScopeStr("shared");
        b.setName("myName");
        b.setClassName("myClass");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        // also verify hashCode equality for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_consistency() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("hashTest");
        dm.setName("hashName");
        dm.setClassName("hashClass");

        int first = dm.hashCode();
        int second = dm.hashCode();
        assertEquals(first, second);
    }

    /* -------------------------------------------------------------
     *  Protected method tests (via TestableDefineModel)
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstance_createsEmptyInstance() {
        TestableDefineModel dm = new TestableDefineModel();
        DefineModel newInstance = dm.makeNewInstance();
        assertNotNull(newInstance);
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getName());
        assertNull(newInstance.getClassName());
    }

    @Test
    public void testMirror_copiesAllRelevantFields() {
        // source model with several fields set
        DefineModel source = new DefineModel();
        source.setScopeStr("sourceScope");
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model initially empty
        TestableDefineModel target = new TestableDefineModel();

        // invoke protected mirror via the helper method
        target.invokeMirror(source);

        // verify that all fields have been copied
        assertEquals("sourceScope", target.getScopeStr());
        assertEquals("sourceName", target.getName());
        assertEquals("sourceClass", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testMirror_nullArgument_throwsNPE() {
        TestableDefineModel target = new TestableDefineModel();
        // This should throw NPE because the implementation casts the argument
        target.invokeMirror(null);
    }

    /* -------------------------------------------------------------
     *  Edge case tests for scopeStr handling
     * ------------------------------------------------------------- */

    @Test
    public void testScopeStr_emptyString() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("");
        assertEquals("", dm.getScopeStr());
    }

    @Test
    public void testScopeStr_veryLongString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longStr = sb.toString();

        DefineModel dm = new DefineModel();
        dm.setScopeStr(longStr);
        assertEquals(longStr, dm.getScopeStr());
    }

    @Test
    public void testEquals_scopeStrNullVsEmpty() {
        DefineModel a = new DefineModel();
        a.setScopeStr(null);
        DefineModel b = new DefineModel();
        b.setScopeStr("");
        // null and empty are not equal according to Objects.equals
        assertFalse(a.equals(b));
    }

    /* -------------------------------------------------------------
     *  toString() and other inherited behaviours are not overridden
     *  in DefineModel, but we can still assert they do not throw.
     * ------------------------------------------------------------- */

    @Test
    public void testToString_doesNotThrow() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("test");
        dm.setName("name");
        dm.setClassName("class");
        // Ensure toString returns a non‑null string
        assertNotNull(dm.toString());
    }
}
