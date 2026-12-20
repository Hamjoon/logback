package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link DependencyDefinition}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal construction and getter behaviour</li>
 *   <li>handling of {@code null} arguments</li>
 *   <li>edge cases such as empty {@code dependee} strings</li>
 *   <li>the fact that the stored {@code Model} reference is the same object supplied to the constructor</li>
 * </ul>
 * </p>
 */
public class DependencyDefinitionTest {

    /**
     * Helper method to create a simple {@link Model} instance with a distinct tag.
     */
    private Model createSampleModel(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    /**
     * Basic happy‑path test: a non‑null {@code Model} and a non‑null, non‑empty {@code String}
     * should be returned unchanged by the getter methods.
     */
    @Test
    public void testConstructorAndGetters_normalValues() {
        Model depender = createSampleModel("myModel");
        String dependee = "myDependee";

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        assertSame("Getter should return the same Model instance supplied to the constructor",
                depender, dd.getDepender());
        assertEquals("Getter should return the same dependee string supplied to the constructor",
                dependee, dd.getDependee());
    }

    /**
     * Edge case: {@code null} {@code Model} (depender) is allowed – the getter must return {@code null}.
     */
    @Test
    public void testConstructor_nullDepender() {
        Model nullDepender = null;
        String dependee = "someDependee";

        DependencyDefinition dd = new DependencyDefinition(nullDepender, dependee);

        assertNull("Getter should return null when constructor received a null depender", dd.getDepender());
        assertEquals("Dependee should still be returned correctly", dependee, dd.getDependee());
    }

    /**
     * Edge case: {@code null} {@code String} (dependee) is allowed – the getter must return {@code null}.
     */
    @Test
    public void testConstructor_nullDependee() {
        Model depender = createSampleModel("modelTag");
        String nullDependee = null;

        DependencyDefinition dd = new DependencyDefinition(depender, nullDependee);

        assertSame("Depender should be returned unchanged", depender, dd.getDepender());
        assertNull("Getter should return null when constructor received a null dependee", dd.getDependee());
    }

    /**
     * Edge case: empty {@code String} as dependee – this is a valid value and should be returned as‑is.
     */
    @Test
    public void testConstructor_emptyDependee() {
        Model depender = createSampleModel("modelTag");
        String emptyDependee = "";

        DependencyDefinition dd = new DependencyDefinition(depender, emptyDependee);

        assertSame("Depender should be unchanged", depender, dd.getDepender());
        assertEquals("Empty dependee string should be returned unchanged", emptyDependee, dd.getDependee());
    }

    /**
     * Verify that the {@code Model} reference stored inside {@link DependencyDefinition}
     * is the same object passed to the constructor (i.e., no defensive copy is made).
     * Changing the model after construction must be observable through the getter.
     */
    @Test
    public void testDependerReferenceIsLive() {
        Model original = createSampleModel("originalTag");
        DependencyDefinition dd = new DependencyDefinition(original, "someDep");

        // Mutate the original model
        original.setTag("modifiedTag");

        // The getter should reflect the mutation because the same instance is stored
        assertEquals("The stored Model reference should reflect runtime changes",
                "modifiedTag", dd.getDepender().getTag());
    }

    /**
     * Verify that the {@code Model} returned by {@link DependencyDefinition#getDepender()}
     * is the exact same instance (identity test) even when the model contains sub‑models.
     */
    @Test
    public void testDependerWithSubModels() {
        Model parent = createSampleModel("parent");
        Model child = createSampleModel("child");
        parent.addSubModel(child);

        DependencyDefinition dd = new DependencyDefinition(parent, "dep");

        assertSame("Depender should be the same parent instance supplied to the constructor",
                parent, dd.getDepender());
        assertEquals("Sub‑model count should be preserved",
                1, dd.getDepender().getSubModels().size());
        assertSame("Sub‑model instance should be the same as added",
                child, dd.getDepender().getSubModels().get(0));
    }
}
