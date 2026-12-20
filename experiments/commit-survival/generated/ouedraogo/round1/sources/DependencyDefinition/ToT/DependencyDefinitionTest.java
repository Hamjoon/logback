package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the provided depender and dependee
     * and that the corresponding getters return the exact same objects/values.
     */
    @Test
    public void testConstructorAndGetters() {
        Model model = new Model();
        model.setTag("myTag");
        model.setLineNumber(42);
        String dependeeName = "some.dependee";

        DependencyDefinition dd = new DependencyDefinition(model, dependeeName);

        // getters should return the same references / values that were passed in
        assertSame("Depender reference should be the same as the one supplied", model, dd.getDepender());
        assertEquals("Dependee string should be the same as the one supplied", dependeeName, dd.getDependee());
    }

    /**
     * Verify that a {@code null} dependee is accepted and returned unchanged.
     */
    @Test
    public void testNullDependee() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender reference should still be the supplied model", model, dd.getDepender());
        assertNull("Dependee should be null when constructed with null", dd.getDependee());
    }

    /**
     * Verify that a {@code null} depender is accepted and returned unchanged.
     */
    @Test
    public void testNullDepender() {
        String dependeeName = "only.dependee";
        DependencyDefinition dd = new DependencyDefinition(null, dependeeName);

        assertNull("Depender should be null when constructed with null", dd.getDepender());
        assertEquals("Dependee should be the supplied string", dependeeName, dd.getDependee());
    }

    /**
     * Verify that changes made to the depender after the {@code DependencyDefinition}
     * has been created are reflected when accessing the depender through the getter.
     * This confirms that the class stores the reference, not a copy.
     */
    @Test
    public void testDependerMutationIsVisible() {
        Model model = new Model();
        model.setTag("initialTag");
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Mutate the original model
        model.setTag("modifiedTag");
        model.setLineNumber(100);

        // The getter should return the same (mutated) instance
        Model retrieved = dd.getDepender();
        assertSame("Getter should return the same instance after mutation", model, retrieved);
        assertEquals("Tag change should be visible through the getter", "modifiedTag", retrieved.getTag());
        assertEquals("Line number change should be visible through the getter", 100, retrieved.getLineNumber());
    }

    /**
     * Verify that two distinct {@code DependencyDefinition} objects with identical
     * depender and dependee are *not* the same instance and that their getters
     * return equal but distinct objects where appropriate.
     */
    @Test
    public void testDistinctInstancesWithSameData() {
        Model model1 = new Model();
        model1.setTag("tag1");
        Model model2 = new Model();
        model2.setTag("tag1"); // same logical content but different instance

        String dependee = "shared.dependee";

        DependencyDefinition dd1 = new DependencyDefinition(model1, dependee);
        DependencyDefinition dd2 = new DependencyDefinition(model2, dependee);

        // Instances must be distinct
        assertNotSame("DependencyDefinition instances should be distinct", dd1, dd2);

        // Their getters should return the respective Model instances (different objects)
        assertNotSame("Depender models should be distinct instances", dd1.getDepender(), dd2.getDepender());

        // Dependee strings should be equal (String literals may be interned, but we check equality)
        assertEquals("Dependee strings should be equal", dd1.getDependee(), dd2.getDependee());
    }

    /**
     * Verify that the class does not perform any unexpected side‑effects
     * such as automatically marking the depender as handled or skipped.
     */
    @Test
    public void testNoSideEffectsOnModelState() {
        Model model = new Model();
        model.markAsHandled(); // set a known state
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // The state of the model should remain unchanged by the constructor
        assertTrue("Model should remain handled after DependencyDefinition construction", model.isHandled());

        // Reset state and ensure no other flags are altered
        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());
        assertTrue("Model should still be handled after being marked as skipped", model.isHandled());
    }
}
