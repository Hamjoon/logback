package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance} and {@code mirror}
     * methods so that they can be exercised from the test suite.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel exposeMakeNewInstance() {
            return makeNewInstance();
        }

        public void exposeMirror(Model that) {
            mirror(that);
        }
    }

    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // initially all fields should be null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // set values
        model.setAs("alias");
        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        model.setScopeStr("application");

        // verify getters return the set values
        assertEquals("alias", model.getAs());
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());
        assertEquals("application", model.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableInsertFromJNDIModel prototype = new TestableInsertFromJNDIModel();
        prototype.setAs("a");
        prototype.setEnvEntryName("e");
        prototype.setScopeStr("s");

        InsertFromJNDIModel newInstance = prototype.exposeMakeNewInstance();

        // The new instance must be of the same concrete class
        assertThat(newInstance, instanceOf(InsertFromJNDIModel.class));

        // It must not be the same reference
        assertNotSame(prototype, newInstance);

        // All fields should be at their default (null) state
        assertNull(newInstance.getAs());
        assertNull(newInstance.getEnvEntryName());
        assertNull(newInstance.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEnv");
        source.setScopeStr("sourceScope");

        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();
        // set different initial values to ensure they are overwritten
        target.setAs("targetAs");
        target.setEnvEntryName("targetEnv");
        target.setScopeStr("targetScope");

        target.exposeMirror(source);

        // After mirroring, target should have exactly the same field values as source
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricTransitive() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        m1.setAs("as");
        m1.setEnvEntryName("env");
        m1.setScopeStr("scope");

        InsertFromJNDIModel m2 = new InsertFromJNDIModel();
        m2.setAs("as");
        m2.setEnvEntryName("env");
        m2.setScopeStr("scope");

        InsertFromJNDIModel m3 = new InsertFromJNDIModel();
        m3.setAs("as");
        m3.setEnvEntryName("env");
        m3.setScopeStr("scope");

        // Reflexive
        assertTrue(m1.equals(m1));

        // Symmetric
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // Transitive
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m3));
        assertTrue(m1.equals(m3));

        // Consistent hashCode for equal objects
        assertEquals(m1.hashCode(), m2.hashCode());
        assertEquals(m2.hashCode(), m3.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setAs("a");
        model.setEnvEntryName("e");
        model.setScopeStr("s");

        assertFalse(model.equals(null));
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testEqualsDetectsFieldDifferences() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("as");
        base.setEnvEntryName("env");
        base.setScopeStr("scope");

        InsertFromJNDIModel diffAs = new InsertFromJNDIModel();
        diffAs.setAs("different");
        diffAs.setEnvEntryName("env");
        diffAs.setScopeStr("scope");
        assertFalse(base.equals(diffAs));

        InsertFromJNDIModel diffEnv = new InsertFromJNDIModel();
        diffEnv.setAs("as");
        diffEnv.setEnvEntryName("different");
        diffEnv.setScopeStr("scope");
        assertFalse(base.equals(diffEnv));

        InsertFromJNDIModel diffScope = new InsertFromJNDIModel();
        diffScope.setAs("as");
        diffScope.setEnvEntryName("env");
        diffScope.setScopeStr("different");
        assertFalse(base.equals(diffScope));
    }

    @Test
    public void testEqualsWhenAllFieldsAreNull() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // No fields set – both should be equal (and hash codes equal)
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dupAs");
        original.setEnvEntryName("dupEnv");
        original.setScopeStr("dupScope");

        Model duplicated = Model.duplicate(original);

        // The duplicate must be a distinct object
        assertNotSame(original, duplicated);

        // It must be of the same concrete class
        assertThat(duplicated, instanceOf(InsertFromJNDIModel.class));

        // Cast to be able to compare fields via equals()
        InsertFromJNDIModel copy = (InsertFromJNDIModel) duplicated;

        // Equality (including fields defined in Model) should hold
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));

        // Hash codes must match
        assertEquals(original.hashCode(), copy.hashCode());
    }

    @Test
    public void testInheritedModelBehaviorDoesNotAffectEquality() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        a.setAs("x");
        a.setEnvEntryName("y");
        a.setScopeStr("z");
        a.setTag("tag1");
        a.setLineNumber(10);

        InsertFromJNDIModel b = new InsertFromJNDIModel();
        b.setAs("x");
        b.setEnvEntryName("y");
        b.setScopeStr("z");
        b.setTag("tag2"); // different tag
        b.setLineNumber(20); // different line number

        // The equals implementation in InsertFromJNDIModel does NOT consider
        // the fields defined in the superclass Model; therefore the objects
        // should still be equal.
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }
}
