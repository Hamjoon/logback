package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefineModel}.
 * Covers getters/setters, makeNewInstance, mirror, equals and hashCode.
 */
public class DefineModelTest {

    /**
     * Verify basic getter / setter for the {@code scopeStr} property.
     */
    @Test
    public void testScopeStrGetterSetter() {
        DefineModel dm = new DefineModel();

        // default is null
        assertNull(dm.getScopeStr());

        dm.setScopeStr("global");
        assertEquals("global", dm.getScopeStr());

        dm.setScopeStr(null);
        assertNull(dm.getScopeStr());

        dm.setScopeStr("");
        assertEquals("", dm.getScopeStr());
    }

    /**
     * makeNewInstance must return a fresh {@link DefineModel} instance
     * that is not the same object and whose fields are all null / default.
     */
    @Test
    public void testMakeNewInstance() {
        DefineModel original = new DefineModel();
        original.setScopeStr("foo");
        original.setName("myName");
        original.setClassName("my.Class");
        original.setTag("myTag");
        original.setLineNumber(123);

        DefineModel copy = original.makeNewInstance();

        // Different object
        assertNotSame(original, copy);

        // All fields should be at their default (null / 0)
        assertNull(copy.getScopeStr());
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
    }

    /**
     * mirror should copy both the super‑class state and the {@code scopeStr}
     * from the source model to the target model.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with a bunch of values
        DefineModel source = new DefineModel();
        source.setScopeStr("sourceScope");
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model with different initial values
        DefineModel target = new DefineModel();
        target.setScopeStr("targetScope");
        target.setName("targetName");
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);

        // Perform the mirroring
        target.mirror(source);

        // Verify that every field now matches the source
        assertEquals("sourceScope", target.getScopeStr());
        assertEquals("sourceName", target.getName());
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    /**
     * Equality contract tests:
     *  - reflexive, symmetric, transitive
     *  - comparison with null and different class
     *  - equality depends on both super‑class fields and {@code scopeStr}
     */
    @Test
    public void testEqualsAndHashCode() {
        DefineModel a = new DefineModel();
        a.setScopeStr("alpha");
        a.setName("name");
        a.setClassName("cls");
        a.setTag("tag");
        a.setLineNumber(1);

        DefineModel b = new DefineModel();
        b.setScopeStr("alpha");
        b.setName("name");
        b.setClassName("cls");
        b.setTag("tag");
        b.setLineNumber(1);

        DefineModel c = new DefineModel();
        c.setScopeStr("alpha");
        c.setName("name");
        c.setClassName("cls");
        c.setTag("tag");
        c.setLineNumber(1);

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // Inequality when scopeStr differs
        DefineModel d = new DefineModel();
        d.setScopeStr("different");
        d.setName("name");
        d.setClassName("cls");
        d.setTag("tag");
        d.setLineNumber(1);
        assertFalse(a.equals(d));

        // Inequality when a super‑class field differs (name)
        DefineModel e = new DefineModel();
        e.setScopeStr("alpha");
        e.setName("otherName");
        e.setClassName("cls");
        e.setTag("tag");
        e.setLineNumber(1);
        assertFalse(a.equals(e));

        // Comparison with null
        assertFalse(a.equals(null));

        // Comparison with different class
        ComponentModel otherClass = new ComponentModel();
        assertFalse(a.equals(otherClass));
    }

    /**
     * Verify that hashCode takes the {@code scopeStr} into account
     * (different scopeStr → different hashCode, when other fields are equal).
     */
    @Test
    public void testHashCodeDiffersWhenScopeStrDiffers() {
        DefineModel x = new DefineModel();
        x.setScopeStr("one");
        x.setName("n");
        x.setClassName("c");
        x.setTag("t");
        x.setLineNumber(5);

        DefineModel y = new DefineModel();
        y.setScopeStr("two"); // different
        y.setName("n");
        y.setClassName("c");
        y.setTag("t");
        y.setLineNumber(5);

        // Not equal → hashCodes should (most likely) differ
        assertFalse(x.equals(y));
        // It's legal for hash codes to collide, but a difference gives stronger confidence
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    /**
     * Ensure that modifying the {@code scopeStr} after an equality check
     * changes the result of equals / hashCode.
     */
    @Test
    public void testMutableScopeStrAffectsEquality() {
        DefineModel first = new DefineModel();
        first.setScopeStr("initial");
        first.setName("n");
        first.setClassName("c");

        DefineModel second = new DefineModel();
        second.setScopeStr("initial");
        second.setName("n");
        second.setClassName("c");

        assertTrue(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());

        // Mutate one instance
        second.setScopeStr("changed");

        assertFalse(first.equals(second));
        assertNotEquals(first.hashCode(), second.hashCode());
    }
}
