package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ImportModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source ImportModel with a specific className
        ImportModel source = new ImportModel();
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(source, "com.example.Foo");

        // target ImportModel that will receive the mirrored state
        ImportModel target = new ImportModel();

        // obtain the protected mirror method via reflection
        Method mirrorMethod = ImportModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);

        // ----- act -----------------------------------------------------------
        // invoke mirror to copy state from source to target
        mirrorMethod.invoke(target, source);

        // ----- assert --------------------------------------------------------
        // the className field must have been copied
        String mirroredClassName = (String) classNameField.get(target);
        assertEquals("com.example.Foo", mirroredClassName);

        // also verify that a ClassCastException is thrown when a non‑ImportModel
        // is supplied (the method casts the argument to ImportModel internally)
        Model nonImportModel = Mockito.mock(Model.class);
        try {
            mirrorMethod.invoke(target, nonImportModel);
            fail("Expected ClassCastException when mirroring a non‑ImportModel");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof ClassCastException);
        }
    }
}
