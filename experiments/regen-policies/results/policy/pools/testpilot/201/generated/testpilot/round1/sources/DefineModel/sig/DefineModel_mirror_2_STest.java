package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 *
 * The {@code mirror} method is {@code protected}, therefore we invoke it via reflection.
 * The test verifies that the state of a {@code DefineModel} instance is correctly copied
 * from a source {@code Model} and that the source model's accessor methods are invoked.
 */
public class DefineModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock Model that returns known values.
        // --------------------------------------------------------------------
        Model source = Mockito.mock(Model.class);
        Mockito.when(source.getName()).thenReturn("myName");
        Mockito.when(source.getValue()).thenReturn("myValue");
        Mockito.when(source.getScope()).thenReturn("context");

        // Create the DefineModel instance that will receive the mirrored data.
        DefineModel define = new DefineModel();

        // --------------------------------------------------------------------
        // Act – invoke the protected mirror method via reflection.
        // --------------------------------------------------------------------
        java.lang.reflect.Method mirrorMethod =
                DefineModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(define, source);

        // --------------------------------------------------------------------
        // Assert – the DefineModel should now expose the same data as the source.
        // --------------------------------------------------------------------
        assertEquals("myName", define.getName());
        assertEquals("myValue", define.getValue());
        assertEquals("context", define.getScope());

        // Verify that the source model's getters were actually called.
        Mockito.verify(source).getName();
        Mockito.verify(source).getValue();
        Mockito.verify(source).getScope();
    }
}
