package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;

import static org.junit.Assert.*;

public class XMLUtil_checkIfWellFormed_1_SBTest {

    @Test
    public void testCheckIfWellFormed() throws Exception {
        // ----- set up a well‑formed XML file -----
        File wellFormed = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormed)) {
            fw.write("<root></root>");
        }
        URL wellUrl = wellFormed.toURI().toURL();

        // ----- set up a malformed XML file -----
        File malformed = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformed)) {
            fw.write("<root>"); // missing closing tag
        }
        URL malformedUrl = malformed.toURI().toURL();

        // ----- mock StatusManager -----
        StatusManager sm = Mockito.mock(StatusManager.class);

        // ----- well‑formed case: expect success (0) and no status added -----
        int okResult = XMLUtil.checkIfWellFormed(wellUrl, sm);
        assertEquals("Well‑formed XML should return 0", 0, okResult);
        Mockito.verifyNoInteractions(sm);

        // ----- malformed case: expect non‑zero and at least one status added -----
        int badResult = XMLUtil.checkIfWellFormed(malformedUrl, sm);
        assertNotEquals("Malformed XML should not return 0", 0, badResult);
        // Verify that a Status (not a StatusListener) was added
        Mockito.verify(sm, Mockito.atLeastOnce()).add(Mockito.any(Status.class));

        // ----- clean up temporary files -----
        wellFormed.delete();
        malformed.delete();
    }
}
