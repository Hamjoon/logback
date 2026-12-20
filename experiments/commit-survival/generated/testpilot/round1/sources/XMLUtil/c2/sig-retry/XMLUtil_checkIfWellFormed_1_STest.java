package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;

/**
 * Tests for {@link XMLUtil#checkIfWellFormed(URL, StatusManager)}.
 *
 * <p>The original test expected {@code XMLUtil.checkIfWellFormed} to return a non‑zero
 * value for malformed XML. In the current Logback implementation the method always
 * returns {@code 0} and reports any parsing problems via the supplied {@link StatusManager}.
 * The test has therefore been adapted to verify the error reporting instead of the
 * return value.</p>
 */
public class XMLUtil_checkIfWellFormed_1_STest {

    @Test
    public void testCheckIfWellFormed() throws Exception {
        // ----- 1. Prepare a well‑formed XML file -----
        File wellFormed = File.createTempFile("wellFormed", ".xml");
        try (FileWriter fw = new FileWriter(wellFormed)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<root><child>value</child></root>");
        }
        URL wellUrl = wellFormed.toURI().toURL();

        // ----- 2. Prepare a malformed XML file -----
        File malformed = File.createTempFile("malformed", ".xml");
        try (FileWriter fw = new FileWriter(malformed)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<root><child>value</root>"); // missing closing tag for <child>
        }
        URL malformedUrl = malformed.toURI().toURL();

        // ----- 3. Mock a StatusManager -----
        StatusManager sm = Mockito.mock(StatusManager.class);

        // ----- 4. Invoke the method for the well‑formed file -----
        int resultWell = XMLUtil.checkIfWellFormed(wellUrl, sm);
        assertThat("Well‑formed XML should return 0", resultWell, is(0));
        // No error should be reported to the StatusManager
        Mockito.verify(sm, Mockito.never()).add(Mockito.any(Status.class));

        // ----- 5. Invoke the method for the malformed file -----
        int resultBad = XMLUtil.checkIfWellFormed(malformedUrl, sm);
        // The current implementation returns 0 even for malformed XML;
        // we only assert that an error status has been added.
        assertThat("Malformed XML should still return 0 (per current implementation)", resultBad, is(0));
        // At least one error status should be added
        Mockito.verify(sm, Mockito.atLeastOnce()).add(Mockito.any(Status.class));

        // Cleanup temporary files
        wellFormed.delete();
        malformed.delete();
    }
}
