package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Objects;

/**
 * JUnit‑4 test suite for {@link ComponentModel}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List all public methods (including inherited ones that are overridden).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Provide dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 */
public class ComponentModelTest {

    /* --------------------------------------------------------------------- */
    /* 1. PUBLIC METHOD SIGNATURES                                           */
    /* --------------------------------------------------------------------- */
    // From ComponentModel (including overrides)
    //   public String getClassName()
    //   public void setClassName(String className)
    //   public String toString()
    //   public int hashCode()
    //   public boolean equals(Object obj)
    //
    // From Model (overridden in ComponentModel)
    //   public String toString()          // already listed
    //   public int hashCode()            // already listed
    //   public boolean equals(Object obj) // already listed
    //
    // No other public methods are introduced in ComponentModel.

    /* --------------------------------------------------------------------- */
    /* Helper subclass to expose protected members for testing                */
    /* --------------------------------------------------------------------- */
    private static class TestableComponentModel extends ComponentModel {
        /** expose makeNewInstance() */
        public ComponentModel makeNewInstancePublic() {
            return super.makeNewInstance();
        }

        /** expose mirror(Model) */
        public void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 2. BASIC FUNCTIONALITY TESTS                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetClassName_basic() {
        ComponentModel cm = new ComponentModel();
        assertNull("Initial className should be null", cm.getClassName());

        cm.setClassName("com.example.MyClass");
        assertEquals("Getter should return the value set by setter",
                "com.example.MyClass", cm.getClassName());
    }

    @Test
    public void testToString_containsAllFields() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("org.sample.Class");
        cm.addText("some body text");

        String s = cm.toString();

        assertThat(s, allOf(
                startsWith("ComponentModel [tag="),
                containsString("tag=myTag"),
                containsString("className=org.sample.Class"),
                containsString("bodyText=some body text"),
                endsWith("]"))
        );
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        a.setTag("t1");
        a.setClassName("A");
        a.addText("txt");

        b.setTag("t1");
        b.setClassName("A");
        b.addText("txt");

        assertTrue("Objects with same state must be equal", a.equals(b));
        assertEquals("Equal objects must have identical hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_reflexiveSymmetricTransitive() {
        ComponentModel a = new ComponentModel();
        a.setClassName("X");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        ComponentModel b = new ComponentModel();
        b.setClassName("X");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        ComponentModel c = new ComponentModel();
        c.setClassName("X");
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testMakeNewInstance_returnsFreshComponentModel() {
        TestableComponentModel wrapper = new TestableComponentModel();
        ComponentModel newInstance = wrapper.makeNewInstancePublic();

        assertNotNull("makeNewInstance should never return null", newInstance);
        assertNotSame("Returned instance must be a new object", wrapper, newInstance);
        assertNull("New instance should have null className by default", newInstance.getClassName());
    }

    @Test
    public void testMirror_copiesAllRelevantFields() {
        // source model with several fields set
        ComponentModel source = new ComponentModel();
        source.setTag("sourceTag");
        source.setClassName("source.Class");
        source.addText("source body");

        // target model with different initial values
        ComponentModel target = new ComponentModel();
        target.setTag("targetTag");
        target.setClassName("target.Class");
        target.addText("target body");

        // invoke protected mirror via the testable subclass
        TestableComponentModel wrapper = new TestableComponentModel();
        wrapper.mirrorPublic(source);

        // after mirroring, wrapper should have copied the fields from source
        assertEquals("Tag must be mirrored", source.getTag(), wrapper.getTag());
        assertEquals("className must be mirrored", source.getClassName(), wrapper.getClassName());
        assertEquals("bodyText must be mirrored", source.getBodyText(), wrapper.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /* 3. EDGE CASES & EXCEPTION SCENARIOS                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetClassName_nullValue() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName(null);
        assertNull("className should be null after setting null", cm.getClassName());

        // toString must handle null gracefully
        String s = cm.toString();
        assertThat(s, containsString("className=null"));
    }

    @Test
    public void testSetClassName_emptyString() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("");
        assertEquals("Empty string should be stored as‑is", "", cm.getClassName());

        String s = cm.toString();
        assertThat(s, containsString("className=")); // will be empty after '='
    }

    @Test
    public void testSetClassName_veryLongString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        ComponentModel cm = new ComponentModel();
        cm.setClassName(longString);
        assertEquals("Long className must be stored completely", longString, cm.getClassName());

        // Ensure toString does not throw and contains the long value (or a prefix)
        String s = cm.toString();
        assertThat(s, containsString(longString.substring(0, 20)));
    }

    @Test
    public void testEquals_nullAndDifferentClass() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("X");

        assertFalse("ComponentModel must not be equal to null", cm.equals(null));
        assertFalse("ComponentModel must not be equal to an unrelated type",
                cm.equals("some string"));
    }

    @Test
    public void testEquals_differentClassName() {
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        a.setClassName("A");
        b.setClassName("B");

        // also ensure other inherited fields are equal to isolate className effect
        a.setTag("sameTag");
        b.setTag("sameTag");
        a.addText("sameBody");
        b.addText("sameBody");

        assertFalse("Objects with different className must not be equal", a.equals(b));
    }

    @Test
    public void testHashCode_changeAfterClassNameModified() {
        ComponentModel cm = new ComponentModel();
        int hashBefore = cm.hashCode();

        cm.setClassName("newClass");
        int hashAfter = cm.hashCode();

        // hashCode is allowed to change when the object's state changes
        assertNotEquals("hashCode should reflect state change", hashBefore, hashAfter);
    }

    /* --------------------------------------------------------------------- */
    /* 4. COMBINED TEST FILE (already wrapped by the markers)                */
    /* --------------------------------------------------------------------- */
}
