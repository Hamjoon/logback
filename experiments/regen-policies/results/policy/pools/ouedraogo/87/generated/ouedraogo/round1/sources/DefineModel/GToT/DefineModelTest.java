package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /*** 1. List of public methods (including inherited) ***/
    // DefineModel
    //   public String getScopeStr()
    //   public void setScopeStr(String scopeStr)
    //   public int hashCode()
    //   public boolean equals(Object obj)
    // NamedComponentModel (inherited)
    //   public String getName()
    //   public void setName(String name)
    // ComponentModel (inherited)
    //   public String getClassName()
    //   public void setClassName(String className)
    // Model (inherited)
    //   public String getTag()
    //   public void setTag(String tag)
    //   public int getLineNumber()
    //   public void setLineNumber(int lineNumber)
    //   public java.util.List<Model> getSubModels()
    //   public void addSubModel(Model m)
    //   public String getBodyText()
    //   public void addText(String bodytext)
    //   public String idString()
    //   public void markAsSkipped()
    //   public void deepMarkAsSkipped()
    //   public boolean isSkipped()
    //   public boolean isUnhandled()
    //   public boolean isHandled()
    //   public void markAsHandled()
    //   public String toString()
    //   public int hashCode()
    //   public boolean equals(Object obj)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGetSetScopeStr_basic() {
        DefineModel dm = new DefineModel();
        assertNull("Initially scopeStr should be null", dm.getScopeStr());

        dm.setScopeStr("session");
        assertEquals("Getter should return the value set by setter", "session", dm.getScopeStr());

        dm.setScopeStr(null);
        assertNull("Setter should accept null and getter should return null", dm.getScopeStr());
    }

    @Test
    public void testEquals_reflexiveAndNull() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("app");

        // reflexive
        assertTrue("Object must be equal to itself", dm.equals(dm));

        // comparison with null
        assertFalse("Object must not be equal to null", dm.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("app");

        String other = "some string";
        assertFalse("DefineModel should not be equal to an object of another class", dm.equals(other));
    }

    @Test
    public void testEquals_sameSuperFieldsSameScope() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // same super fields
        dm1.setName("myDefine");
        dm2.setName("myDefine");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");
        dm1.setTag("tag");
        dm2.setTag("tag");
        dm1.setLineNumber(10);
        dm2.setLineNumber(10);

        // same scopeStr
        dm1.setScopeStr("global");
        dm2.setScopeStr("global");

        assertTrue("Objects with identical super fields and scopeStr must be equal", dm1.equals(dm2));
        assertTrue("Equality must be symmetric", dm2.equals(dm1));
    }

    @Test
    public void testEquals_differentScopeStr() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setName("myDefine");
        dm2.setName("myDefine");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");

        dm1.setScopeStr("session");
        dm2.setScopeStr("request");

        assertFalse("Objects with different scopeStr must not be equal", dm1.equals(dm2));
    }

    @Test
    public void testEquals_differentSuperField() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // same scopeStr
        dm1.setScopeStr("global");
        dm2.setScopeStr("global");

        // different name (super field)
        dm1.setName("define1");
        dm2.setName("define2");

        assertFalse("Objects differing in super fields must not be equal", dm1.equals(dm2));
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setName("hashTest");
        dm2.setName("hashTest");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");
        dm1.setScopeStr("scopeA");
        dm2.setScopeStr("scopeA");

        assertTrue("Objects should be equal", dm1.equals(dm2));
        assertEquals("Equal objects must have identical hashCode", dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testHashCode_differenceWhenScopeChanges() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setScopeStr("alpha");
        dm2.setScopeStr("beta");

        // Even if super fields are identical, different scopeStr should lead to different hash codes
        dm1.setName("same");
        dm2.setName("same");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");

        assertNotEquals("Different scopeStr values should produce different hashCodes", dm1.hashCode(), dm2.hashCode());
    }

    /*** 3. Edge‑case / robustness tests ***/

    @Test
    public void testSetScopeStr_emptyString() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("");
        assertEquals("Getter should return empty string when set", "", dm.getScopeStr());
    }

    @Test
    public void testSetScopeStr_veryLongString() {
        DefineModel dm = new DefineModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longStr = sb.toString();
        dm.setScopeStr(longStr);
        assertEquals("Getter must correctly handle very long strings", longStr, dm.getScopeStr());
    }

    @Test
    public void testEquals_selfWithNullScope() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setScopeStr(null);
        dm2.setScopeStr(null);
        dm1.setName("nullScope");
        dm2.setName("nullScope");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");

        assertTrue("Both objects have null scopeStr and identical super fields → equal", dm1.equals(dm2));
        assertEquals(dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testEquals_nullScopeVsNonNullScope() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setScopeStr(null);
        dm2.setScopeStr("nonNull");
        dm1.setName("mixed");
        dm2.setName("mixed");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");

        assertFalse("One object with null scopeStr and another with non‑null must not be equal", dm1.equals(dm2));
    }

    /*** 4. Integration test covering inherited fields together with DefineModel behavior ***/
    @Test
    public void testFullObjectEqualityIncludingAllInheritedFields() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // Populate all inherited fields
        dm1.setName("fullTest");
        dm2.setName("fullTest");
        dm1.setClassName("ch.qos.logback.core.model.DefineModel");
        dm2.setClassName("ch.qos.logback.core.model.DefineModel");
        dm1.setTag("myTag");
        dm2.setTag("myTag");
        dm1.setLineNumber(42);
        dm2.setLineNumber(42);
        dm1.addText("some body");
        dm2.addText("some body");

        // DefineModel specific field
        dm1.setScopeStr("global");
        dm2.setScopeStr("global");

        assertTrue("All fields identical → objects must be equal", dm1.equals(dm2));
        assertEquals(dm1.hashCode(), dm2.hashCode());
    }
}
