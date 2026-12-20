package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PropertyModelHandler_checkFileAttributeSanity_5_SBTest {

    @Test
    public void testCheckFileAttributeSanity() {
        // PropertyModelHandler requires a Context instance – mock it.
        Context mockContext = Mockito.mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(mockContext);

        // Case 1: file set, others empty -> should be true
        PropertyModel pm1 = Mockito.mock(PropertyModel.class);
        Mockito.when(pm1.getFile()).thenReturn("someFile.xml");
        Mockito.when(pm1.getName()).thenReturn("");
        Mockito.when(pm1.getValue()).thenReturn(null);
        Mockito.when(pm1.getResource()).thenReturn("");
        assertTrue(
                "Expected true when file is non‑empty and name/value/resource are empty",
                handler.checkFileAttributeSanity(pm1));

        // Case 2: file empty, others empty -> should be false
        PropertyModel pm2 = Mockito.mock(PropertyModel.class);
        Mockito.when(pm2.getFile()).thenReturn("");
        Mockito.when(pm2.getName()).thenReturn("");
        Mockito.when(pm2.getValue()).thenReturn("");
        Mockito.when(pm2.getResource()).thenReturn("");
        assertFalse(
                "Expected false when file is empty",
                handler.checkFileAttributeSanity(pm2));

        // Case 3: file set, name also set -> should be false
        PropertyModel pm3 = Mockito.mock(PropertyModel.class);
        Mockito.when(pm3.getFile()).thenReturn("config.properties");
        Mockito.when(pm3.getName()).thenReturn("myProp");
        Mockito.when(pm3.getValue()).thenReturn("");
        Mockito.when(pm3.getResource()).thenReturn("");
        assertFalse(
                "Expected false when name is non‑empty",
                handler.checkFileAttributeSanity(pm3));

        // Case 4: file set, value also set -> should be false
        PropertyModel pm4 = Mockito.mock(PropertyModel.class);
        Mockito.when(pm4.getFile()).thenReturn("config.properties");
        Mockito.when(pm4.getName()).thenReturn("");
        Mockito.when(pm4.getValue()).thenReturn("someValue");
        Mockito.when(pm4.getResource()).thenReturn("");
        assertFalse(
                "Expected false when value is non‑empty",
                handler.checkFileAttributeSanity(pm4));

        // Case 5: file set, resource also set -> should be false
        PropertyModel pm5 = Mockito.mock(PropertyModel.class);
        Mockito.when(pm5.getFile()).thenReturn("config.properties");
        Mockito.when(pm5.getName()).thenReturn("");
        Mockito.when(pm5.getValue()).thenReturn("");
        Mockito.when(pm5.getResource()).thenReturn("classpath:myResource.xml");
        assertFalse(
                "Expected false when resource is non‑empty",
                handler.checkFileAttributeSanity(pm5));
    }
}
