package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.XMLUtil;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;

/**
 * Tests for {@link XMLUtil#checkIfWellFormed(java.net.URL, StatusManager)}.
 * The test verifies that a well‑formed XML document returns {@code 0}
 * and does not report any error to the {@link StatusManager}, while a
 * malformed document returns a non‑zero value and reports at least one
 * error.
 */
public class XMLUtil_checkIfWellFormed_1_SBTest {

    @Test
    public void testCheckIfWellFormed() throws Exception {
        // ----- 1. Prepare a well‑formed XML file -----
        File wellFormedFile = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormedFile)) {
            fw.write("<root></root>");
        }
        URL wellUrl = wellFormedFile.toURI().toURL();
        StatusManager wellSm = Mockito.mock(StatusManager.class);

        // ----- 2. Prepare a malformed XML file -----
        File malformedFile = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformedFile)) {
            fw.write("<root>"); // missing closing tag
        }
        URL badUrl = malformedFile.toURI().toURL();
        StatusManager badSm = Mockito.mock(StatusManager.class);

        // ----- 3. Exercise the method for the well‑formed case -----
        int wellResult = XMLUtil.checkIfWellFormed(wellUrl, wellSm);
        assertEquals("Well‑formed XML should return 0", 0, wellResult);
        // No error (or any status) should have been reported
        Mockito.verify(wellSm, Mockito.never()).add(Mockito.any());

        // ----- 4. Exercise the method for the malformed case -----
        int badResult = XMLUtil.checkIfWellFormed(badUrl, badSm);
        assertThat("Malformed XML should return a non‑zero value", badResult, Matchers.not(0));
        // At least one status (error) must have been reported
        Mockito.verify(badSm, Mockito.atLeastOnce()).add(Mockito.any());

        // ----- 5. Clean up temporary files -----
        wellFormedFile.delete();
        malformedFile.delete();
    }
}
