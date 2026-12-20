package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DependencyDefinition}.
 *
 * <p>The class under test is a very small data holder that stores a {@link Model}
 * (the depender) and a {@code String} (the dependee). The tests therefore focus on
 * the constructor behaviour and the two accessor methods. The {@link Model}
 * class is a concrete, serializable POJO, so we can instantiate it directly
 * without any mocking.</p>
 */
public class DependencyDefinitionTest {

    /**
     * Verify that {@link DependencyDefinition#getDependee()} returns the exact
     * {@code String} instance supplied to the constructor.
     */
    @Test
    public void testGetDependeeReturnsSuppliedString() {
        String expectedDependee = "someComponent";
        Model dummyModel = new Model();

        DependencyDefinition dd = new DependencyDefinition(dummyModel, expectedDependee);

        assertEquals("Dependee should be the same string supplied to the constructor",
                expectedDependee, dd.getDependee());
    }

    /**
     * Verify that {@link DependencyDefinition#getDepender()} returns the exact
     * {@link Model} instance supplied to the constructor.
     */
    @Test
    public void testGetDependerReturnsSuppliedModel() {
        Model expectedDepender = new Model();
        expectedDepender.setTag("myTag");
        expectedDepender.setLineNumber(42);

        DependencyDefinition dd = new DependencyDefinition(expectedDepender, "anyDependee");

        // The same reference must be returned – not a copy.
        assertSame("Depender should be the exact instance supplied to the constructor",
                expectedDepender, dd.getDepender());

        // Additionally, verify that the returned model reflects any state changes
        // performed on the original object.
        assertEquals("Tag should be preserved", "myTag", dd.getDepender().getTag());
        assertEquals("Line number should be preserved", 42, dd.getDepender().getLineNumber());
    }

    /**
     * Ensure that the constructor accepts a {@code null} dependee without throwing
     * an exception and that the getter returns {@code null} accordingly.
     */
    @Test
    public void testConstructorAllowsNullDependee() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, null);

        assertNull("Dependee should be null when null is passed to the constructor",
                dd.getDependee());
        assertSame("Depender should still be the supplied model", model, dd.getDepender());
    }

    /**
     * Ensure that the constructor accepts a {@code null} depender without throwing
     * an exception and that the getter returns {@code null} accordingly.
     */
    @Test
    public void testConstructorAllowsNullDepender() {
        DependencyDefinition dd = new DependencyDefinition(null, "someDependee");

        assertEquals("Dependee should be the supplied string", "someDependee", dd.getDependee());
        assertNull("Depender should be null when null is passed to the constructor",
                dd.getDepender());
    }

    /**
     * Verify that mutating the {@link Model} after the {@link DependencyDefinition}
     * has been created does not change the reference stored inside the definition.
     * (The stored reference stays the same; only the internal state of the model
     * changes, which is expected.)
     */
    @Test
    public void testDependerReferenceRemainsConstantAfterMutation() {
        Model model = new Model();
        DependencyDefinition dd = new DependencyDefinition(model, "dep");

        // Mutate the model
        model.setTag("newTag");
        model.setLineNumber(99);
        model.addText("some body text");

        // The reference should still be the same object
        assertSame("Depender reference must stay constant", model, dd.getDepender());

        // The state changes should be visible through the getter
        assertEquals("Tag should reflect mutation", "newTag", dd.getDepender().getTag());
        assertEquals("Line number should reflect mutation", 99, dd.getDepender().getLineNumber());
        assertEquals("Body text should reflect mutation", "some body text", dd.getDepender().getBodyText());
    }
}
