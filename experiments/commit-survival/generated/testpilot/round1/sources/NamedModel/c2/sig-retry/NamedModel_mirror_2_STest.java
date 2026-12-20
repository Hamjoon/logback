package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * A concrete subclass of {@link NamedModel} that exposes the protected API for testing.
 */
class ConcreteNamedModel extends NamedModel {

    // expose the name property via public accessor for the test
    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    // The {@code Model} base class requires an implementation of the abstract method
    // {@code addModelListener}. For the purpose of this test we can leave it empty.
    @Override
    protected void addModelListener(Model.ModelListener listener) {
        // no‑op for test
    }
}

/**
 * Test class for {@link NamedModel#mirror(Model)}.
 */
public class NamedModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange: create source and target models with distinct names
        ConcreteNamedModel source = new ConcreteNamedModel();
        source.setName("sourceName");

        ConcreteNamedModel target = new ConcreteNamedModel();
        target.setName("originalTargetName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name must now be identical to the source's name
        assertEquals("The name should be copied from the source model",
                     source.getName(),
                     target.getName());
    }
}
