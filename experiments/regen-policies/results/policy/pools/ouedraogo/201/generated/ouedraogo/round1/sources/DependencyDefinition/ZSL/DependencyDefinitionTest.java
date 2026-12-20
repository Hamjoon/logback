package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the provided depender and dependee
     * and that the getter methods return the exact same objects.
     */
    @Test
    public void testConstructorAndGetters() {
        // Prepare a Model instance with some identifiable state
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);

        String dependencyName = "myDependency";

        DependencyDefinition dd = new DependencyDefinition(model, dependencyName);

        // The getters should return the same objects that were passed to the constructor
        assertSame("Depender should be the exact same Model instance", model, dd.getDepender());
        assertEquals("Dependee should be the exact same String value", dependencyName, dd.getDependee());

        // Verify that the Model's state is unchanged by the DependencyDefinition
        assertEquals("Tag should remain unchanged", "testTag", dd.getDepender().getTag());
        assertEquals("Line number should remain unchanged", 42, dd.getDepender().getLineNumber());
    }

    /**
     * Ensure that a null dependee is handled gracefully (the class does not
     * enforce non‑null checks). The getter should simply return null.
     */
    @Test
    public void testNullDependee() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender should still be the provided Model instance", model, dd.getDepender());
        assertNull("Dependee should be null when constructed with null", dd.getDependee());
    }

    /**
     * Ensure that a null depender is handled gracefully. The getter should
     * simply return null.
     */
    @Test
    public void testNullDepender() {
        String dependencyName = "someDep";
        DependencyDefinition dd = new DependencyDefinition(null, dependencyName);

        assertNull("Depender should be null when constructed with null", dd.getDepender());
        assertEquals("Dependee should be the provided string", dependencyName, dd.getDependee());
    }

    /**
     * Because DependencyDefinition stores the reference to the Model, any
     * mutation performed on the original Model after construction must be
     * visible through the getter.
     */
    @Test
    public void testDependerReferenceIsLive() {
        Model model = new Model();
        model.setTag("initialTag");
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Mutate the original Model
        model.setTag("updatedTag");
        model.setLineNumber(99);

        // The getter should reflect the updated state
        Model retrieved = dd.getDepender();
        assertEquals("Updated tag should be visible through getter", "updatedTag", retrieved.getTag());
        assertEquals("Updated line number should be visible through getter", 99, retrieved.getLineNumber());
    }

    /**
     * Verify that two distinct DependencyDefinition objects are independent
     * even when they share the same dependee string value.
     */
    @Test
    public void testDistinctInstances() {
        Model model1 = new Model();
        Model model2 = new Model();

        String commonDep = "commonDep";

        DependencyDefinition dd1 = new DependencyDefinition(model1, commonDep);
        DependencyDefinition dd2 = new DependencyDefinition(model2, commonDep);

        // They should not be the same instance
        assertNotSame("Two DependencyDefinition instances must be distinct objects", dd1, dd2);

        // Their dependers must be different
        assertNotSame("Dependers should be different Model instances", dd1.getDepender(), dd2.getDepender());

        // Dependee strings are equal but not necessarily the same object (String literals may be interned)
        assertEquals("Dependee values should be equal", dd1.getDependee(), dd2.getDependee());
    }
}
