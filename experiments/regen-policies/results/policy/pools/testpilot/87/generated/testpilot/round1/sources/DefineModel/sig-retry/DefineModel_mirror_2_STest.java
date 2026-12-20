package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 * The test creates two {@link DefineModel} instances, populates the source
 * using the public setters (which are available in the Logback API), invokes the
 * protected {@code mirror} method on the target and then verifies that the
 * target's state matches the source.
 */
public class DefineModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create source and target DefineModel instances (anonymous subclasses
        // in case DefineModel is abstract).
        DefineModel source = new DefineModel() {};
        DefineModel target = new DefineModel() {};

        // Populate source using the public API.
        source.setName("myTestName");
        source.setValue("myTestValue");
        source.setScope("myTestScope");

        // Invoke the protected mirror method (accessible because we are in the same package).
        target.mirror(source);

        // Verify that the target now contains the same field values as the source.
        assertEquals("myTestName", target.getName());
        assertEquals("myTestValue", target.getValue());
        assertEquals("myTestScope", target.getScope());
    }
}
