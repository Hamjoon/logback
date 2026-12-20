package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        ImportModel model = new ImportModel();

        // Normal non‑null value
        String className = "com.example.MyClass";
        model.setClassName(className);
        assertEquals("The class name should be stored unchanged", className, model.getClassName());

        // Null value – the model should accept it and return null
        model.setClassName(null);
        assertNull("The class name should be null after setting null", model.getClassName());
    }
}
