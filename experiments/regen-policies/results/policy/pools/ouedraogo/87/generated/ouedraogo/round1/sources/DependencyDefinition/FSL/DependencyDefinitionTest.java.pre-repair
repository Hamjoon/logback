package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the provided {@link Model} and
     * dependency name and that the getters return exactly those objects.
     */
    @Test
    public void testConstructorAndGetters() {
        Model model = new Model();
        model.setTag("originalTag");
        model.setLineNumber(42);

        String dependency = "myDependency";

        DependencyDefinition dd = new DependencyDefinition(model, dependency);

        // the same Model instance should be returned
        assertSame("Depender should be the exact instance passed to the constructor",
                model, dd.getDepender());

        // the same String instance should be returned (String is immutable)
        assertSame("Dependee should be the exact instance passed to the constructor",
                dependency, dd.getDependee());

        // sanity check of the values
        assertEquals("myDependency", dd.getDependee());
        assertEquals("originalTag", dd.getDepender().getTag());
        assertEquals(42, dd.getDepender().getLineNumber());
    }

    /**
     * Ensure that a {@code null} depender is handled gracefully.
     */
    @Test
    public void testNullDepender() {
        DependencyDefinition dd = new DependencyDefinition(null, "someDep");
        assertNull("Depender should be null when null is supplied", dd.getDepender());
        assertEquals("someDep", dd.getDependee());
    }

    /**
     * Ensure that a {@code null} dependee is handled gracefully.
     */
    @Test
    public void testNullDependee() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, null);
        assertSame("Depender should still be the model we passed", model, dd.getDepender());
        assertNull("Dependee should be null when null is supplied", dd.getDependee());
    }

    /**
     * Verify both arguments can be {@code null} without throwing.
     */
    @Test
    public void testBothNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);
        assertNull("Depender should be null", dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    /**
     * The {@link Model} stored inside the definition is the same reference.
     * Mutating the model after construction must be visible through the getter.
     */
    @Test
    public void testDependerMutabilityIsReflected() {
        Model model = new Model();
        model.setTag("initial");
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Change the model after the DependencyDefinition has been created
        model.setTag("updated");
        model.setLineNumber(99);
        model.addText("some body text");

        Model retrieved = dd.getDepender();
        assertSame("Getter should return the original model reference", model, retrieved);
        assertEquals("updated", retrieved.getTag());
        assertEquals(99, retrieved.getLineNumber());
        assertEquals("some body text", retrieved.getBodyText());
    }

    /**
     * Using {@link Model#duplicate(Model)} creates a *different* instance.
     * The DependencyDefinition must still hold the original instance, not the duplicate.
     */
    @Test
    public void testOriginalModelIsKeptNotDuplicate() {
        Model original = new Model();
        original.setTag("origTag");
        Model copy = Model.duplicate(original);

        // sanity check that duplicate really returns a different object
        assertNotSame("Duplicate should be a different instance", original, copy);
        assertEquals("Duplicate should be equal in content", original, copy);

        DependencyDefinition dd = new DependencyDefinition(original, "dep");
        assertSame("Depender must be the original instance, not the duplicate", original, dd.getDepender());
        assertNotSame("Depender must not be the duplicate instance", copy, dd.getDepender());
    }

    /**
     * Verify that the stored dependency string is immutable – changing a variable
     * that originally referenced the same string does not affect the stored value.
     */
    @Test
    public void testDependeeStringImmutability() {
        String dep = new String("immutableDep"); // ensure a distinct object
        DependencyDefinition dd = new DependencyDefinition(new Model(), dep);

        // Reassign the original variable to a different string
        dep = "different";

        // The DependencyDefinition must still hold the original string value
        assertEquals("immutableDep", dd.getDependee());
        assertNotEquals(dep, dd.getDependee());
    }
}
