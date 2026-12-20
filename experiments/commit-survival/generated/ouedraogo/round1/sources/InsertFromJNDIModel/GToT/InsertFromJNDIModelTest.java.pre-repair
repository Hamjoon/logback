package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link InsertFromJNDIModel}
     * so that they can be exercised in the test suite.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    // -----------------------------------------------------------------------
    //  Basic getter / setter tests
    // -----------------------------------------------------------------------

    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially scopeStr should be null", model.getScopeStr());

        String scope = "application";
        model.setScopeStr(scope);
        assertEquals("Getter should return the value set by setter", scope, model.getScopeStr());

        model.setScopeStr(null);
        assertNull("Setter should allow null values", model.getScopeStr());
    }

    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially as should be null", model.getAs());

        String as = "myVar";
        model.setAs(as);
        assertEquals("Getter should return the value set by setter", as, model.getAs());

        model.setAs(null);
        assertNull("Setter should allow null values", model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially envEntryName should be null", model.getEnvEntryName());

        String name = "java:comp/env/jdbc/MyDS";
        model.setEnvEntryName(name);
        assertEquals("Getter should return the value set by setter", name, model.getEnvEntryName());

        model.setEnvEntryName(null);
        assertNull("Setter should allow null values", model.getEnvEntryName());
    }

    // -----------------------------------------------------------------------
    //  equals() and hashCode() contract tests
    // -----------------------------------------------------------------------

    @Test
    public void testEqualsSameObject() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsNull() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Model other = new Model(); // different concrete class
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    @Test
    public void testEqualsAndHashCodeWithSameValues() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        // set identical values
        m1.setAs("var");
        m1.setEnvEntryName("java:comp/env/jdbc/DS");
        m1.setScopeStr("application");

        m2.setAs("var");
        m2.setEnvEntryName("java:comp/env/jdbc/DS");
        m2.setScopeStr("application");

        assertTrue("Objects with same field values must be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEqualsWhenFieldsDiffer() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("a");
        base.setEnvEntryName("env");
        base.setScopeStr("scope");

        InsertFromJNDIModel diffAs = new InsertFromJNDIModel();
        diffAs.setAs("different");
        diffAs.setEnvEntryName("env");
        diffAs.setScopeStr("scope");
        assertFalse("Different 'as' should make objects unequal", base.equals(diffAs));

        InsertFromJNDIModel diffEnv = new InsertFromJNDIModel();
        diffEnv.setAs("a");
        diffEnv.setEnvEntryName("different");
        diffEnv.setScopeStr("scope");
        assertFalse("Different 'envEntryName' should make objects unequal", base.equals(diffEnv));

        InsertFromJNDIModel diffScope = new InsertFromJNDIModel();
        diffScope.setAs("a");
        diffScope.setEnvEntryName("env");
        diffScope.setScopeStr("different");
        assertFalse("Different 'scopeStr' should make objects unequal", base.equals(diffScope));
    }

    @Test
    public void testEqualsWithNullFields() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel(); // all fields null
        InsertFromJNDIModel m2 = new InsertFromJNDIModel(); // all fields null
        assertTrue("Both objects have all null fields, should be equal", m1.equals(m2));
        assertEquals("HashCodes must match when all fields are null", m1.hashCode(), m2.hashCode());

        m1.setAs("value");
        assertFalse("One object with non‑null field should not equal the other", m1.equals(m2));
    }

    // -----------------------------------------------------------------------
    //  Protected method tests (mirror and makeNewInstance)
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableInsertFromJNDIModel model = new TestableInsertFromJNDIModel();
        InsertFromJNDIModel newInstance = model.callMakeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertNotSame("makeNewInstance must return a new instance", model, newInstance);
        assertTrue("Returned instance must be of type InsertFromJNDIModel",
                newInstance instanceof InsertFromJNDIModel);
    }

    @Test
    public void testMirrorCopiesAllFields() {
        // source model with values
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEnv");
        source.setScopeStr("sourceScope");

        // target model initially empty
        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();

        // invoke protected mirror via the helper subclass
        target.callMirror(source);

        assertEquals("Mirror must copy 'as' field", source.getAs(), target.getAs());
        assertEquals("Mirror must copy 'envEntryName' field", source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals("Mirror must copy 'scopeStr' field", source.getScopeStr(), target.getScopeStr());

        // also ensure that super fields are mirrored (Model fields)
        // For the purpose of this test we use a couple of Model's
        // public setters/getters to verify the behavior.

        source.setTag("myTag");
        source.setLineNumber(42);
        // Mirror again to copy the super fields
        target.callMirror(source);
        assertEquals("Mirror must copy 'tag' from Model", source.getTag(), target.getTag());
        assertEquals("Mirror must copy 'lineNumber' from Model", source.getLineNumber(), target.getLineNumber());
    }

    // -----------------------------------------------------------------------
    //  Additional edge‑case tests
    // -----------------------------------------------------------------------

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        int initialHash = model.hashCode();

        model.setAs("a");
        int afterAsHash = model.hashCode();
        assertNotEquals("hashCode should change when 'as' changes", initialHash, afterAsHash);

        model.setEnvEntryName("env");
        int afterEnvHash = model.hashCode();
        assertNotEquals("hashCode should change when 'envEntryName' changes", afterAsHash, afterEnvHash);

        model.setScopeStr("scope");
        int afterScopeHash = model.hashCode();
        assertNotEquals("hashCode should change when 'scopeStr' changes", afterEnvHash, afterScopeHash);
    }

    @Test
    public void testEqualsIsReflexiveAndTransitive() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();
        InsertFromJNDIModel c = new InsertFromJNDIModel();

        a.setAs("x");
        a.setEnvEntryName("y");
        a.setScopeStr("z");

        b.setAs("x");
        b.setEnvEntryName("y");
        b.setScopeStr("z");

        c.setAs("x");
        c.setEnvEntryName("y");
        c.setScopeStr("z");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
