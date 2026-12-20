package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /* -------------------------------------------------------------
     * Helper method to create a fully populated DefineModel instance
     * ------------------------------------------------------------- */
    private DefineModel createPopulatedModel() {
        DefineModel dm = new DefineModel();
        // NamedComponentModel properties
        dm.setName("myDefine");
        dm.setClassName("com.example.MyClass");
        dm.setTag("defineTag");
        dm.setLineNumber(42);
        // DefineModel specific property
        dm.setScopeStr("application");
        // add a dummy sub‑model to exercise Model behaviour (optional)
        dm.addSubModel(new Model() {{ /* anonymous Model – no extra behaviour */ }});
        return dm;
    }

    /* -------------------------------------------------------------
     * 1. getScopeStr / setScopeStr
     * ------------------------------------------------------------- */
    @Test
    public void testScopeStrGetterSetter() {
        DefineModel dm = new DefineModel();

        // default is null
        assertNull(dm.getScopeStr());

        // set a value and read it back
        dm.setScopeStr("session");
        assertEquals("session", dm.getScopeStr());

        // change to another value
        dm.setScopeStr(null);
        assertNull(dm.getScopeStr());
    }

    /* -------------------------------------------------------------
     * 2. makeNewInstance – must create a fresh DefineModel with default state
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesIndependentObject() {
        DefineModel original = createPopulatedModel();

        DefineModel copy = original.makeNewInstance(); // protected, but accessible within same package
        assertNotSame(original, copy);

        // all fields should be their defaults (null / 0) because makeNewInstance does not copy state
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertNull(copy.getScopeStr());
        assertTrue(copy.getSubModels().isEmpty());
    }

    /* -------------------------------------------------------------
     * 3. mirror – should copy both inherited and own fields
     * ------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        DefineModel source = createPopulatedModel();
        DefineModel target = new DefineModel();

        // before mirroring target is empty
        assertNull(target.getName());
        assertNull(target.getScopeStr());

        // invoke mirror (protected, same package)
        target.mirror(source);

        // verify inherited fields
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        // verify own field
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // sub‑models list should be shallow‑copied (same reference list content)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        // the concrete sub‑model objects are the same instances (Model.mirror does not deep‑clone)
        assertSame(source.getSubModels().get(0), target.getSubModels().get(0));
    }

    /* -------------------------------------------------------------
     * 4. equals – contract verification
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeContract() {
        DefineModel a = createPopulatedModel();
        DefineModel b = createPopulatedModel();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        DefineModel c = createPopulatedModel();
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency
        assertTrue(a.equals(b));
        assertTrue(a.equals(b));

        // null comparison
        assertFalse(a.equals(null));

        // different class
        assertFalse(a.equals(new ComponentModel()));

        // different scopeStr
        b.setScopeStr("different");
        assertFalse(a.equals(b));

        // hashCode consistency with equals
        DefineModel d = createPopulatedModel();
        assertEquals(a.hashCode(), d.hashCode());
        d.setScopeStr("changed");
        assertNotEquals(a.hashCode(), d.hashCode());
    }

    /* -------------------------------------------------------------
     * 5. hashCode – stability across multiple invocations when object is unchanged
     * ------------------------------------------------------------- */
    @Test
    public void testHashCodeStability() {
        DefineModel dm = createPopulatedModel();
        int firstHash = dm.hashCode();
        int secondHash = dm.hashCode();
        assertEquals(firstHash, secondHash);

        // after mutating a relevant field, hashCode must change
        dm.setScopeStr("newScope");
        assertNotEquals(firstHash, dm.hashCode());
    }

    /* -------------------------------------------------------------
     * 6. toString sanity check (inherited) – should not throw and contain class name
     * ------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        DefineModel dm = new DefineModel();
        String s = dm.toString();
        assertNotNull(s);
        assertThat(s, containsString(DefineModel.class.getSimpleName()));
    }
}
