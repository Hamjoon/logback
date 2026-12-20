package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the provided {@link Model}
     * (depender) and dependency name (dependee) and that the getter methods
     * return the exact same objects/values.
     */
    @Test
    public void testConstructorAndGetters_basic() {
        Model model = new Model();
        model.setTag("myTag");
        model.setLineNumber(42);

        String dependencyName = "some.dependency";

        DependencyDefinition dd = new DependencyDefinition(model, dependencyName);

        // The same Model instance must be returned (reference equality)
        assertSame("Depender should be the same instance passed to the constructor",
                model, dd.getDepender());

        // The dependency string must be exactly the one supplied
        assertEquals("Dependee should match the string passed to the constructor",
                dependencyName, dd.getDependee());

        // Ensure that the DependencyDefinition does not alter the Model's state
        assertEquals("Model tag must remain unchanged", "myTag", model.getTag());
        assertEquals("Model line number must remain unchanged", 42, model.getLineNumber());
    }

    /**
     * The {@code depender} argument may be {@code null}. The getter must
     * return {@code null} in that case while still returning the correct
     * {@code dependee} value.
     */
    @Test
    public void testConstructor_nullDepender() {
        String dependencyName = "onlyDep";

        DependencyDefinition dd = new DependencyDefinition(null, dependencyName);

        assertNull("Depender should be null when passed as null", dd.getDepender());
        assertEquals("Dependee should still be returned correctly", dependencyName, dd.getDependee());
    }

    /**
     * The {@code dependee} argument may be {@code null}. The getter must
     * return {@code null} while still returning the correct {@code depender}
     * instance.
     */
    @Test
    public void testConstructor_nullDependee() {
        Model model = new Model();
        model.setTag("tag");

        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender must be the same instance passed in", model, dd.getDepender());
        assertNull("Dependee should be null when passed as null", dd.getDependee());
    }

    /**
     * Both arguments may be {@code null}. The getters must reflect that.
     */
    @Test
    public void testConstructor_bothNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);

        assertNull("Depender should be null", dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    /**
     * Using a duplicated {@link Model} instance should still be stored and
     * returned unchanged. This test also demonstrates that the reference stored
     * is the one supplied to the constructor, not a copy.
     */
    @Test
    public void testConstructor_withDuplicateModel() {
        Model original = new Model();
        original.setTag("original");
        original.setLineNumber(7);

        // Duplicate creates a new Model instance with the same content
        Model duplicate = Model.duplicate(original);
        duplicate.setTag("duplicate"); // change a field to differentiate

        DependencyDefinition dd = new DependencyDefinition(duplicate, "dupDep");

        // The getter must return the duplicate instance, not the original
        assertSame("Depender should be the duplicate instance supplied", duplicate, dd.getDepender());
        assertEquals("Dependee must match", "dupDep", dd.getDependee());

        // Verify that the duplicate's state is preserved
        assertEquals("Duplicate tag must be as set", "duplicate", dd.getDepender().getTag());
        assertEquals("Duplicate line number must be unchanged", 7, dd.getDepender().getLineNumber());
    }

    /**
     * Ensure that calling the getters multiple times returns consistent
     * results (no side‑effects).
     */
    @Test
    public void testGettersIdempotent() {
        Model model = new Model();
        String dep = "idempotentDep";

        DependencyDefinition dd = new DependencyDefinition(model, dep);

        for (int i = 0; i < 5; i++) {
            assertSame("Depender getter must always return the same object", model, dd.getDepender());
            assertEquals("Dependee getter must always return the same string", dep, dd.getDependee());
        }
    }
}
