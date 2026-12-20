package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange: create a source model with a specific name
        TestNamedComponentModel source = new TestNamedComponentModel();
        source.setName("sourceName");

        // Arrange: create a target model with a different name
        TestNamedComponentModel target = new TestNamedComponentModel();
        target.setName("targetName");

        // Act: invoke the protected mirror method via the public wrapper
        target.callMirror(source);

        // Assert: the target's name should now be equal to the source's name
        assertEquals("sourceName", target.getName());
    }

    /**
     * Simple concrete subclass of {@link NamedComponentModel} that exposes the
     * protected {@code mirror(Model)} method for testing purposes.
     */
    private static class TestNamedComponentModel extends NamedComponentModel {
        /** Expose the protected mirror method as public for the test. */
        public void callMirror(Model that) {
            super.mirror(that);
        }
    }
}
