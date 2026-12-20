package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // source PropertyModel with known state
        PropertyModel source = new PropertyModel();
        source.setName("myProp");
        source.setValue("myValue");

        // target PropertyModel that will mirror the source
        TestablePropertyModel target = new TestablePropertyModel();

        // invoke the protected mirror method via the public wrapper
        target.callMirror(source);

        // verify that the target now has the same state as the source
        assertEquals("myProp", target.getName());
        assertEquals("myValue", target.getValue());
    }

    /**
     * Subclass that exposes the protected {@code mirror(Model)} method for testing.
     */
    private static class TestablePropertyModel extends PropertyModel {
        public void callMirror(Model that) {
            super.mirror(that);
        }
    }
}
