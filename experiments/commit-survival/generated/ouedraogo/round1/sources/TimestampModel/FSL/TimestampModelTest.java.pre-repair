package ch.qos.logback.core.model;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimestampModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter pairs for all mutable properties.</li>
 *   <li>Key handling (delegates to the {@code name} property defined in {@link NamedModel}).</li>
 *   <li>Object creation via {@code makeNewInstance()}.</li>
 *   <li>State copying via {@code mirror(Model)}.</li>
 *   <li>Equality and hash‑code contracts, including interactions with the superclass {@link NamedModel}.</li>
 * </ul>
 */
public class TimestampModelTest {

    /** Helper to build a fully populated {@link TimestampModel}. */
    private TimestampModel buildPopulatedModel() {
        TimestampModel m = new TimestampModel();
        m.setName("myKey");
        m.setDatePattern("yyyy-MM-dd");
        m.setTimeReference("START_TIME");
        m.setScopeStr("context");
        return m;
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial datePattern must be null", tm.getDatePattern());

        tm.setDatePattern("yyyy/MM/dd");
        assertEquals("yyyy/MM/dd", tm.getDatePattern());

        // change to another value
        tm.setDatePattern("dd-MM-yyyy");
        assertEquals("dd-MM-yyyy", tm.getDatePattern());

        // set back to null
        tm.setDatePattern(null);
        assertNull(tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial timeReference must be null", tm.getTimeReference());

        tm.setTimeReference("END_TIME");
        assertEquals("END_TIME", tm.getTimeReference());

        tm.setTimeReference("START_TIME");
        assertEquals("START_TIME", tm.getTimeReference());

        tm.setTimeReference(null);
        assertNull(tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("initial scopeStr must be null", tm.getScopeStr());

        tm.setScopeStr("global");
        assertEquals("global", tm.getScopeStr());

        tm.setScopeStr("local");
        assertEquals("local", tm.getScopeStr());

        tm.setScopeStr(null);
        assertNull(tm.getScopeStr());
    }

    @Test
    public void testKeyDelegatesToName() {
        TimestampModel tm = new TimestampModel();

        // default name is null
        assertNull("key (name) should be null initially", tm.getKey());

        tm.setKey("myKey");
        assertEquals("myKey", tm.getKey());
        // verify that the underlying NamedModel name really changed
        assertEquals("myKey", tm.getName());

        // change via superclass setter and verify key reflects it
        tm.setName("anotherKey");
        assertEquals("anotherKey", tm.getKey());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyObject() {
        TimestampModel prototype = new TimestampModel();
        prototype.setName("proto");
        prototype.setDatePattern("pattern");
        prototype.setTimeReference("ref");
        prototype.setScopeStr("scope");

        TimestampModel fresh = prototype.makeNewInstance();

        // New instance must be a distinct object
        assertNotSame(prototype, fresh);
        // All fields should be their default (null) values
        assertNull(fresh.getName());
        assertNull(fresh.getDatePattern());
        assertNull(fresh.getTimeReference());
        assertNull(fresh.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllStateIncludingSuperFields() {
        TimestampModel source = buildPopulatedModel();

        TimestampModel target = new TimestampModel();
        // set different initial values to ensure they are overwritten
        target.setName("different");
        target.setDatePattern("oldPattern");
        target.setTimeReference("oldRef");
        target.setScopeStr("oldScope");

        // perform the mirroring
        target.mirror(source);

        // Verify that every field now matches the source
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getDatePattern(), target.getDatePattern());
        assertEquals(source.getTimeReference(), target.getTimeReference());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // Changing source after mirroring must not affect target
        source.setName("changed");
        source.setDatePattern("changedPattern");
        source.setTimeReference("changedRef");
        source.setScopeStr("changedScope");

        assertNotEquals(source.getName(), target.getName());
        assertNotEquals(source.getDatePattern(), target.getDatePattern());
        assertNotEquals(source.getTimeReference(), target.getTimeReference());
        assertNotEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        TimestampModel a = buildPopulatedModel();
        TimestampModel b = buildPopulatedModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive (create a third identical instance)
        TimestampModel c = buildPopulatedModel();
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // Changing any property breaks equality
        b.setDatePattern("differentPattern");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Restore and change another field
        b.setDatePattern(a.getDatePattern());
        b.setScopeStr("differentScope");
        assertFalse(a.equals(b));

        // Null comparison
        assertFalse(a.equals(null));

        // Different class comparison
        Model other = new Model(); // plain Model, not a TimestampModel
        assertFalse(a.equals(other));
    }

    @Test
    public void testEqualsConsidersSuperclassNameField() {
        TimestampModel a = buildPopulatedModel();
        TimestampModel b = buildPopulatedModel();

        // Both have same name initially
        assertEquals(a.getName(), b.getName());
        assertTrue(a.equals(b));

        // Change name only (superclass field)
        b.setName("differentName");
        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    @Test
    public void testHashCodeChangesWhenSuperclassFieldChanges() {
        TimestampModel a = buildPopulatedModel();
        TimestampModel b = buildPopulatedModel();

        int originalHash = a.hashCode();
        assertEquals(originalHash, b.hashCode());

        b.setName("newName");
        assertNotEquals("Hash code must change when superclass field changes", originalHash, b.hashCode());
    }
}
