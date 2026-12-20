package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code ComponentModel#mirror(Model)} method.
 * The method is exercised via a small concrete subclass that exposes the
 * protected method as a public one.
 */
public class ComponentModel_mirror_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code mirror} method
     * publicly accessible for testing.
     */
    private static class TestComponentModel extends ComponentModel {
        /** expose the protected mirror method */
        public void mirrorPublic(Model that) {
            // call the protected method defined in ComponentModel
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // create source component and give it a distinct className
        TestComponentModel source = new TestComponentModel();
        setClassNameViaReflection(source, "com.example.SourceClass");

        // create target component with a different initial className
        TestComponentModel target = new TestComponentModel();
        setClassNameViaReflection(target, "com.example.InitialTarget");

        // perform the mirror operation
        target.mirrorPublic(source);

        // verify that the className has been copied from source to target
        String targetClassName = (String) getClassNameViaReflection(target);
        assertEquals("The className should be mirrored from the source component",
                     "com.example.SourceClass", targetClassName);

        // also verify that the source's className remains unchanged
        String sourceClassName = (String) getClassNameViaReflection(source);
        assertEquals("The source component's className must stay unchanged",
                     "com.example.SourceClass", sourceClassName);
    }

    /** Helper that sets the private/protected {@code className} field via reflection. */
    private static void setClassNameViaReflection(ComponentModel model, String value) throws Exception {
        Field f = ComponentModel.class.getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, value);
    }

    /** Helper that reads the private/protected {@code className} field via reflection. */
    private static Object getClassNameViaReflection(ComponentModel model) throws Exception {
        Field f = ComponentModel.class.getDeclaredField("className");
        f.setAccessible(true);
        return f.get(model);
    }
}
