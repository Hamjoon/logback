package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /* ---------------------------------------------------------------------- */
    /*  Simple getter / setter tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeyGetterSetter() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("myKey");
        assertEquals("myKey", tm.getKey());
        // also verify that the underlying name field (from NamedModel) is set
        assertEquals("myKey", tm.getName());
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        tm.setTimeReference("epoch");
        assertEquals("epoch", tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        tm.setScopeStr("local");
        assertEquals("local", tm.getScopeStr());
    }

    /* ---------------------------------------------------------------------- */
    /*  makeNewInstance – must create a fresh TimestampModel instance           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TimestampModel original = new TimestampModel();
        original.setKey("orig");
        original.setDatePattern("pattern");
        original.setTimeReference("ref");
        original.setScopeStr("scope");

        TimestampModel copy = original.makeNewInstance();

        // The copy must be a different object
        assertNotSame(original, copy);

        // All fields are initially null (makeNewInstance does not copy state)
        assertNull(copy.getKey());
        assertNull(copy.getDatePattern());
        assertNull(copy.getTimeReference());
        assertNull(copy.getScopeStr());
    }

    /* ---------------------------------------------------------------------- */
    /*  mirror – copies all fields from another TimestampModel                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllFields() {
        TimestampModel source = new TimestampModel();
        source.setKey("sourceKey");
        source.setDatePattern("yyyy/MM/dd");
        source.setTimeReference("system");
        source.setScopeStr("global");

        TimestampModel target = new TimestampModel();
        // mirror is protected, but the test class lives in the same package
        target.mirror(source);

        assertEquals("sourceKey", target.getKey());
        assertEquals("yyyy/MM/dd", target.getDatePattern());
        assertEquals("system", target.getTimeReference());
        assertEquals("global", target.getScopeStr());
    }

    /* ---------------------------------------------------------------------- */
    /*  equals & hashCode – exhaustive scenarios                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeWhenAllFieldsEqual() {
        TimestampModel a = new TimestampModel();
        a.setKey("id");
        a.setDatePattern("pattern");
        a.setTimeReference("ref");
        a.setScopeStr("scope");

        TimestampModel b = new TimestampModel();
        b.setKey("id");
        b.setDatePattern("pattern");
        b.setTimeReference("ref");
        b.setScopeStr("scope");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsIsFalseWhenAnyFieldDiffers() {
        TimestampModel base = new TimestampModel();
        base.setKey("id");
        base.setDatePattern("p1");
        base.setTimeReference("r1");
        base.setScopeStr("s1");

        // Different name
        TimestampModel diffName = new TimestampModel();
        diffName.setKey("otherId");
        diffName.setDatePattern("p1");
        diffName.setTimeReference("r1");
        diffName.setScopeStr("s1");
        assertFalse(base.equals(diffName));

        // Different datePattern
        TimestampModel diffDate = new TimestampModel();
        diffDate.setKey("id");
        diffDate.setDatePattern("p2");
        diffDate.setTimeReference("r1");
        diffDate.setScopeStr("s1");
        assertFalse(base.equals(diffDate));

        // Different timeReference
        TimestampModel diffTime = new TimestampModel();
        diffTime.setKey("id");
        diffTime.setDatePattern("p1");
        diffTime.setTimeReference("r2");
        diffTime.setScopeStr("s1");
        assertFalse(base.equals(diffTime));

        // Different scopeStr
        TimestampModel diffScope = new TimestampModel();
        diffScope.setKey("id");
        diffScope.setDatePattern("p1");
        diffScope.setTimeReference("r1");
        diffScope.setScopeStr("s2");
        assertFalse(base.equals(diffScope));
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("k");
        tm.setDatePattern("dp");
        tm.setTimeReference("tr");
        tm.setScopeStr("sc");

        // null comparison
        assertFalse(tm.equals(null));

        // Different class (Model) – should be false
        Model other = new Model();
        assertFalse(tm.equals(other));
    }

    @Test
    public void testEqualsWithAllNullableFields() {
        TimestampModel a = new TimestampModel(); // all fields null
        TimestampModel b = new TimestampModel(); // all fields null

        // Both have default null name as well
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Set only name in one instance
        a.setKey("onlyName");
        assertFalse(a.equals(b));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString / idString are inherited – we just ensure they do not throw */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInheritedToStringDoesNotThrow() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("test");
        // The concrete implementation of toString is in Model; we just verify it returns a non‑null string
        assertNotNull(tm.toString());
    }

    @Test
    public void testInheritedIdStringDoesNotThrow() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("testId");
        assertNotNull(tm.idString());
    }
}
