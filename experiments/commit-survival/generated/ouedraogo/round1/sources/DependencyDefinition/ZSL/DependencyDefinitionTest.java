/**
 * JUnit 4 test suite for {@link DependencyDefinition}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct storage and retrieval of the {@code depender} (a {@link Model}) and {@code dependee} (a {@code String})</li>
 *   <li>Behaviour when {@code null} values are supplied to the constructor</li>
 *   <li>Reference semantics – the stored {@code Model} reference is the same instance passed to the constructor,
 *       therefore changes to the model after construction are reflected via the getter.</li>
 *   <li>Basic sanity checks such as distinct instances not being equal (the class does not override {@code equals})</li>
 * </ul>
 *
 * No external mocking frameworks are used; real {@link Model} objects are created via their public constructor.
 */
package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class DependencyDefinitionTest {

    /**
     * Helper method that creates a simple {@link Model} instance with identifiable state.
     */
    private Model createSampleModel() {
        Model model = new Model();
        model.setTag("sample-tag");
        model.setLineNumber(42);
        model.addText("sample body");
        return model;
    }

    @Test
    public void testConstructorStoresDependerAndDependee() {
        Model model = createSampleModel();
        String dependency = "my-dependency";

        DependencyDefinition dd = new DependencyDefinition(model, dependency);

        // Verify that getters return exactly the objects passed to the constructor
        assertSame("Depender should be the same instance passed to constructor", model, dd.getDepender());
        assertEquals("Dependee should be equal to the string passed to constructor", dependency, dd.getDependee());
    }

    @Test
    public void testGettersReturnMutableModelReference() {
        Model model = createSampleModel();
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Change the model after DependencyDefinition has been created
        model.setTag("modified-tag");
        model.setLineNumber(99);
        model.addText("additional text");

        Model retrieved = dd.getDepender();

        // The retrieved model should reflect the modifications because the same reference is stored
        assertSame("Getter should return the same Model reference", model, retrieved);
        assertEquals("Tag should reflect the updated value", "modified-tag", retrieved.getTag());
        assertEquals("Line number should reflect the updated value", 99, retrieved.getLineNumber());
        assertTrue("Body text should contain the newly added text",
                retrieved.getBodyText().contains("additional text"));
    }

    @Test
    public void testConstructorAcceptsNullDepender() {
        String dependency = "only-dependency";
        DependencyDefinition dd = new DependencyDefinition(null, dependency);

        assertNull("Depender should be null when constructed with null", dd.getDepender());
        assertEquals("Dependee should still be set correctly", dependency, dd.getDependee());
    }

    @Test
    public void testConstructorAcceptsNullDependee() {
        Model model = createSampleModel();
        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertSame("Depender should be the model instance provided", model, dd.getDepender());
        assertNull("Dependee should be null when constructed with null", dd.getDependee());
    }

    @Test
    public void testBothParametersCanBeNull() {
        DependencyDefinition dd = new DependencyDefinition(null, null);

        assertNull("Depender should be null", dd.getDepender());
        assertNull("Dependee should be null", dd.getDependee());
    }

    @Test
    public void testDistinctInstancesAreNotEqual() {
        Model model1 = createSampleModel();
        Model model2 = createSampleModel(); // separate instance with same internal state

        DependencyDefinition dd1 = new DependencyDefinition(model1, "dep");
        DependencyDefinition dd2 = new DependencyDefinition(model1, "dep");
        DependencyDefinition dd3 = new DependencyDefinition(model2, "dep");
        DependencyDefinition dd4 = new DependencyDefinition(model1, "other-dep");

        // The class does not override equals(), so default Object equality applies (identity)
        assertNotEquals("Different instances should not be equal (dd1 vs dd2)", dd1, dd2);
        assertNotEquals("Instances with different Model objects should not be equal (dd1 vs dd3)", dd1, dd3);
        assertNotEquals("Instances with different dependee strings should not be equal (dd1 vs dd4)", dd1, dd4);
    }

    @Test
    public void testHashCodeIsObjectIdentityBased() {
        Model model = createSampleModel();
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Since DependencyDefinition does not override hashCode(), it inherits Object.hashCode()
        // The test simply ensures that calling hashCode does not throw and returns an int.
        int hash = dd.hashCode();
        // No specific contract to verify, but we can assert that the hash is consistent across calls.
        assertEquals("hashCode should be consistent across multiple invocations", hash, dd.hashCode());
    }
}
