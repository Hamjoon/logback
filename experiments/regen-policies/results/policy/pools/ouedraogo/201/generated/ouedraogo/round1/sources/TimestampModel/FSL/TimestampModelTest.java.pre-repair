package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Unit tests for {@link TimestampModel}.
 *
 * These tests cover:
 * <ul>
 *   <li>Getter / Setter methods for all properties.</li>
 *   <li>Key handling (delegates to {@link NamedModel#getName()} / {@link NamedModel#setName(String)}).</li>
 *   <li>Equality and hash‑code contracts.</li>
 *   <li>Mirror behaviour (deep copy of fields).</li>
 *   <li>Factory method {@link TimestampModel#makeNewInstance()}.</li>
 * </ul>
 */
public class TimestampModelTest {

    /** Helper to create a fully populated TimestampModel instance. */
    private TimestampModel createPopulatedModel(String name,
                                                String datePattern,
                                                String timeReference,
                                                String scopeStr) {
        TimestampModel m = new TimestampModel();
        m.setKey(name);
        m.setDatePattern(datePattern);
        m.setTimeReference(timeReference);
        m.setScopeStr(scopeStr);
        return m;
    }

    @Test
    public void testGettersAndSetters() {
        TimestampModel model = new TimestampModel();

        // default values are null
        assertNull(model.getKey());
        assertNull(model.getDatePattern());
        assertNull(model.getTimeReference());
        assertNull(model.getScopeStr());

        // set values
        model.setKey("myKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference("epoch");
        model.setScopeStr("global");

        // verify getters return the same values
        assertEquals("myKey", model.getKey());
        assertEquals("myKey", model.getName()); // getKey delegates to getName()
        assertEquals("yyyy-MM-dd", model.getDatePattern());
        assertEquals("epoch", model.getTimeReference());
        assertEquals("global", model.getScopeStr());
    }

    @Test
    public void testKeyDelegation() {
        TimestampModel model = new TimestampModel();
        model.setKey("theKey");
        assertEquals("theKey", model.getKey());
        // ensure the underlying NamedModel name is the same
        assertEquals("theKey", model.getName());

        // changing the name via the super method should reflect on getKey()
        model.setName("newKey");
        assertEquals("newKey", model.getKey());
    }

    @Test
    public void testEqualsAndHashCode_SameValues() {
        TimestampModel a = createPopulatedModel("id1", "dd/MM/yyyy", "start", "local");
        TimestampModel b = createPopulatedModel("id1", "dd/MM/yyyy", "start", "local");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        TimestampModel c = createPopulatedModel("id1", "dd/MM/yyyy", "start", "local");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCode must be equal for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEquals_DifferentName() {
        TimestampModel a = createPopulatedModel("id1", "pattern", "ref", "scope");
        TimestampModel b = createPopulatedModel("id2", "pattern", "ref", "scope");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentDatePattern() {
        TimestampModel a = createPopulatedModel("id", "p1", "ref", "scope");
        TimestampModel b = createPopulatedModel("id", "p2", "ref", "scope");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentTimeReference() {
        TimestampModel a = createPopulatedModel("id", "pattern", "ref1", "scope");
        TimestampModel b = createPopulatedModel("id", "pattern", "ref2", "scope");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentScopeStr() {
        TimestampModel a = createPopulatedModel("id", "pattern", "ref", "scope1");
        TimestampModel b = createPopulatedModel("id", "pattern", "ref", "scope2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        TimestampModel model = new TimestampModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("a string"));
    }

    @Test
    public void testHashCode_ConsistentWithSuper() {
        // When all TimestampModel specific fields are null, hashCode should be based only on super.
        TimestampModel a = new TimestampModel();
        a.setKey("key");
        TimestampModel b = new TimestampModel();
        b.setKey("key");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        TimestampModel source = createPopulatedModel("srcKey", "srcPattern", "srcRef", "srcScope");
        TimestampModel target = new TimestampModel();

        // Perform mirror
        target.mirror(source);

        // Verify all fields are copied
        assertEquals(source.getKey(), target.getKey());
        assertEquals(source.getDatePattern(), target.getDatePattern());
        assertEquals(source.getTimeReference(), target.getTimeReference());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // Changing source after mirror must not affect target
        source.setKey("changedKey");
        source.setDatePattern("changedPattern");
        source.setTimeReference("changedRef");
        source.setScopeStr("changedScope");

        assertNotEquals(source.getKey(), target.getKey());
        assertNotEquals(source.getDatePattern(), target.getDatePattern());
        assertNotEquals(source.getTimeReference(), target.getTimeReference());
        assertNotEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() {
        TimestampModel original = createPopulatedModel("origKey", "origPattern", "origRef", "origScope");
        TimestampModel newInstance = original.makeNewInstance();

        // New instance must be of the same class but not the same object
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof TimestampModel);

        // All TimestampModel‑specific fields should be null in the fresh instance
        assertNull(newInstance.getKey());
        assertNull(newInstance.getDatePattern());
        assertNull(newInstance.getTimeReference());
        assertNull(newInstance.getScopeStr());

        // The super class fields (e.g., tag, lineNumber) are also null/0 by default,
        // which is the expected state for a freshly created model.
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCode_WithNullFields() {
        TimestampModel a = createPopulatedModel(null, null, null, null);
        TimestampModel b = createPopulatedModel(null, null, null, null);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change only one field to non‑null and verify inequality
        b.setDatePattern("pattern");
        assertFalse(a.equals(b));
    }
}
