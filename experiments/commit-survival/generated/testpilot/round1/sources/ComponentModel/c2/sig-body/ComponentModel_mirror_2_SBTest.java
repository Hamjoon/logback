package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ComponentModel}.
 * The test creates two {@code ComponentModel} instances, sets a distinct
 * {@code className} on the source, invokes {@code mirror} on the target via
 * reflection and verifies that the {@code className} field is copied.
 */
public class ComponentModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target ComponentModel instances
        ComponentModel source = new ComponentModel();
        ComponentModel target = new ComponentModel();

        // The field `className` is defined in ComponentModel (package‑private or protected).
        // We set it directly; if it were private we would use reflection as well.
        source.className = "com.example.MyComponent";

        // Act: invoke the protected mirror method via reflection
        Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Assert: the target's className must now equal the source's className
        assertEquals("The className should be mirrored from source to target",
                     source.className, target.className);
    }
}
