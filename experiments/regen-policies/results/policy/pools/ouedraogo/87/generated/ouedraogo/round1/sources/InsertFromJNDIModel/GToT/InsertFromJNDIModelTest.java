package ch.qos.logback.core.model;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link InsertFromJNDIModel}.
 *
 * The tests cover:
 *   • All public getters/setters
 *   • Protected {@code makeNewInstance()} and {@code mirror(Model)} via a test‑visible subclass
 *   • {@code equals(Object)} and {@code hashCode()} contract
 *   • Edge cases such as {@code null} field values and illegal arguments to {@code mirror}
 */
public class InsertFromJNDIModelTest {

    /** Helper subclass that exposes the protected methods of {@link InsertFromJNDIModel}. */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    private TestableInsertFromJNDIModel model;

    @Before
    public void setUp() {
        model = new TestableInsertFromJNDIModel();
    }

    // -------------------------------------------------------------------------
    //  Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testScopeStrGetterSetter() {
        assertNull(model.getScopeStr());

        String value = "application";
        model.setScopeStr(value);
        assertEquals(value, model.getScopeStr());

        // set to null again – should be allowed
        model.setScopeStr(null);
        assertNull(model.getScopeStr());
    }

    @Test
    public void testAsGetterSetter() {
        assertNull(model.getAs());

        String alias = "myAlias";
        model.setAs(alias);
        assertEquals(alias, model.getAs());

        model.setAs(null);
        assertNull(model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        assertNull(model.getEnvEntryName());

        String entry = "java:comp/env/jdbc/MyDS";
        model.setEnvEntryName(entry);
        assertEquals(entry, model.getEnvEntryName());

        model.setEnvEntryName(null);
        assertNull(model.getEnvEntryName());
    }

    // -------------------------------------------------------------------------
    //  makeNewInstance() tests
    // -------------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        InsertFromJNDIModel newInstance = model.callMakeNewInstance();

        assertNotSame("makeNewInstance should return a new object", model, newInstance);
        assertTrue("Returned object must be an InsertFromJNDIModel", newInstance instanceof InsertFromJNDIModel);
    }

    // -------------------------------------------------------------------------
    //  mirror() tests
    // -------------------------------------------------------------------------

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperClass() {
        // Prepare source model with both super‑class and sub‑class fields set
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.setScopeStr("session");
        source.setAs("alias");
        source.setEnvEntryName("java:comp/env/jms/Queue");

        // Target model starts empty / with different values
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        target.setTag("differentTag");
        target.setLineNumber(99);
        target.setScopeStr("request");
        target.setAs("oldAlias");
        target.setEnvEntryName("oldEntry");

        // Perform mirror
        ((TestableInsertFromJNDIModel) target).callMirror(source);

        // Verify super‑class fields are mirrored
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());

        // Verify sub‑class fields are mirrored
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorThrowsClassCastExceptionWhenModelIsNotInsertFromJNDIModel() {
        Model genericModel = new Model(); // plain Model, not an InsertFromJNDIModel
        model.callMirror(genericModel);   // should fail with ClassCastException
    }

    // -------------------------------------------------------------------------
    //  equals() / hashCode() tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsReflexive() {
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();
        InsertFromJNDIModel c = new InsertFromJNDIModel();

        a.setTag("t");
        a.setLineNumber(1);
        a.setScopeStr("s");
        a.setAs("a");
        a.setEnvEntryName("e");

        // b and c receive identical state
        b.setTag("t");
        b.setLineNumber(1);
        b.setScopeStr("s");
        b.setAs("a");
        b.setEnvEntryName("e");

        c.setTag("t");
        c.setLineNumber(1);
        c.setScopeStr("s");
        c.setAs("a");
        c.setEnvEntryName("e");

        // Symmetry
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitivity
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        assertFalse("Should not be equal to null", model.equals(null));
        assertFalse("Should not be equal to an unrelated class", model.equals("some string"));
    }

    @Test
    public void testEqualsConsidersAllFields() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setScopeStr("s1");
        base.setAs("a1");
        base.setEnvEntryName("e1");

        InsertFromJNDIModel diffScope = new InsertFromJNDIModel();
        diffScope.setScopeStr("s2"); // different
        diffScope.setAs("a1");
        diffScope.setEnvEntryName("e1");
        assertFalse(base.equals(diffScope));

        InsertFromJNDIModel diffAs = new InsertFromJNDIModel();
        diffAs.setScopeStr("s1");
        diffAs.setAs("a2"); // different
        diffAs.setEnvEntryName("e1");
        assertFalse(base.equals(diffAs));

        InsertFromJNDIModel diffEnv = new InsertFromJNDIModel();
        diffEnv.setScopeStr("s1");
        diffEnv.setAs("a1");
        diffEnv.setEnvEntryName("e2"); // different
        assertFalse(base.equals(diffEnv));

        // All equal
        InsertFromJNDIModel equal = new InsertFromJNDIModel();
        equal.setScopeStr("s1");
        equal.setAs("a1");
        equal.setEnvEntryName("e1");
        assertTrue(base.equals(equal));
        assertEquals(base.hashCode(), equal.hashCode());
    }

    @Test
    public void testHashCodeConsistencyWithEqualsWhenFieldsAreNull() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel(); // all fields null
        InsertFromJNDIModel m2 = new InsertFromJNDIModel(); // all fields null

        assertTrue(m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    // -------------------------------------------------------------------------
    //  Additional edge‑case tests for getters/setters with unusual strings
    // -------------------------------------------------------------------------

    @Test
    public void testSettersAcceptEmptyAndWhitespaceStrings() {
        model.setScopeStr("");
        assertEquals("", model.getScopeStr());

        model.setAs("   ");
        assertEquals("   ", model.getAs());

        model.setEnvEntryName("\t\n");
        assertEquals("\t\n", model.getEnvEntryName());
    }
}
