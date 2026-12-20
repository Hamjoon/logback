package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link InsertFromJNDIModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public getters and setters.</li>
 *   <li>equals() / hashCode() contract, including null handling and type mismatches.</li>
 *   <li>Model.duplicate() – which internally uses the protected {@code makeNewInstance} and {@code mirror}.</li>
 *   <li>Direct invocation of the protected {@code mirror} method via a lightweight test subclass.</li>
 * </ul>
 */
public class InsertFromJNDIModelTest {

    /** Simple subclass that exposes the protected {@code mirror} method for testing. */
    private static class MirrorableInsertFromJNDIModel extends InsertFromJNDIModel {
        void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    // -----------------------------------------------------------------------
    // 1. Getter / Setter tests
    // -----------------------------------------------------------------------

    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getScopeStr());

        model.setScopeStr("application");
        assertEquals("application", model.getScopeStr());

        // Setting to null again should be allowed
        model.setScopeStr(null);
        assertNull(model.getScopeStr());
    }

    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getAs());

        model.setAs("myVar");
        assertEquals("myVar", model.getAs());

        model.setAs(null);
        assertNull(model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getEnvEntryName());

        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());

        model.setEnvEntryName(null);
        assertNull(model.getEnvEntryName());
    }

    // -----------------------------------------------------------------------
    // 2. equals() / hashCode() contract
    // -----------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCode_SameValues() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        m1.setAs("a");
        m1.setEnvEntryName("e");
        m1.setScopeStr("s");
        m1.setTag("tag");
        m1.setLineNumber(10);
        // add a dummy sub‑model to verify that super fields are also considered
        Model sub = new Model();
        m1.addSubModel(sub);

        InsertFromJNDIModel m2 = new InsertFromJNDIModel();
        m2.setAs("a");
        m2.setEnvEntryName("e");
        m2.setScopeStr("s");
        m2.setTag("tag");
        m2.setLineNumber(10);
        m2.addSubModel(sub);

        // Equality
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // Consistent hashCode
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEquals_DifferentValues() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("a");
        base.setEnvEntryName("e");
        base.setScopeStr("s");

        InsertFromJNDIModel differentAs = new InsertFromJNDIModel();
        differentAs.setAs("different");
        differentAs.setEnvEntryName("e");
        differentAs.setScopeStr("s");
        assertFalse(base.equals(differentAs));

        InsertFromJNDIModel differentEnv = new InsertFromJNDIModel();
        differentEnv.setAs("a");
        differentEnv.setEnvEntryName("different");
        differentEnv.setScopeStr("s");
        assertFalse(base.equals(differentEnv));

        InsertFromJNDIModel differentScope = new InsertFromJNDIModel();
        differentScope.setAs("a");
        differentScope.setEnvEntryName("e");
        differentScope.setScopeStr("different");
        assertFalse(base.equals(differentScope));
    }

    @Test
    public void testEquals_NullFieldsAndSelf() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        // all fields null – should be equal to another instance with all fields null
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        assertTrue(model.equals(other));
        assertEquals(model.hashCode(), other.hashCode());

        // self‑comparison
        assertTrue(model.equals(model));
    }

    @Test
    public void testEquals_DifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Model other = new Model(); // plain Model, not InsertFromJNDIModel
        assertFalse(model.equals(other));
    }

    // -----------------------------------------------------------------------
    // 3. Model.duplicate() – uses makeNewInstance() & mirror()
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dupAs");
        original.setEnvEntryName("dupEnv");
        original.setScopeStr("dupScope");
        original.setTag("dupTag");
        original.setLineNumber(42);
        original.addSubModel(new Model());

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate must return a new object", original, copy);
        assertTrue("duplicate should be equal according to equals()", original.equals(copy));
        assertEquals("hashCode must be the same for equal objects", original.hashCode(), copy.hashCode());

        // Changing the copy must not affect the original
        if (copy instanceof InsertFromJNDIModel) {
            InsertFromJNDIModel copyTyped = (InsertFromJNDIModel) copy;
            copyTyped.setAs("changed");
            assertNotEquals(original.getAs(), copyTyped.getAs());
        }
    }

    // -----------------------------------------------------------------------
    // 4. Direct test of the protected mirror() method
    // -----------------------------------------------------------------------

    @Test
    public void testMirrorCopiesAllFields() {
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEnv");
        source.setScopeStr("sourceScope");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addSubModel(new Model());

        MirrorableInsertFromJNDIModel target = new MirrorableInsertFromJNDIModel();
        // target starts with all fields null / default
        assertNull(target.getAs());
        assertNull(target.getEnvEntryName());
        assertNull(target.getScopeStr());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());

        // invoke the protected mirror method
        target.invokeMirror(source);

        // verify that all fields (including those from Model) have been copied
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertThat(target.getSubModels(), is(source.getSubModels()));
    }

    // -----------------------------------------------------------------------
    // 5. Basic sanity checks for toString() inherited from Model (non‑null)
    // -----------------------------------------------------------------------

    @Test
    public void testToStringIsNonNull() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setAs("as");
        model.setEnvEntryName("env");
        model.setScopeStr("scope");
        assertNotNull("toString() should never return null", model.toString());
    }
}
