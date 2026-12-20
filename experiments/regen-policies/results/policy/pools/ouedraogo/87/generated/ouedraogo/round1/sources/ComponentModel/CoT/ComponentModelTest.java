package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * JUnit 4 test suite for {@link ComponentModel}.
 *
 * The test cases are generated following these steps:
 * 1. List all public methods with their signatures.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases and exception scenarios.
 * 4. Add dedicated tests for those scenarios.
 * 5. Combine everything into a single test class.
 */
public class ComponentModelTest {

    /* -------------------------------------------------
     * 1. Public methods of ComponentModel (including inherited)
     * -------------------------------------------------
     *
     * String getClassName()
     * void setClassName(String className)
     * String toString()
     * int hashCode()
     * boolean equals(Object obj)
     *
     * Inherited (public) from Model (used indirectly in tests):
     * String getTag()
     * void setTag(String tag)
     * String getBodyText()
     * void addText(String bodytext)
     * etc.
     */

    /** Helper that creates a fresh ComponentModel with optional initial values. */
    private ComponentModel createComponent(String tag, String className, String bodyText) {
        ComponentModel cm = new ComponentModel();
        if (tag != null)      cm.setTag(tag);
        if (className != null) cm.setClassName(className);
        if (bodyText != null) cm.addText(bodyText);
        return cm;
    }

    /* -------------------------------------------------
     * 2. Basic tests for each public method
     * ------------------------------------------------- */

    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull("Initial className should be null", cm.getClassName());

        cm.setClassName("com.example.MyClass");
        assertEquals("Getter should return the value set by setter",
                     "com.example.MyClass", cm.getClassName());

        // Reset to null
        cm.setClassName(null);
        assertNull("Setter should accept null", cm.getClassName());
    }

    @Test
    public void testToStringContainsAllFields() {
        ComponentModel cm = createComponent("myTag", "com.example.Foo", "some body");
        String str = cm.toString();

        assertThat(str, containsString("ComponentModel"));
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("className=com.example.Foo"));
        assertThat(str, containsString("bodyText=some body"));
    }

    @Test
    public void testHashCodeConsistency() {
        ComponentModel cm1 = createComponent("t1", "A", "b1");
        ComponentModel cm2 = createComponent("t1", "A", "b1");

        // Objects that are equal must have same hashCode
        assertEquals(cm1, cm2);
        assertEquals(cm1.hashCode(), cm2.hashCode());

        // Changing a relevant field changes hashCode
        cm2.setClassName("B");
        assertNotEquals(cm1, cm2);
        // hashCode may collide by chance; we only assert that it is *likely* different
        // using a simple inequality check (acceptable for unit test purposes)
        assertNotEquals(cm1.hashCode(), cm2.hashCode());
    }

    @Test
    public void testEqualsBasicScenarios() {
        ComponentModel cm1 = createComponent("t", "X", "body");
        ComponentModel cm2 = createComponent("t", "X", "body");
        ComponentModel cm3 = createComponent("t", "Y", "body");
        Model genericModel = new Model(); // plain Model, not a ComponentModel

        // Reflexive
        assertTrue(cm1.equals(cm1));

        // Symmetric & transitive
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));

        // Different className => not equal
        assertFalse(cm1.equals(cm3));

        // Different runtime class => not equal
        assertFalse(cm1.equals(genericModel));

        // Null comparison
        assertFalse(cm1.equals(null));
    }

    /* -------------------------------------------------
     * 3. Edge‑case & exception scenarios
     * -------------------------------------------------
     *
     * Edge cases identified:
     * - className set to null, empty string, very long string.
     * - equals() when compared with an object of another subclass of Model.
     * - mirror() invoked with a Model that is NOT a ComponentModel → ClassCastException.
     *
     * Exception scenario:
     * - Calling the protected mirror() with an incompatible Model should throw ClassCastException.
     */

    @Test
    public void testSetClassNameEdgeCases() {
        ComponentModel cm = new ComponentModel();

        // Empty string
        cm.setClassName("");
        assertEquals("", cm.getClassName());

        // Very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        cm.setClassName(longString);
        assertEquals(longString, cm.getClassName());
    }

    @Test
    public void testEqualsWithDifferentModelSubclass() {
        ComponentModel cm = createComponent("tag", "Cls", "txt");

        // Create an anonymous subclass of Model that is not ComponentModel
        Model other = new Model() {
            private static final long serialVersionUID = 1L;
        };
        other.setTag("tag");
        other.addText("txt");
        // No className field, so equality must be false
        assertFalse(cm.equals(other));
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithIncompatibleModelThrowsException() throws Exception {
        ComponentModel source = createComponent("srcTag", "SrcClass", "srcBody");
        Model incompatible = new Model(); // plain Model, not ComponentModel

        // Use reflection to access the protected mirror method
        Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        // This should throw ClassCastException because the method casts to ComponentModel
        mirrorMethod.invoke(source, incompatible);
    }

    @Test
    public void testMirrorCopiesClassName() throws Exception {
        ComponentModel original = createComponent("origTag", "OriginalClass", "origBody");
        ComponentModel target = createComponent("targetTag", "TargetClass", "targetBody");

        // Use reflection to invoke protected mirror
        Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, original);

        // After mirroring, target's className should match original's
        assertEquals("OriginalClass", target.getClassName());
        // Tag and bodyText are handled by super.mirror (which copies those fields)
        assertEquals("origTag", target.getTag());
        assertEquals("origBody", target.getBodyText());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshComponent() throws Exception {
        // makeNewInstance is protected; invoke via reflection
        ComponentModel prototype = new ComponentModel();
        Method makeNewInstanceMethod = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(prototype);

        assertTrue(newInstance instanceof ComponentModel);
        ComponentModel fresh = (ComponentModel) newInstance;
        // Fresh instance should have null fields
        assertNull(fresh.getClassName());
        assertNull(fresh.getTag());
        assertNull(fresh.getBodyText());
    }
}
