package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /* -----------------------------------------------------------
     * Helper to create a fully populated InsertFromJNDIModel instance
     * ----------------------------------------------------------- */
    private InsertFromJNDIModel createPopulatedModel() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs("myAlias");
        m.setEnvEntryName("java:comp/env/jdbc/MyDS");
        m.setScopeStr("session");
        // Populate some fields defined in the superclass Model
        m.setTag("insert");
        m.setLineNumber(42);
        m.addText("some body text");
        return m;
    }

    /* -----------------------------------------------------------
     * 1. Getter / Setter tests for the three simple properties
     * ----------------------------------------------------------- */
    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("initial as should be null", model.getAs());

        model.setAs("alias");
        assertEquals("alias", model.getAs());

        model.setAs(null);
        assertNull("as should be null after resetting", model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getEnvEntryName());

        model.setEnvEntryName("java:comp/env/jdbc/DB");
        assertEquals("java:comp/env/jdbc/DB", model.getEnvEntryName());

        model.setEnvEntryName("");
        assertEquals("", model.getEnvEntryName());
    }

    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getScopeStr());

        model.setScopeStr("application");
        assertEquals("application", model.getScopeStr());

        model.setScopeStr(null);
        assertNull(model.getScopeStr());
    }

    /* -----------------------------------------------------------
     * 2. makeNewInstance must create a fresh InsertFromJNDIModel
     * ----------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        InsertFromJNDIModel original = createPopulatedModel();
        InsertFromJNDIModel fresh = original.makeNewInstance();

        // The new instance must be of the same class but not the same object
        assertNotSame(original, fresh);
        assertEquals(InsertFromJNDIModel.class, fresh.getClass());

        // All fields should be at their default values (null/0)
        assertNull(fresh.getAs());
        assertNull(fresh.getEnvEntryName());
        assertNull(fresh.getScopeStr());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getSubModels().isEmpty());
        assertTrue(fresh.getBodyText() == null || fresh.getBodyText().isEmpty());
    }

    /* -----------------------------------------------------------
     * 3. mirror must copy both subclass fields and superclass fields
     * ----------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        InsertFromJNDIModel source = createPopulatedModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Ensure target starts with different values
        target.setAs("different");
        target.setEnvEntryName("different");
        target.setScopeStr("different");
        target.setTag("otherTag");
        target.setLineNumber(999);
        target.addText("different text");

        // Perform the mirroring
        target.mirror(source);

        // Verify subclass fields are equal
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // Verify superclass fields are also mirrored
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub-model list is also mirrored by super.mirror (which copies the list reference)
        assertThat(target.getSubModels(), is(source.getSubModels()));
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorThrowsWhenGivenWrongModelType() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Model other = new Model(); // plain Model, not InsertFromJNDIModel
        // This should fail because mirror casts the argument to InsertFromJNDIModel
        model.mirror(other);
    }

    /* -----------------------------------------------------------
     * 4. equals / hashCode contract tests
     * ----------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        InsertFromJNDIModel model = createPopulatedModel();
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        InsertFromJNDIModel a = createPopulatedModel();
        InsertFromJNDIModel b = createPopulatedModel();
        InsertFromJNDIModel c = createPopulatedModel();

        // Symmetry
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitivity
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        InsertFromJNDIModel model = createPopulatedModel();

        assertFalse(model.equals(null));
        assertFalse(model.equals("some string"));
        assertFalse(model.equals(new Model()));
    }

    @Test
    public void testEqualsConsidersAllFields() {
        InsertFromJNDIModel base = createPopulatedModel();

        InsertFromJNDIModel diffAs = createPopulatedModel();
        diffAs.setAs("differentAlias");
        assertFalse(base.equals(diffAs));

        InsertFromJNDIModel diffEnv = createPopulatedModel();
        diffEnv.setEnvEntryName("differentEntry");
        assertFalse(base.equals(diffEnv));

        InsertFromJNDIModel diffScope = createPopulatedModel();
        diffScope.setScopeStr("differentScope");
        assertFalse(base.equals(diffScope));

        // Change a superclass field (tag) – should affect equality as well
        InsertFromJNDIModel diffTag = createPopulatedModel();
        diffTag.setTag("differentTag");
        assertFalse(base.equals(diffTag));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        InsertFromJNDIModel a = createPopulatedModel();
        InsertFromJNDIModel b = createPopulatedModel();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Mutate a field that participates in equals/hashCode
        b.setAs("changed");
        assertNotEquals(a, b);
        // Not required to be different, but very likely; we assert inequality of hash codes
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------
     * 5. duplicate (static method in Model) creates a deep copy
     * ----------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        InsertFromJNDIModel original = createPopulatedModel();
        Model duplicate = Model.duplicate(original);

        assertNotSame(original, duplicate);
        assertTrue(duplicate instanceof InsertFromJNDIModel);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) duplicate;

        // All visible fields must be equal
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // Changing the copy must not affect the original (deep copy of mutable parts)
        copy.setAs("newAlias");
        assertNotEquals(original.getAs(), copy.getAs());

        // Sub-model list is a shallow copy of the list reference; we verify that
        // modifications to the list itself are isolated.
        Model sub = new Model();
        copy.addSubModel(sub);
        assertFalse(original.getSubModels().contains(sub));
    }
}
