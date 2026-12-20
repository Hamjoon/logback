package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 *
 * The {@code mirror} method is {@code protected}, therefore we invoke it via reflection.
 * The test verifies that the state of a {@code DefineModel} instance is correctly copied
 * from a source {@code Model}.
 */
public class DefineModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a real source DefineModel with known values.
        // --------------------------------------------------------------------
        DefineModel source = new DefineModel();
        source.setName("myName");
        source.setValue("myValue");
        source.setScope("context");

        // Instance that will receive the mirrored data.
        DefineModel define = new DefineModel();

        // --------------------------------------------------------------------
        // Act – invoke the protected mirror method via reflection.
        // --------------------------------------------------------------------
        Method mirrorMethod = DefineModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(define, source);

        // --------------------------------------------------------------------
        // Assert – the DefineModel should now expose the same data as the source.
        // --------------------------------------------------------------------
        assertEquals("myName", define.getName());

        // getValue() and getScope() are not guaranteed to be public, so we access them via reflection.
        Method getValueMethod = DefineModel.class.getDeclaredMethod("getValue");
        getValueMethod.setAccessible(true);
        String mirroredValue = (String) getValueMethod.invoke(define);
        assertEquals("myValue", mirroredValue);

        Method getScopeMethod = DefineModel.class.getDeclaredMethod("getScope");
        getScopeMethod.setAccessible(true);
        String mirroredScope = (String) getScopeMethod.invoke(define);
        assertEquals("context", mirroredScope);
    }
}
