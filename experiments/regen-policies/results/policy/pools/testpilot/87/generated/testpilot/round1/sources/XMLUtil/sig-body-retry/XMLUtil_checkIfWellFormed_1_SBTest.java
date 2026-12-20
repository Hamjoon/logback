package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.FileWriter;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class XMLUtil_checkIfWellFormed_1_SBTest {

    @Test
    public void testCheckIfWellFormed() throws Exception {
        // ----- set up a well‑formed XML file -----
        Path wellFormedPath = Files.createTempFile("wellFormed", ".xml");
        try (FileWriter writer = new FileWriter(wellFormedPath.toFile())) {
            writer.write("<root></root>");
        }
        URL wellFormedUrl = wellFormedPath.toUri().toURL();

        // ----- set up a malformed XML file -----
        Path malformedPath = Files.createTempFile("malformed", ".xml");
        try (FileWriter writer = new FileWriter(malformedPath.toFile())) {
            writer.write("<root>"); // missing closing tag
        }
        URL malformedUrl = malformedPath.toUri().toURL();

        // ----- mock a StatusManager -----
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // ----- well‑formed XML should return 0 and not report an error -----
        int wellFormedResult = XMLUtil.checkIfWellFormed(wellFormedUrl, mockStatusManager);
        assertEquals("Well‑formed XML should return 0", 0, wellFormedResult);
        // No error (i.e., no Status) should be added for the well‑formed document
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));

        // ----- malformed XML should return a non‑zero value and report an error -----
        int malformedResult = XMLUtil.checkIfWellFormed(malformedUrl, mockStatusManager);
        assertNotEquals("Malformed XML should return a non‑zero value", 0, malformedResult);
        // At least one error Status should be added for the malformed document
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(Mockito.any(Status.class));

        // ----- clean up temporary files -----
        Files.deleteIfExists(wellFormedPath);
        Files.deleteIfExists(malformedPath);
    }
}
