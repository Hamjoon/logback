package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyDefinitionTest {

    /**
     * Lists all public members of {@link DependencyDefinition}.
     *
     * <pre>
     * public DependencyDefinition(Model depender, String dependee)
     * public String getDependee()
     * public Model getDepender()
     * </pre>
     */

    /**
     * Basic happy‑path test: a non‑null {@link Model} and a regular
     * non‑empty {@code String} are passed to the constructor and the
     * getters must return exactly the same objects.
     */
    @Test
    public void testConstructorAndGetters_normal() {
        Model model = new Model();
        model.setTag("myTag");
        String dependency = "myDependency";

        DependencyDefinition def = new DependencyDefinition(model, dependency);

        assertSame("getDepender() should return the same Model instance supplied to the constructor",
                model, def.getDepender());
        assertEquals("getDependee() should return the same String supplied to the constructor",
                dependency, def.getDependee());
    }

    /**
     * Verify that the class accepts a {@code null} {@link Model}
     * (the constructor does not forbid it) and that {@link #getDepender()}
     * returns {@code null} in that case.
     */
    @Test
    public void testConstructorWithNullDepender() {
        String dependency = "someDep";
        DependencyDefinition def = new DependencyDefinition(null, dependency);

        assertNull("When a null Model is supplied, getDepender() must return null", def.getDepender());
        assertEquals("Dependency string must still be stored correctly", dependency, def.getDependee());
    }

    /**
     * Verify that a {@code null} dependency {@link String} is accepted
     * and returned unchanged.
     */
    @Test
    public void testConstructorWithNullDependee() {
        Model model = new Model();
        DependencyDefinition def = new DependencyDefinition(model, null);

        assertSame("Model reference must be preserved", model, def.getDepender());
        assertNull("When a null dependency string is supplied, getDependee() must return null", def.getDependee());
    }

    /**
     * An empty dependency string is a valid value; the getter should
     * return the exact empty string that was supplied.
     */
    @Test
    public void testConstructorWithEmptyDependee() {
        Model model = new Model();
        String emptyDep = "";
        DependencyDefinition def = new DependencyDefinition(model, emptyDep);

        assertSame("Model reference must be preserved", model, def.getDepender());
        assertEquals("Empty dependency string must be returned unchanged", emptyDep, def.getDependee());
    }

    /**
     * The {@link DependencyDefinition} stores the reference to the
     * {@link Model} object, not a defensive copy. Changing the Model
     * after construction must be visible through the getter.
     */
    @Test
    public void testDependerReferenceIsLive() {
        Model model = new Model();
        model.setTag("initialTag");
        DependencyDefinition def = new DependencyDefinition(model, "dep");

        // mutate the original Model
        model.setTag("modifiedTag");

        assertEquals("The getter should reflect the mutated state of the Model",
                "modifiedTag", def.getDepender().getTag());
    }

    /**
     * Because {@link String} is immutable, reassigning the original
     * variable after construction must not affect the stored value.
     */
    @Test
    public void testDependeeStringImmutability() {
        Model model = new Model();
        String original = new String("original"); // ensure a distinct object
        DependencyDefinition def = new DependencyDefinition(model, original);

        // reassign the variable – does not affect the stored reference
        original = "changed";

        assertEquals("The stored dependency string must remain the original value",
                "original", def.getDependee());
    }

    /**
     * Verify that {@link DependencyDefinition#getDependee()} never
     * returns a mutable object that could be altered through the
     * returned reference. This is implicitly guaranteed by the use of
     * {@link String}, but the test documents the expectation.
     */
    @Test
    public void testDependeeIsImmutable() {
        Model model = new Model();
        String dep = "immutable";
        DependencyDefinition def = new DependencyDefinition(model, dep);

        // Attempt to modify the returned String (which is impossible)
        // The only thing we can test is that the reference is still equal.
        assertThat(def.getDependee(), is(equalTo(dep)));
    }
}
