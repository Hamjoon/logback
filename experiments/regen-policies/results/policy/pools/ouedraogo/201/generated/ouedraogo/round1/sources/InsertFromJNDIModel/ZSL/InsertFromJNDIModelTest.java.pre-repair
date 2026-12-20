package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /** Helper to create a fully populated instance */
    private InsertFromJNDIModel createPopulatedModel() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs("myAs");
        m.setEnvEntryName("myEnvEntry");
        m.setScopeStr("myScope");
        m.setTag("myTag");
        m.setLineNumber(42);
        m.addText("some text");
        return m;
    }

    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        model.setAs("asValue");
        model.setEnvEntryName("envEntry");
        model.setScopeStr("scope");

        assertEquals("asValue", model.getAs());
        assertEquals("envEntry", model.getEnvEntryName());
        assertEquals("scope", model.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        InsertFromJNDIModel source = createPopulatedModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // before mirroring, target should have default (null) values
        assertNull(target.getAs());
        assertNull(target.getEnvEntryName());
        assertNull(target.getScopeStr());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());
        assertTrue(target.getBodyText().isEmpty());

        // Perform mirror
        target.mirror(source);

        // Verify that all fields are copied
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        // Body text and sub‑models are handled by Model.mirror (super.mirror)
        assertEquals(source.getBodyText(), target.getBodyText());
        assertThat(target.getSubModels(), is(source.getSubModels()));
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        InsertFromJNDIModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);

        // The duplicate should be an InsertFromJNDIModel
        assertTrue(duplicate instanceof InsertFromJNDIModel);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) duplicate;

        // They must be equal according to equals()
        assertEquals(original, copy);
        // ...but not the same reference
        assertNotSame(original, copy);

        // Changing a field in the copy must not affect the original
        copy.setAs("differentAs");
        assertNotEquals(original.getAs(), copy.getAs());
        assertEquals("myAs", original.getAs());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        InsertFromJNDIModel a = createPopulatedModel();
        InsertFromJNDIModel b = createPopulatedModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Change one property and verify inequality
        b.setScopeStr("differentScope");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Comparison with null
        assertFalse(a.equals(null));

        // Comparison with different class
        Model other = new Model();
        assertFalse(a.equals(other));
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        int baseHash = model.hashCode();

        model.setAs("as1");
        int hashAfterAs = model.hashCode();
        assertNotEquals(baseHash, hashAfterAs);

        model.setEnvEntryName("env");
        int hashAfterEnv = model.hashCode();
        assertNotEquals(hashAfterAs, hashAfterEnv);

        model.setScopeStr("scope");
        int hashAfterScope = model.hashCode();
        assertNotEquals(hashAfterEnv, hashAfterScope);
    }

    @Test
    public void testMarkAndSkipBehaviourInheritedFromModel() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Initially not skipped/handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());

        // Mark as skipped (deep)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // Reset state using markAsSkipped (single) and verify flags
        model = new InsertFromJNDIModel();
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
    }
}
