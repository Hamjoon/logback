package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link Model}.
 * The method is accessed via reflection because it is protected.
 */
public class Model_mirror_3_STest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source model – populate with a few distinct properties
        Model source = new Model();
        source.setName("source-name");
        source.setObject("source-object");

        Model child = new Model();
        child.setName("child-name");
        child.setObject("child-object");
        source.addChild(child);

        // target model – initially empty
        Model target = new Model();

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method via reflection
        Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // ----- assert ---------------------------------------------------------
        // simple scalar fields must be copied
        assertEquals("source-name", target.getName());
        assertEquals("source-object", target.getObject());

        // children must be mirrored (deep copy – same logical content, different instance)
        assertEquals(1, target.getChildren().size());
        Model mirroredChild = target.getChildren().get(0);
        assertEquals("child-name", mirroredChild.getName());
        assertEquals("child-object", mirroredChild.getObject());

        // ensure the child instance is not the same as the original (deep copy)
        assertNotSame(child, mirroredChild);
    }
}
