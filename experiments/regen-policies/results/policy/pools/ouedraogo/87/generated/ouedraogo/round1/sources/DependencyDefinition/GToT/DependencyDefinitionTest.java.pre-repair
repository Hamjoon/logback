package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DependencyDefinition}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal construction with non‑null arguments</li>
 *   <li>Construction with {@code null} arguments (both {@code depender} and {@code dependee})</li>
 *   <li>Behaviour of the accessor methods {@code getDepender()} and {@code getDependee()}</li>
 *   <li>Reference equality guarantees (the getters must return the exact objects passed to the constructor)</li>
 *   <li>Edge cases such as empty strings for the {@code dependee}</li>
 * </ul>
 *
 * <p>No mocking is required – real {@link Model} instances are created using the public no‑arg constructor.
 */
public class DependencyDefinitionTest {

    /**
     * Helper that creates a fresh {@link Model} with a distinct tag.
     */
    private Model createModel(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void constructorAndGetters_normalValues() {
        Model depender = createModel("depender");
        String dependee = "myDependee";

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        // verify that getters return the exact same objects that were supplied
        assertSame("getDepender() should return the same Model instance passed to the constructor",
                depender, dd.getDepender());
        assertEquals("getDependee() should return the same String value passed to the constructor",
                dependee, dd.getDependee());
    }

    @Test
    public void constructor_nullDepender() {
        Model depender = null;
        String dependee = "someDependee";

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        assertNull("getDepender() must return null when a null depender is supplied", dd.getDepender());
        assertEquals("getDependee() must still return the supplied non‑null string",
                dependee, dd.getDependee());
    }

    @Test
    public void constructor_nullDependee() {
        Model depender = createModel("onlyDepender");
        String dependee = null;

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        assertSame("getDepender() must return the supplied Model instance", depender, dd.getDepender());
        assertNull("getDependee() must return null when a null dependee is supplied", dd.getDependee());
    }

    @Test
    public void constructor_nullBothArguments() {
        DependencyDefinition dd = new DependencyDefinition(null, null);

        assertNull("Both getters must return null when both constructor arguments are null",
                dd.getDepender());
        assertNull("Both getters must return null when both constructor arguments are null",
                dd.getDependee());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void constructor_emptyDependeeString() {
        Model depender = createModel("depender");
        String dependee = ""; // empty string is a valid value for a dependency name

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        assertSame(depender, dd.getDepender());
        assertEquals("Empty string should be returned unchanged", dependee, dd.getDependee());
    }

    @Test
    public void getDepender_returnsMutableReference() {
        Model original = createModel("originalTag");
        DependencyDefinition dd = new DependencyDefinition(original, "dep");

        // modify the Model after construction
        original.setTag("modifiedTag");

        // the getter must reflect the mutation because it returns the same reference
        assertSame("Getter must return the same mutable Model instance",
                original, dd.getDepender());
        assertEquals("The modified tag must be visible through the getter",
                "modifiedTag", dd.getDepender().getTag());
    }

    @Test
    public void getDependee_isImmutableString() {
        Model depender = createModel("depender");
        String original = new String("immutable"); // explicit new String to emphasise immutability
        DependencyDefinition dd = new DependencyDefinition(depender, original);

        // Strings are immutable; any attempt to "change" creates a new instance.
        String changed = original.concat("Changed");

        // The DependencyDefinition must still hold the original value.
        assertEquals("Dependee should remain the original string", original, dd.getDependee());
        assertNotSame("Changed string is a different instance", dd.getDependee(), changed);
    }

    // -------------------------------------------------------------------------
    //  Defensive tests – ensure no unexpected exceptions are thrown
    // -------------------------------------------------------------------------

    @Test
    public void gettersNeverThrowException() {
        DependencyDefinition dd = new DependencyDefinition(null, null);
        // Calling getters on a fully null‑initialized instance must not throw.
        try {
            dd.getDepender();
            dd.getDependee();
        } catch (Exception e) {
            fail("Getter methods should never throw an exception, but caught: " + e);
        }
    }
}
