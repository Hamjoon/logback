package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.XMLUtil;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class XMLUtil_checkIfWellFormed_1_STest {

    @Test
    public void testCheckIfWellFormed() throws IOException {
        // ----- 1. well‑formed XML -------------------------------------------------
        File wellFormed = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormed)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<root>\n");
            fw.write("  <child>value</child>\n");
            fw.write("</root>");
        }
        URL wellFormedUrl = wellFormed.toURI().toURL();
        StatusManager smWell = Mockito.mock(StatusManager.class);

        int resultWell = XMLUtil.checkIfWellFormed(wellFormedUrl, smWell);
        assertEquals("Well‑formed XML should return 0", 0, resultWell);
        // No error should be reported to the status manager
        Mockito.verifyNoInteractions(smWell);

        // ----- 2. malformed XML --------------------------------------------------
        File malformed = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformed)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<root>\n");
            fw.write("  <child>value</child>\n"); // missing closing </root>
        }
        URL malformedUrl = malformed.toURI().toURL();
        StatusManager smBad = Mockito.mock(StatusManager.class);

        int resultBad = XMLUtil.checkIfWellFormed(malformedUrl, smBad);
        assertNotEquals("Malformed XML should not return 0", 0, resultBad);
        // At least one error should be added to the status manager
        Mockito.verify(smBad, Mockito.atLeastOnce()).addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // Cleanup temporary files
        assertTrue(wellFormed.delete());
        assertTrue(malformed.delete());
    }
}
