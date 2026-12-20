package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class PropertyModelHandler_checkFileAttributeSanity_5_STest {

    @Test
    public void testCheckFileAttributeSanity() throws IOException {
        // Arrange – a handler with a dummy context
        Context dummyContext = Mockito.mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(dummyContext);

        // -----------------------------------------------------------------
        // 1) Only a valid file attribute (no value) → should be considered NOT sane
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".tmp");
        tempFile.deleteOnExit();

        PropertyModel fileOnlyModel = Mockito.mock(PropertyModel.class);
        Mockito.when(fileOnlyModel.getFile()).thenReturn(tempFile.getAbsolutePath());
        Mockito.when(fileOnlyModel.getValue()).thenReturn(null);
        Mockito.when(fileOnlyModel.getName()).thenReturn("testFileOnly");

        boolean resultFileOnly = handler.checkFileAttributeSanity(fileOnlyModel);
        assertFalse("Handler should reject a property that defines only a file attribute", resultFileOnly);

        // -----------------------------------------------------------------
        // 2) Both file and value attributes are set → should be considered not sane
        // -----------------------------------------------------------------
        PropertyModel bothModel = Mockito.mock(PropertyModel.class);
        Mockito.when(bothModel.getFile()).thenReturn(tempFile.getAbsolutePath());
        Mockito.when(bothModel.getValue()).thenReturn("someValue");
        Mockito.when(bothModel.getName()).thenReturn("testBoth");

        boolean resultBoth = handler.checkFileAttributeSanity(bothModel);
        assertFalse("Handler should reject a property that defines both file and value attributes", resultBoth);

        // -----------------------------------------------------------------
        // 3) Only a value attribute (no file) → should be considered sane
        // -----------------------------------------------------------------
        PropertyModel valueOnlyModel = Mockito.mock(PropertyModel.class);
        Mockito.when(valueOnlyModel.getFile()).thenReturn(null);
        Mockito.when(valueOnlyModel.getValue()).thenReturn("someValue");
        Mockito.when(valueOnlyModel.getName()).thenReturn("testValueOnly");

        boolean resultValueOnly = handler.checkFileAttributeSanity(valueOnlyModel);
        assertTrue("Handler should accept a property that defines only a value attribute", resultValueOnly);
    }
}
