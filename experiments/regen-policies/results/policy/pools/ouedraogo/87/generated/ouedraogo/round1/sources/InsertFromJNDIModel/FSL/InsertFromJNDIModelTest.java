package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelTest {

    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // default values should be null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // set values
        model.setAs("myVar");
        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        model.setScopeStr("application");

        // verify getters return what was set
        assertEquals("myVar", model.getAs());
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());
        assertEquals("application", model.getScopeStr());
    }

    @Test
    public void testMakeNewInstance() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        InsertFromJNDIModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof InsertFromJNDIModel);
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with values
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEnv");
        source.setScopeStr("sourceScope");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model initially empty
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        target.setAs("targetAs");
        target.setEnvEntryName("targetEnv");
        target.setScopeStr("targetScope");
        target.setTag("targetTag");
        target.setLineNumber(7);

        // perform mirroring
        target.mirror(source);

        // fields defined in InsertFromJNDIModel must be copied
        assertEquals("sourceAs", target.getAs());
        assertEquals("sourceEnv", target.getEnvEntryName());
        assertEquals("sourceScope", target.getScopeStr());

        // super class fields must also be copied (tag & lineNumber)
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCode_Positive() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        a.setAs("sameAs");
        a.setEnvEntryName("sameEnv");
        a.setScopeStr("sameScope");
        a.setTag("sameTag");
        a.setLineNumber(100);

        InsertFromJNDIModel b = new InsertFromJNDIModel();
        b.setAs("sameAs");
        b.setEnvEntryName("sameEnv");
        b.setScopeStr("sameScope");
        b.setTag("sameTag");
        b.setLineNumber(100);

        // equality contract
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // reflexive
        assertTrue(a.equals(a));

        // transitive (c equals a and b)
        InsertFromJNDIModel c = new InsertFromJNDIModel();
        c.setAs("sameAs");
        c.setEnvEntryName("sameEnv");
        c.setScopeStr("sameScope");
        c.setTag("sameTag");
        c.setLineNumber(100);
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
    }

    @Test
    public void testEqualsAndHashCode_Negative_DifferentFields() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("as");
        base.setEnvEntryName("env");
        base.setScopeStr("scope");
        base.setTag("tag");
        base.setLineNumber(1);

        // differ in 'as'
        InsertFromJNDIModel diffAs = new InsertFromJNDIModel();
        diffAs.setAs("different");
        diffAs.setEnvEntryName("env");
        diffAs.setScopeStr("scope");
        diffAs.setTag("tag");
        diffAs.setLineNumber(1);
        assertFalse(base.equals(diffAs));

        // differ in 'envEntryName'
        InsertFromJNDIModel diffEnv = new InsertFromJNDIModel();
        diffEnv.setAs("as");
        diffEnv.setEnvEntryName("different");
        diffEnv.setScopeStr("scope");
        diffEnv.setTag("tag");
        diffEnv.setLineNumber(1);
        assertFalse(base.equals(diffEnv));

        // differ in 'scopeStr'
        InsertFromJNDIModel diffScope = new InsertFromJNDIModel();
        diffScope.setAs("as");
        diffScope.setEnvEntryName("env");
        diffScope.setScopeStr("different");
        diffScope.setTag("tag");
        diffScope.setLineNumber(1);
        assertFalse(base.equals(diffScope));

        // differ in super class field (tag)
        InsertFromJNDIModel diffTag = new InsertFromJNDIModel();
        diffTag.setAs("as");
        diffTag.setEnvEntryName("env");
        diffTag.setScopeStr("scope");
        diffTag.setTag("differentTag");
        diffTag.setLineNumber(1);
        assertFalse(base.equals(diffTag));

        // differ in lineNumber (super class)
        InsertFromJNDIModel diffLine = new InsertFromJNDIModel();
        diffLine.setAs("as");
        diffLine.setEnvEntryName("env");
        diffLine.setScopeStr("scope");
        diffLine.setTag("tag");
        diffLine.setLineNumber(99);
        assertFalse(base.equals(diffLine));
    }

    @Test
    public void testEqualsWithNullAndOtherClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertFalse(model.equals(null));

        // another class that is not InsertFromJNDIModel
        Model other = new Model() { };
        assertFalse(model.equals(other));
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        int initialHash = model.hashCode();

        // mutate fields
        model.setAs("newAs");
        model.setEnvEntryName("newEnv");
        model.setScopeStr("newScope");
        model.setTag("newTag");
        model.setLineNumber(123);

        // hashCode should change (not required but must be deterministic)
        int afterMutationHash = model.hashCode();
        assertNotEquals(initialHash, afterMutationHash);
    }
}
