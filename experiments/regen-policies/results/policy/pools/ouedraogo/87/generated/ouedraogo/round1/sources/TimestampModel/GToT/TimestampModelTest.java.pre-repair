package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private TimestampModel createFilledModel() {
        TimestampModel m = new TimestampModel();
        m.setName("myKey");
        m.setDatePattern("yyyy-MM-dd");
        m.setTimeReference("contextBirth");
        m.setScopeStr("someScope");
        return m;
    }

    /* ----------------------------------------------------------------------
     * 1. makeNewInstance()
     * ---------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance_returnsNewTimestampModel() {
        TimestampModel original = new TimestampModel();
        TimestampModel newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof TimestampModel);
    }

    /* ----------------------------------------------------------------------
     * 2. mirror(Model)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMirror_copiesAllFieldsIncludingSuperName() {
        TimestampModel source = createFilledModel();

        TimestampModel target = new TimestampModel(); // empty target
        target.mirror(source); // mirror should copy everything

        // fields defined in TimestampModel
        assertEquals(source.getDatePattern(), target.getDatePattern());
        assertEquals(source.getTimeReference(), target.getTimeReference());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // field defined in NamedModel (superclass)
        assertEquals(source.getName(), target.getName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_withWrongModelType_throwsClassCastException() {
        TimestampModel tm = new TimestampModel();
        Model notATimestampModel = new Model(); // plain Model, not TimestampModel
        tm.mirror(notATimestampModel); // should fail during cast
    }

    /* ----------------------------------------------------------------------
     * 3. getKey() / setKey()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetKey_returnsName() {
        TimestampModel m = new TimestampModel();
        m.setName("myKey");
        assertEquals("myKey", m.getKey());
    }

    @Test
    public void testSetKey_setsName() {
        TimestampModel m = new TimestampModel();
        m.setKey("newKey");
        assertEquals("newKey", m.getName());
    }

    /* ----------------------------------------------------------------------
     * 4. Getter / Setter pairs
     * ---------------------------------------------------------------------- */
    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel m = new TimestampModel();
        m.setDatePattern("dd/MM/yyyy");
        assertEquals("dd/MM/yyyy", m.getDatePattern());

        // edge case: null value
        m.setDatePattern(null);
        assertNull(m.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel m = new TimestampModel();
        m.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        assertEquals(TimestampModel.CONTEXT_BIRTH, m.getTimeReference());

        // edge case: empty string
        m.setTimeReference("");
        assertEquals("", m.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel m = new TimestampModel();
        m.setScopeStr("global");
        assertEquals("global", m.getScopeStr());

        // edge case: null value
        m.setScopeStr(null);
        assertNull(m.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     * 5. equals(Object) – comprehensive scenarios
     * ---------------------------------------------------------------------- */
    @Test
    public void testEquals_sameObject_isTrue() {
        TimestampModel m = createFilledModel();
        assertTrue(m.equals(m));
    }

    @Test
    public void testEquals_null_isFalse() {
        TimestampModel m = createFilledModel();
        assertFalse(m.equals(null));
    }

    @Test
    public void testEquals_differentClass_isFalse() {
        TimestampModel m = createFilledModel();
        assertFalse(m.equals("some string"));
    }

    @Test
    public void testEquals_identicalFields_isTrue() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel(); // same values, different instance
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_differentName_isFalse() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        b.setName("differentKey");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_differentDatePattern_isFalse() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        b.setDatePattern("MM-dd-yyyy");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_differentTimeReference_isFalse() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        b.setTimeReference("someOtherReference");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_differentScopeStr_isFalse() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        b.setScopeStr("anotherScope");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_withNullFields() {
        TimestampModel a = new TimestampModel(); // all fields null
        TimestampModel b = new TimestampModel(); // all fields null
        a.setName(null);
        b.setName(null);
        assertTrue(a.equals(b));
    }

    /* ----------------------------------------------------------------------
     * 6. hashCode() – consistency with equals
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCode_equalObjects_sameHash() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentObjects_differentHash() {
        TimestampModel a = createFilledModel();
        TimestampModel b = createFilledModel();
        b.setScopeStr("differentScope");
        // Hash codes are not required to be different, but a high probability
        // that they differ when fields differ. We assert they are not equal
        // to catch obvious implementation mistakes.
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_consistencyAcrossCalls() {
        TimestampModel m = createFilledModel();
        int first = m.hashCode();
        int second = m.hashCode();
        assertEquals(first, second);
    }

    /* ----------------------------------------------------------------------
     * 7. toString() inherited – not overridden, but we can ensure it does not
     *    throw and contains class name (basic sanity check)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_doesNotThrow_andContainsClassName() {
        TimestampModel m = createFilledModel();
        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString("TimestampModel"));
    }
}
