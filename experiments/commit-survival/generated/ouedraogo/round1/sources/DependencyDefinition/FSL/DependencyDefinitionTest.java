package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the supplied {@link Model}
     * and dependency name and that the getters return the exact same objects.
     */
    @Test
    public void testConstructorAndGetters() {
        Model model = new Model();
        model.setTag("myTag");
        model.setLineNumber(42);

        String dependencyName = "my.dependency";

        DependencyDefinition def = new DependencyDefinition(model, dependencyName);

        // the same reference should be returned
        assertSame("Depender reference should be identical", model, def.getDepender());
        assertEquals("Dependee string should be identical", dependencyName, def.getDependee());

        // mutate the model after construction – the getter should reflect the mutation
        model.setTag("changedTag");
        assertEquals("changedTag", def.getDepender().getTag());
    }

    /**
     * The {@code depender} argument may be {@code null}. The getter must return {@code null}
     * in that case while still returning the correct dependency name.
     */
    @Test
    public void testNullDepender() {
        String dependencyName = "only.dependency";
        DependencyDefinition def = new DependencyDefinition(null, dependencyName);

        assertNull("Depender should be null", def.getDepender());
        assertEquals("Dependee should be the supplied string", dependencyName, def.getDependee());
    }

    /**
     * The {@code dependee} argument may be {@code null}. The getter must return {@code null}
     * while still returning the correct {@code Model} reference.
     */
    @Test
    public void testNullDependee() {
        Model model = new Model();
        DependencyDefinition def = new DependencyDefinition(model, null);

        assertSame("Depender should be the supplied model", model, def.getDepender());
        assertNull("Dependee should be null", def.getDependee());
    }

    /**
     * Both arguments may be {@code null}. Verify that getters handle this gracefully.
     */
    @Test
    public void testBothNull() {
        DependencyDefinition def = new DependencyDefinition(null, null);

        assertNull("Depender should be null", def.getDepender());
        assertNull("Dependee should be null", def.getDependee());
    }

    /**
     * Ensure that the {@code DependencyDefinition} does not create copies of the
     * supplied {@link Model}. Changing the original model after construction must be
     * visible through the getter because the same instance is stored.
     */
    @Test
    public void testDependerReferenceIsNotCopied() {
        Model original = new Model();
        original.setTag("originalTag");
        DependencyDefinition def = new DependencyDefinition(original, "some.dep");

        // Change the original model
        original.setTag("newTag");
        original.setLineNumber(99);

        // The getter should reflect those changes (same instance)
        Model returned = def.getDepender();
        assertSame("Returned Model should be the same instance as the original", original, returned);
        assertEquals("Tag should reflect the update", "newTag", returned.getTag());
        assertEquals("Line number should reflect the update", 99, returned.getLineNumber());
    }

    /**
     * Verify that two {@code DependencyDefinition} objects with identical constructor
     * arguments are independent objects (i.e., they do not share internal state).
     */
    @Test
    public void testIndependentInstances() {
        Model modelA = new Model();
        Model modelB = new Model();
        modelA.setTag("A");
        modelB.setTag("B");

        String dep = "shared.dep";

        DependencyDefinition def1 = new DependencyDefinition(modelA, dep);
        DependencyDefinition def2 = new DependencyDefinition(modelB, dep);

        // Ensure getters return the correct, distinct references
        assertSame(modelA, def1.getDepender());
        assertSame(modelB, def2.getDepender());
        assertEquals(dep, def1.getDependee());
        assertEquals(dep, def2.getDependee());

        // Mutate one model and verify it does not affect the other definition
        modelA.setTag("changedA");
        assertEquals("changedA", def1.getDepender().getTag());
        assertEquals("B", def2.getDepender().getTag());
    }
}
