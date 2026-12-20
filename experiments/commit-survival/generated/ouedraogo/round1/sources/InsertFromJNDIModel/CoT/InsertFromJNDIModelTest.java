package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class InsertFromJNDIModelTest {

    /*** 1. Public methods extracted ***/
    // public String getScopeStr()
    // public void setScopeStr(String scopeStr)
    // public String getAs()
    // public void setAs(String as)
    // public String getEnvEntryName()
    // public void setEnvEntryName(String envEntryName)
    // public int hashCode()
    // public boolean equals(Object obj)

    /*** 2. Basic getter / setter tests ***/

    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially scopeStr should be null", model.getScopeStr());

        String scope = "application";
        model.setScopeStr(scope);
        assertEquals("Getter should return the value set by setter", scope, model.getScopeStr());

        // change to another value
        String newScope = "session";
        model.setScopeStr(newScope);
        assertEquals("Getter should reflect updated value", newScope, model.getScopeStr());

        // set to null again
        model.setScopeStr(null);
        assertNull("Getter should return null after setting null", model.getScopeStr());
    }

    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially as should be null", model.getAs());

        String asValue = "myVar";
        model.setAs(asValue);
        assertEquals("Getter should return the value set by setter", asValue, model.getAs());

        // update
        String newAs = "otherVar";
        model.setAs(newAs);
        assertEquals("Getter should reflect updated value", newAs, model.getAs());

        // null again
        model.setAs(null);
        assertNull("Getter should return null after setting null", model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initially envEntryName should be null", model.getEnvEntryName());

        String name = "java:comp/env/jdbc/MyDS";
        model.setEnvEntryName(name);
        assertEquals("Getter should return the value set by setter", name, model.getEnvEntryName());

        // update
        String newName = "java:global/jdbc/OtherDS";
        model.setEnvEntryName(newName);
        assertEquals("Getter should reflect updated value", newName, model.getEnvEntryName());

        // null again
        model.setEnvEntryName(null);
        assertNull("Getter should return null after setting null", model.getEnvEntryName());
    }

    /*** 3. Equality and hashCode basic behavior ***/

    @Test
    public void testEqualsAndHashCode_SameValues() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        // set identical values
        m1.setAs("var");
        m2.setAs("var");
        m1.setEnvEntryName("entry");
        m2.setEnvEntryName("entry");
        m1.setScopeStr("scope");
        m2.setScopeStr("scope");

        // Ensure super fields are also equal (default Model fields are the same)
        assertTrue("Objects with same field values should be equal", m1.equals(m2));
        assertTrue("Equality should be symmetric", m2.equals(m1));
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEquals_DifferentAs() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        m1.setAs("var1");
        m2.setAs("var2");
        m1.setEnvEntryName("entry");
        m2.setEnvEntryName("entry");
        m1.setScopeStr("scope");
        m2.setScopeStr("scope");

        assertFalse("Objects differing in 'as' should not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_DifferentEnvEntryName() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        m1.setAs("var");
        m2.setAs("var");
        m1.setEnvEntryName("entry1");
        m2.setEnvEntryName("entry2");
        m1.setScopeStr("scope");
        m2.setScopeStr("scope");

        assertFalse("Objects differing in 'envEntryName' should not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_DifferentScopeStr() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        m1.setAs("var");
        m2.setAs("var");
        m1.setEnvEntryName("entry");
        m2.setEnvEntryName("entry");
        m1.setScopeStr("scope1");
        m2.setScopeStr("scope2");

        assertFalse("Objects differing in 'scopeStr' should not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        assertFalse("Model should not be equal to null", model.equals(null));

        Model other = new Model(); // plain Model instance
        assertFalse("Model should not be equal to an instance of a different class", model.equals(other));
    }

    /*** 4. Edge case: hashCode when fields are null ***/
    @Test
    public void testHashCode_WithNullFields() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        // all fields remain null
        int hash = model.hashCode(); // should not throw NPE
        // No specific expected value, just ensure deterministic result on repeated calls
        assertEquals("hashCode should be consistent across invocations", hash, model.hashCode());
    }

    /*** 5. Verify that super equality influences result ***/
    @Test
    public void testEquals_SuperFieldsImpact() {
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        // set same InsertFromJNDIModel fields
        m1.setAs("a");
        m2.setAs("a");
        m1.setEnvEntryName("e");
        m2.setEnvEntryName("e");
        m1.setScopeStr("s");
        m2.setScopeStr("s");

        // modify a super class field only on m1
        m1.setTag("tag1");
        m2.setTag("tag2");

        // According to Model.equals, differing tags should make the objects unequal
        assertFalse("Objects differing in super class fields should not be equal", m1.equals(m2));
    }

    /*** 6. Mirror and makeNewInstance are protected – they are exercised indirectly via Model.duplicate ***/
    @Test
    public void testDuplicateCreatesEqualCopy() {
        InsertFromJNDIModel original = new InsertFromJNDIModel();
        original.setAs("dupAs");
        original.setEnvEntryName("dupEntry");
        original.setScopeStr("dupScope");
        original.setTag("dupTag");
        original.setLineNumber(42);

        Model copy = Model.duplicate(original);
        assertTrue("Duplicate should be an instance of InsertFromJNDIModel", copy instanceof InsertFromJNDIModel);
        assertEquals("Duplicate should be equal to the original", original, copy);
        // Ensure that changes to the copy do not affect the original (deep copy semantics)
        ((InsertFromJNDIModel) copy).setAs("changed");
        assertNotEquals("After modification, copy should not be equal to original", original, copy);
    }
}
