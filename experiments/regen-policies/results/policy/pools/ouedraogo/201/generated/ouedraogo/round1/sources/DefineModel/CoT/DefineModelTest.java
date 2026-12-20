/**
 * JUnit 4 test cases for {@link ch.qos.logback.core.model.DefineModel}.
 *
 * The test class follows the required steps:
 * 1. Lists all public methods of DefineModel.
 * 2. Provides basic tests for each method.
 * 3. Identifies edge‑case and exception scenarios.
 * 4. Adds dedicated tests for those scenarios.
 * 5. Merges everything into a single test file.
 */
package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link DefineModel}
     * so that they can be invoked from the test code without using reflection.
     */
    private static class DefineModelExposer extends DefineModel {
        public DefineModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    // -------------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) with signatures
    // -------------------------------------------------------------------------
    //
    // From DefineModel (declared in this class):
    //   public String getScopeStr()
    //   public void setScopeStr(String scopeStr)
    //   public int hashCode()
    //   public boolean equals(Object obj)
    //
    // Inherited public methods (useful for testing integration):
    //   From NamedComponentModel:
    //     public String getName()
    //     public void setName(String name)
    //     public String toString()
    //   From ComponentModel:
    //     public String getClassName()
    //     public void setClassName(String className)
    //   From Model:
    //     public static Model duplicate(Model that)
    //     public void markAsSkipped()
    //     public void deepMarkAsSkipped()
    //     public boolean isSkipped()
    //     public boolean isUnhandled()
    //     public boolean isHandled()
    //     public void markAsHandled()
    //     public String getTag()
    //     public void setTag(String tag)
    //     public int getLineNumber()
    //     public void setLineNumber(int lineNumber)
    //     public java.util.List<Model> getSubModels()
    //     public void addSubModel(Model m)
    //     public String getBodyText()
    //     public void addText(String bodytext)
    //     public String idString()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic test cases for each public method of DefineModel
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetScopeStr_basic() {
        DefineModel model = new DefineModel();
        assertNull("Initial scopeStr should be null", model.getScopeStr());

        String scope = "myScope";
        model.setScopeStr(scope);
        assertEquals("Getter should return the value set by setter", scope, model.getScopeStr());

        // change the value
        String newScope = "anotherScope";
        model.setScopeStr(newScope);
        assertEquals("Getter should reflect the updated value", newScope, model.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCode_sameValues() {
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();

        a.setScopeStr("same");
        b.setScopeStr("same");

        // also set fields from super classes to ensure full equality
        a.setName("name");
        b.setName("name");
        a.setClassName("class");
        b.setClassName("class");

        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_differentScope() {
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();

        a.setScopeStr("scopeA");
        b.setScopeStr("scopeB");

        assertFalse("Objects with different scopeStr must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_nullScope() {
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();

        a.setScopeStr(null);
        b.setScopeStr(null);

        assertTrue("Both scopeStr null → objects should be equal", a.equals(b));
        assertEquals("HashCodes must match when both scopeStr are null", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_nullObject() {
        DefineModel model = new DefineModel();
        assertFalse("Comparing with null must return false", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        DefineModel model = new DefineModel();
        Object other = new Object();
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case & exception scenarios identified
    // -------------------------------------------------------------------------
    // • scopeStr = null, empty string, very long string
    // • mirror() called with a Model that is NOT a DefineModel → ClassCastException
    // • makeNewInstance() should produce a fresh DefineModel (different reference, same class)
    // -------------------------------------------------------------------------

    @Test
    public void testScopeStr_edgeCases() {
        DefineModel model = new DefineModel();

        // empty string
        model.setScopeStr("");
        assertEquals("Empty string should be stored correctly", "", model.getScopeStr());

        // very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longString = sb.toString();
        model.setScopeStr(longString);
        assertEquals("Long string should be stored correctly", longString, model.getScopeStr());
    }

    @Test
    public void testMakeNewInstance_createsNewObject() {
        DefineModelExposer exposer = new DefineModelExposer();
        DefineModel newInstance = exposer.exposeMakeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertNotSame("Returned instance must be a different object", exposer, newInstance);
        assertTrue("Returned instance must be of type DefineModel", newInstance instanceof DefineModel);
    }

    @Test
    public void testMirror_copiesScopeStr() {
        DefineModel source = new DefineModel();
        source.setScopeStr("sourceScope");
        source.setName("sourceName");
        source.setClassName("sourceClass");

        DefineModel target = new DefineModel();
        target.setScopeStr("targetScope");
        target.setName("targetName");
        target.setClassName("targetClass");

        DefineModelExposer exposer = new DefineModelExposer();
        exposer.exposeMirror(source); // mirrors into 'exposer' itself

        // Verify that the exposer now has the same state as source
        assertEquals("Scope string should be mirrored", source.getScopeStr(), exposer.getScopeStr());
        assertEquals("Name (inherited) should be mirrored", source.getName(), exposer.getName());
        assertEquals("ClassName (inherited) should be mirrored", source.getClassName(), exposer.getClassName());

        // Ensure that a different target object is NOT modified by the source mirror call
        assertEquals("Target's scopeStr must stay unchanged", "targetScope", target.getScopeStr());
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_withWrongModelType_throwsClassCastException() {
        // Create a Model that is NOT a DefineModel
        ComponentModel notDefine = new ComponentModel();
        DefineModelExposer exposer = new DefineModelExposer();

        // This should raise a ClassCastException because ComponentModel cannot be cast to DefineModel
        exposer.exposeMirror(notDefine);
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks for equals / hashCode contract
    // -------------------------------------------------------------------------

    @Test
    public void testHashCode_consistency() {
        DefineModel model = new DefineModel();
        model.setScopeStr("consistent");
        int firstHash = model.hashCode();

        // Repeated calls must return same value
        for (int i = 0; i < 5; i++) {
            assertEquals("hashCode must be consistent across invocations", firstHash, model.hashCode());
        }

        // Changing mutable state must change hashCode
        model.setScopeStr("changed");
        assertNotEquals("hashCode should change when mutable state changes", firstHash, model.hashCode());
    }

    // -------------------------------------------------------------------------
    // 5. Integration with inherited methods (simple sanity checks)
    // -------------------------------------------------------------------------

    @Test
    public void testInheritedNameProperty() {
        DefineModel model = new DefineModel();
        model.setName("myName");
        assertEquals("Inherited getName should return the value set via setName", "myName", model.getName());
    }

    @Test
    public void testInheritedClassNameProperty() {
        DefineModel model = new DefineModel();
        model.setClassName("myClass");
        assertEquals("Inherited getClassName should return the value set via setClassName", "myClass", model.getClassName());
    }
}
