package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Verify that the constructor correctly stores the provided {@link Model}
     * (depender) and {@link String} (dependee) and that the accessor methods
     * return the exact same objects.
     */
    @Test
    public void testConstructorAndAccessorsTypicalValues() {
        // create a simple Model instance
        Model depender = new Model();
        depender.setTag("myTag");
        depender.setLineNumber(42);
        String dependee = "some-dependency";

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        // getters must return the same instances that were passed in
        assertSame("Depender should be the same instance supplied to the constructor",
                depender, dd.getDepender());
        assertEquals("Dependee should be equal to the string supplied to the constructor",
                dependee, dd.getDependee());
    }

    /**
     * Edge case: both arguments are {@code null}. The class does not guard
     * against nulls, so the getters should simply return {@code null}.
     */
    @Test
    public void testConstructorWithNullArguments() {
        DependencyDefinition dd = new DependencyDefinition(null, null);
        assertNull("Depender should be null when constructed with null", dd.getDepender());
        assertNull("Dependee should be null when constructed with null", dd.getDependee());
    }

    /**
     * Edge case: empty string for dependee. Verify that the empty string is
     * preserved and returned unchanged.
     */
    @Test
    public void testEmptyDependeeString() {
        Model depender = new Model();
        String emptyDependee = "";
        DependencyDefinition dd = new DependencyDefinition(depender, emptyDependee);
        assertSame(depender, dd.getDepender());
        assertEquals("Dependee should be the empty string supplied", emptyDependee, dd.getDependee());
    }

    /**
     * Verify that modifications to the {@link Model} after the {@link DependencyDefinition}
     * has been created are reflected when accessed through {@code getDepender()},
     * because the class stores the reference, not a copy.
     */
    @Test
    public void testDependerReferenceIsLive() {
        Model depender = new Model();
        depender.setTag("initialTag");
        DependencyDefinition dd = new DependencyDefinition(depender, "dep");

        // Change the Model after construction
        depender.setTag("modifiedTag");
        depender.setLineNumber(99);

        Model retrieved = dd.getDepender();
        assertSame("Getter should return the same Model instance (reference equality)", depender, retrieved);
        assertEquals("Tag change should be visible through the retrieved Model", "modifiedTag", retrieved.getTag());
        assertEquals("Line number change should be visible through the retrieved Model", 99, retrieved.getLineNumber());
    }

    /**
     * Ensure that the class does not accidentally share mutable internal state
     * between two distinct {@link DependencyDefinition} instances.
     */
    @Test
    public void testDistinctInstancesDoNotShareState() {
        Model dependerA = new Model();
        Model dependerB = new Model();
        String dependeeA = "A";
        String dependeeB = "B";

        DependencyDefinition ddA = new DependencyDefinition(dependerA, dependeeA);
        DependencyDefinition ddB = new DependencyDefinition(dependerB, dependeeB);

        // Verify each instance returns its own values
        assertSame(dependerA, ddA.getDepender());
        assertSame(dependerB, ddB.getDepender());
        assertEquals(dependeeA, ddA.getDependee());
        assertEquals(dependeeB, ddB.getDependee());

        // Mutate the first Model and ensure it does NOT affect the second DependencyDefinition
        dependerA.setTag("changed");
        assertNull("Second depender should still have null tag (unchanged)", ddB.getDepender().getTag());
    }
}
