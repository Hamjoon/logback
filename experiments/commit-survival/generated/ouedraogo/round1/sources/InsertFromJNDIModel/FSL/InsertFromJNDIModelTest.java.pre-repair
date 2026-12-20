package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    // -------------------------------------------------------------------------
    // Basic getter / setter tests
    // -------------------------------------------------------------------------
    @Test
    public void gettersAndSettersShouldWork() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        model.setAs("myAlias");
        model.setEnvEntryName("myEnv");
        model.setScopeStr("myScope");

        assertEquals("myAlias", model.getAs());
        assertEquals("myEnv", model.getEnvEntryName());
        assertEquals("myScope", model.getScopeStr());
    }

    // -------------------------------------------------------------------------
    // makeNewInstance() should return a fresh InsertFromJNDIModel
    // -------------------------------------------------------------------------
    @Test
    public void makeNewInstanceCreatesDistinctInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("a");
        original.setEnvEntryName("b");
        original.setScopeStr("c");

        InsertFromJNDIModel copy = original.makeNewInstance();

        // The copy must be a different object and of the same concrete type
        assertNotSame(original, copy);
        assertTrue(copy instanceof InsertFromJNDIModel);

        // All fields are initially null (no automatic copying)
        assertNull(copy.getAs());
        assertNull(copy.getEnvEntryName());
        assertNull(copy.getScopeStr());
    }

    // -------------------------------------------------------------------------
    // mirror() should copy both super‑class state and subclass fields
    // -------------------------------------------------------------------------
    @Test
    public void mirrorCopiesAllRelevantState() {
        // Prepare source model with both super‑class and subclass data
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setTag("myTag");
        source.setLineNumber(123);
        source.addText("some body text");
        source.setAs("alias");
        source.setEnvEntryName("envName");
        source.setScopeStr("scope");

        // Target starts empty
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Perform the mirror operation
        target.mirror(source);

        // Verify subclass fields are copied
        assertEquals("alias", target.getAs());
        assertEquals("envName", target.getEnvEntryName());
        assertEquals("scope", target.getScopeStr());

        // Verify a few super‑class fields are also copied (behaviour defined in Model)
        assertEquals("myTag", target.getTag());
        assertEquals(123, target.getLineNumber());
        assertEquals("some body text", target.getBodyText());
    }

    // -------------------------------------------------------------------------
    // equals() and hashCode() contract
    // -------------------------------------------------------------------------
    @Test
    public void equalsAndHashCodeShouldRespectContract() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        a.setAs("a");
        a.setEnvEntryName("env");
        a.setScopeStr("scope");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        InsertFromJNDIModel b = new InsertFromJNDIModel();
        b.setAs("a");
        b.setEnvEntryName("env");
        b.setScopeStr("scope");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // hashCode must be equal for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Change one field – objects must no longer be equal
        b.setScopeStr("different");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
        // hashCodes may differ (not required but highly likely)
        assertThat(b.hashCode(), not(equalTo(a.hashCode())));
    }

    @Test
    public void equalsShouldReturnFalseForNullOrDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("a string"));
    }

    // -------------------------------------------------------------------------
    // Model.duplicate should produce a deep copy via mirror()
    // -------------------------------------------------------------------------
    @Test
    public void duplicateShouldCreateEqualButDistinctObject() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("alias");
        original.setEnvEntryName("envName");
        original.setScopeStr("scope");
        original.setTag("dupTag");
        original.setLineNumber(42);
        original.addText("body");

        Model duplicated = Model.duplicate(original);

        // The duplicated object must be an InsertFromJNDIModel
        assertTrue(duplicated instanceof InsertFromJNDIModel);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) duplicated;

        // Must be equal according to equals()
        assertEquals(original, copy);
        // Must not be the same reference
        assertNotSame(original, copy);

        // Verify that mutable collections are not shared (sub‑models list)
        // Adding a sub‑model to the copy must not affect the original
        Model sub = new Model() {}; // anonymous concrete Model for testing
        copy.addSubModel(sub);
        assertThat(original.getSubModels(), not(hasItem(sub)));
    }

    // -------------------------------------------------------------------------
    // Edge case: all fields null – equals and hashCode should still work
    // -------------------------------------------------------------------------
    @Test
    public void nullFieldsEqualityAndHashCode() {
        InsertFromJNDIModel x = new InsertFromJNDIModel();
        InsertFromJNDIModel y = new InsertFromJNDIModel();

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());
    }
}
