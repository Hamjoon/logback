package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.XMLUtil;
import ch.qos.logback.core.status.Status;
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
        // ----- set‑up well‑formed XML file -----
        File wellFormed = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormed)) {
            fw.write("<root></root>");
        }

        // ----- set‑up malformed XML file -----
        File malformed = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformed)) {
            fw.write("<root>"); // missing closing tag
        }

        // ----- mock StatusManager -----
        StatusManager sm = Mockito.mock(StatusManager.class);

        // ----- test well‑formed case -----
        URL wellUrl = wellFormed.toURI().toURL();
        int wellResult = XMLUtil.checkIfWellFormed(wellUrl, sm);
        assertEquals("Well‑formed XML should return 0", 0, wellResult);
        // No status should have been added for a well‑formed document
        Mockito.verifyZeroInteractions(sm);

        // ----- test malformed case -----
        URL malformedUrl = malformed.toURI().toURL();
        int malformedResult = XMLUtil.checkIfWellFormed(malformedUrl, sm);
        assertNotEquals("Malformed XML should return a non‑zero value", 0, malformedResult);
        // At least one error status must have been added
        Mockito.verify(sm, Mockito.atLeastOnce()).add(Mockito.any(Status.class));

        // ----- clean‑up -----
        wellFormed.delete();
        malformed.delete();
    }
}
