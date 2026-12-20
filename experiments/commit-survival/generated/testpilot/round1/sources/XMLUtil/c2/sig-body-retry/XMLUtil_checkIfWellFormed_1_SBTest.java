package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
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
 * Tests for {@link XMLUtil#checkIfWellFormed(URL, StatusManager)}.
 */
public class XMLUtil_checkIfWellFormed_1_SBTest {

    @Test
    public void testCheckIfWellFormed() throws Exception {
        // ----- well‑formed XML -------------------------------------------------
        File wellFormedFile = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormedFile)) {
            fw.write("<configuration></configuration>");
        }
        URL wellUrl = wellFormedFile.toURI().toURL();
        StatusManager wellSm = Mockito.mock(StatusManager.class);

        int wellResult = XMLUtil.checkIfWellFormed(wellUrl, wellSm);
        assertEquals("Well‑formed XML should return 0", 0, wellResult);
        // No status should be added for a well‑formed document
        Mockito.verify(wellSm, Mockito.never()).add(Mockito.<Status>any());

        // ----- malformed XML --------------------------------------------------
        File malformedFile = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformedFile)) {
            fw.write("<configuration>"); // missing closing tag
        }
        URL badUrl = malformedFile.toURI().toURL();
        StatusManager badSm = Mockito.mock(StatusManager.class);

        int badResult = XMLUtil.checkIfWellFormed(badUrl, badSm);
        assertThat("Malformed XML should return a non‑zero value", badResult, Matchers.greaterThan(0));
        // At least one error status should be added for a malformed document
        Mockito.verify(badSm, Mockito.atLeastOnce()).add(Mockito.<Status>any());

        // Clean up temporary files
        wellFormedFile.delete();
        malformedFile.delete();
    }
}
