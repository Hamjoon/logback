package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_checkFileAttributeSanity_5_SBTest {

    @Test
    public void testCheckFileAttributeSanity() {
        // PropertyModelHandler requires a Context in its constructor.
        Context mockContext = mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(mockContext);

        // 1. Valid case: file set, others empty -> should return true
        PropertyModel pmValid = mock(PropertyModel.class);
        when(pmValid.getFile()).thenReturn("someFile.xml");
        when(pmValid.getName()).thenReturn(null);
        when(pmValid.getValue()).thenReturn("");
        when(pmValid.getResource()).thenReturn(null);
        assertTrue("Expected true when only file attribute is present",
                handler.checkFileAttributeSanity(pmValid));

        // 2. Invalid case: file missing -> should return false
        PropertyModel pmNoFile = mock(PropertyModel.class);
        when(pmNoFile.getFile()).thenReturn(null);
        when(pmNoFile.getName()).thenReturn(null);
        when(pmNoFile.getValue()).thenReturn(null);
        when(pmNoFile.getResource()).thenReturn(null);
        assertFalse("Expected false when file attribute is absent",
                handler.checkFileAttributeSanity(pmNoFile));

        // 3. Invalid case: file present but name also present -> false
        PropertyModel pmFileAndName = mock(PropertyModel.class);
        when(pmFileAndName.getFile()).thenReturn("config.xml");
        when(pmFileAndName.getName()).thenReturn("myProp");
        when(pmFileAndName.getValue()).thenReturn(null);
        when(pmFileAndName.getResource()).thenReturn(null);
        assertFalse("Expected false when both file and name are set",
                handler.checkFileAttributeSanity(pmFileAndName));

        // 4. Invalid case: file present but value also present -> false
        PropertyModel pmFileAndValue = mock(PropertyModel.class);
        when(pmFileAndValue.getFile()).thenReturn("config.xml");
        when(pmFileAndValue.getName()).thenReturn(null);
        when(pmFileAndValue.getValue()).thenReturn("someValue");
        when(pmFileAndValue.getResource()).thenReturn(null);
        assertFalse("Expected false when both file and value are set",
                handler.checkFileAttributeSanity(pmFileAndValue));

        // 5. Invalid case: file present but resource also present -> false
        PropertyModel pmFileAndResource = mock(PropertyModel.class);
        when(pmFileAndResource.getFile()).thenReturn("config.xml");
        when(pmFileAndResource.getName()).thenReturn(null);
        when(pmFileAndResource.getValue()).thenReturn(null);
        when(pmFileAndResource.getResource()).thenReturn("classpath:my.properties");
        assertFalse("Expected false when both file and resource are set",
                handler.checkFileAttributeSanity(pmFileAndResource));
    }
}
