package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DependencyDefinition}.
 *
 * The class under test is deliberately simple – it only stores a {@link Model}
 * (the depender) and a {@link String} (the dependee) and provides getters.
 * Nevertheless we cover:
 *
 * <ul>
 *   <li>Typical usage – non‑null arguments.</li>
 *   <li>Edge cases – {@code null} arguments for either field.</li>
 *   <li>Reference semantics – the stored {@code Model} is the exact same
 *       instance supplied to the constructor.</li>
 *   <li>State mutation – changes to the {@code Model} after construction are
 *       observable through the getter (because the reference is retained).</li>
 *   <li>Object identity – two distinct {@code DependencyDefinition} instances
 *       with identical data are not the same object.</li>
 * </ul>
 *
 * No mocking framework is used; we instantiate real {@link Model} objects,
 * as required by the problem statement.
 */
public class DependencyDefinitionTest {

    /** Helper creates a fresh Model with identifiable state. */
    private Model createModel(String tag, int lineNumber) {
        Model model = new Model();
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        return model;
    }

    /* --------------------------------------------------------------------- */
    /*  Test the constructor and the getDepender() / getDependee() contract.  */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldStoreDependerAndDependee() {
        Model depender = createModel("myTag", 42);
        String dependee = "someDependee";

        DependencyDefinition dd = new DependencyDefinition(depender, dependee);

        // The getters must return the exact objects supplied to the constructor.
        assertSame("Depender reference must be identical", depender, dd.getDepender());
        assertEquals("Dependee value must be identical", dependee, dd.getDependee());
    }

    @Test
    public void constructor_AllowsNullDepender() {
        // The class does not guard against null, so this should be legal.
        DependencyDefinition dd = new DependencyDefinition(null, "dep");

        assertNull("Depender should be null", dd.getDepender());
        assertEquals("Dependee must be stored correctly", "dep", dd.getDependee());
    }

    @Test
    public void constructor_AllowsNullDependee() {
        Model depender = createModel("tag", 1);
        DependencyDefinition dd = new DependencyDefinition(depender, null);

        assertSame("Depender reference must be identical", depender, dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    @Test
    public void constructor_AllowsBothArgumentsNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);
        assertNull("Depender should be null", dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    /* --------------------------------------------------------------------- */
    /*  Verify reference semantics – the stored Model is not copied.         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getDepender_ReturnsReference_NotCopy() {
        Model original = createModel("originalTag", 10);
        DependencyDefinition dd = new DependencyDefinition(original, "dep");

        // Mutate the original model after construction.
        original.setTag("mutatedTag");
        original.setLineNumber(99);

        // The getter must reflect the mutated state because it returns the same reference.
        Model fetched = dd.getDepender();
        assertSame("Getter must return the same reference", original, fetched);
        assertEquals("Tag should reflect mutation", "mutatedTag", fetched.getTag());
        assertEquals("Line number should reflect mutation", 99, fetched.getLineNumber());
    }

    @Test
    public void getDependee_ReturnsExactStringInstance() {
        // Strings are immutable, but we can still verify identity.
        String dependee = new String("uniqueDep");
        DependencyDefinition dd = new DependencyDefinition(createModel("t", 0), dependee);

        assertSame("Dependee getter should return the exact String instance supplied",
                dependee, dd.getDependee());
    }

    /* --------------------------------------------------------------------- */
    /*  Equality / identity aspects – the class does not override equals().   */
    /* --------------------------------------------------------------------- */

    @Test
    public void twoInstancesWithSameData_AreNotEqualByDefault() {
        Model modelA = createModel("tagA", 1);
        Model modelB = createModel("tagA", 1); // separate instance with same state
        String dependee = "sameDep";

        DependencyDefinition dd1 = new DependencyDefinition(modelA, dependee);
        DependencyDefinition dd2 = new DependencyDefinition(modelA, dependee);
        DependencyDefinition dd3 = new DependencyDefinition(modelB, dependee);

        // Reference equality check – they are distinct objects.
        assertNotSame("Different instances must not be the same object", dd1, dd2);
        assertNotSame("Different instances must not be the same object", dd1, dd3);

        // Default Object.equals() is identity based.
        assertFalse("Default equals() should be false for distinct objects", dd1.equals(dd2));
        assertFalse("Default equals() should be false for distinct objects", dd1.equals(dd3));
    }

    /* --------------------------------------------------------------------- */
    /*  Interaction with Model.duplicate – ensures we can use a copied model. */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_WithDuplicateModel_StoresDuplicateReference() {
        Model original = createModel("orig", 5);
        Model duplicate = Model.duplicate(original); // creates a deep copy per Model API

        DependencyDefinition dd = new DependencyDefinition(duplicate, "depCopy");

        // The stored reference must be the duplicate, not the original.
        assertSame("Depender should be the duplicate instance", duplicate, dd.getDepender());
        assertNotSame("Depender must not be the original instance", original, dd.getDepender());

        // Verify that the duplicate indeed carries the same state at construction time.
        assertEquals("Tag should be copied", original.getTag(), duplicate.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), duplicate.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  Defensive check – ensure getters cannot be used to modify internal   */
    /*  references inadvertently (no setters exist, but we verify immutability). */
    /* --------------------------------------------------------------------- */

    @Test
    public void gettersDoNotExposeMutableStateBeyondReference() {
        Model model = createModel("immutableTest", 123);
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Trying to change the Model through the getter is allowed because the getter
        // returns the actual reference; this test documents that behaviour.
        Model fetched = dd.getDepender();
        fetched.setTag("changedViaGetter");
        fetched.setLineNumber(321);

        // The underlying stored model reflects the change – this is expected.
        assertEquals("Tag should be changed via fetched reference", "changedViaGetter", model.getTag());
        assertEquals("Line number should be changed via fetched reference", 321, model.getLineNumber());
    }
}
