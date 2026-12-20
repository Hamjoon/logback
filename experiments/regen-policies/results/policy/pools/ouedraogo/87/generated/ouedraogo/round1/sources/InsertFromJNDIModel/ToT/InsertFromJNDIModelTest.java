package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /**
     * Helper to populate a model with some values that belong to the
     * {@link Model} superclass.  This makes the equality / hashCode tests
     * more realistic because {@code InsertFromJNDIModel} delegates to
     * {@code super.equals()} and {@code super.hashCode()}.
     */
    private void populateSuperFields(Model m) {
        m.setTag("myTag");
        m.setLineNumber(42);
        m.addText("some body text");
        // add a dummy sub‑model to exercise the list handling
        Model sub = new Model();
        sub.setTag("subTag");
        m.addSubModel(sub);
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("alias");
        original.setEnvEntryName("java:comp/env/jdbc/MyDS");
        original.setScopeStr("global");

        InsertFromJNDIModel fresh = original.makeNewInstance();

        // The fresh instance must be of the correct type and have no state set
        assertNotNull(fresh);
        assertTrue(fresh instanceof InsertFromJNDIModel);
        assertNull(fresh.getAs());
        assertNull(fresh.getEnvEntryName());
        assertNull(fresh.getScopeStr());

        // Super‑class fields must also be default (null / 0 / empty)
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getSubModels().isEmpty());
        assertNull(fresh.getBodyText());
    }

    @Test
    public void testGettersAndSettersWork() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // initial state – all fields null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // set values
        model.setAs("myAlias");
        model.setEnvEntryName("java:comp/env/jdbc/TestDS");
        model.setScopeStr("session");

        // verify getters return the values just set
        assertEquals("myAlias", model.getAs());
        assertEquals("java:comp/env/jdbc/TestDS", model.getEnvEntryName());
        assertEquals("session", model.getScopeStr());

        // change values to null again – should be allowed
        model.setAs(null);
        model.setEnvEntryName(null);
        model.setScopeStr(null);

        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuper() {
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAlias");
        source.setEnvEntryName("java:comp/env/jdbc/SourceDS");
        source.setScopeStr("application");

        // Populate superclass fields
        populateSuperFields(source);

        InsertFromJNDIModel target = new InsertFromJNDIModel();
        // give target different initial values to ensure they are overwritten
        target.setAs("different");
        target.setEnvEntryName("different");
        target.setScopeStr("different");
        populateSuperFields(target); // will be overwritten by mirror

        // perform mirroring
        target.mirror(source);

        // own fields must be equal
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // super fields must also be equal (tag, lineNumber, body text, sub‑models)
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertThat(target.getSubModels(), containsInAnyOrder(source.getSubModels().toArray()));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // same default state → equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // set identical values on both objects
        a.setAs("alias");
        a.setEnvEntryName("java:comp/env/jdbc/DS");
        a.setScopeStr("global");
        b.setAs("alias");
        b.setEnvEntryName("java:comp/env/jdbc/DS");
        b.setScopeStr("global");

        populateSuperFields(a);
        populateSuperFields(b); // same super state

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change one own field – objects must become unequal
        b.setScopeStr("session");
        assertNotEquals(a, b);
        // hashCodes may differ – they are allowed to, but we check they are not equal in this case
        assertNotEquals(a.hashCode(), b.hashCode());

        // revert the changed field and change a super‑class field instead
        b.setScopeStr("global");
        b.setTag("differentTag");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // compare with null and different class
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testEqualsWithNullOwnFields() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // Ensure super fields are identical
        populateSuperFields(a);
        populateSuperFields(b);

        // Both own fields are null → should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Set only one object's 'as' field
        a.setAs("onlyA");
        assertNotEquals(a, b);
        // Reset to null and set the other object's field instead
        a.setAs(null);
        b.setAs("onlyB");
        assertNotEquals(a, b);
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        int hashBefore = model.hashCode();

        model.setAs("alpha");
        int hashAfterAs = model.hashCode();
        assertNotEquals(hashBefore, hashAfterAs);

        model.setEnvEntryName("java:comp/env/jdbc/AlphaDS");
        int hashAfterEnv = model.hashCode();
        assertNotEquals(hashAfterAs, hashAfterEnv);

        model.setScopeStr("request");
        int hashAfterScope = model.hashCode();
        assertNotEquals(hashAfterEnv, hashAfterScope);
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dupAlias");
        original.setEnvEntryName("java:comp/env/jdbc/DupDS");
        original.setScopeStr("session");
        populateSuperFields(original);

        Model duplicated = Model.duplicate(original);
        assertTrue(duplicated instanceof InsertFromJNDIModel);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) duplicated;

        // The copy must be equal but not the same instance
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Modifying the copy must not affect the original (deep copy of sub‑models)
        copy.setAs("modified");
        assertNotEquals(original.getAs(), copy.getAs());

        // Verify that sub‑model list is a different list instance
        assertNotSame(original.getSubModels(), copy.getSubModels());
        // Changing sub‑model content in copy does not affect original
        copy.getSubModels().clear();
        assertFalse(original.getSubModels().isEmpty());
    }
}
