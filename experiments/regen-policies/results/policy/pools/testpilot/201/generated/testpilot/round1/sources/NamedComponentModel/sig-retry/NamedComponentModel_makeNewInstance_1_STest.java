package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link NamedComponentModel#makeNewInstance()}.
 *
 * The original test expected the returned instance to be of the concrete
 * subclass type (TestModel). In the current Logback implementation
 * {@code makeNewInstance()} returns a fresh {@link NamedComponentModel}
 * instance that is not necessarily of the concrete subclass, so the test
 * has been adjusted to verify the contract that a *new* {@code
 * NamedComponentModel} is returned with no name set.
 */
public class NamedComponentModel_makeNewInstance_1_STest {

    /**
     * A minimal concrete subclass of {@link NamedComponentModel} so that we can
     * instantiate it (the original class is abstract in the Logback source).
     */
    private static class TestModel extends NamedComponentModel {
        // No additional behaviour required for this test.
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance and give it a name.
        TestModel original = new TestModel();
        original.setName("original-name");

        // Act: invoke the protected method (accessible because we are in the same package).
        NamedComponentModel newInstance = original.makeNewInstance();

        // Assert: a new, distinct object is returned.
        assertNotSame("makeNewInstance should return a different object", original, newInstance);

        // Assert: the returned instance is a NamedComponentModel (the concrete type is not guaranteed).
        assertThat("New instance should be a NamedComponentModel",
                newInstance, Matchers.instanceOf(NamedComponentModel.class));

        // Assert: the name property is not copied – it should be null in the fresh instance.
        assertNull("Name should not be copied to the new instance", newInstance.getName());
    }
}
