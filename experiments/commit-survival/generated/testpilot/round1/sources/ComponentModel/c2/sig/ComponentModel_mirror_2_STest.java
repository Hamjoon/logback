// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.model.ComponentModel
// protected void mirror(Model that)
public class ComponentModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source ComponentModel with known state
        ComponentModel source = new ComponentModel();
        source.setName("myComponent");
        source.setClazz("com.example.MyClass");

        // Create a target ComponentModel with a different initial state
        ComponentModel target = new ComponentModel();
        target.setName("otherComponent");
        target.setClazz("com.example.OtherClass");

        // Invoke the protected mirror method (package‑private access is allowed)
        target.mirror(source);

        // Verify that the target now mirrors the source
        assertEquals("myComponent", target.getName());
        assertEquals("com.example.MyClass", target.getClazz());
    }
}
