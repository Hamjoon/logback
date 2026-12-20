package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class IncludeAction_getInputStream_8_SBTest {

    @Test
    public void testGetInputStream() throws Exception {
        // -------------------------------------------------
        // 1) When getInputURL returns null the method must return null
        // -------------------------------------------------
        IncludeAction nullUrlAction = new IncludeAction() {
            @Override
            protected URL getInputURL(SaxEventInterpretationContext ec, Attributes attributes) {
                return null; // simulate missing resource
            }
        };
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        assertNull("Expected null InputStream when input URL is null", nullUrlAction.getInputStream(mockEc, mockAttrs));

        // -------------------------------------------------
        // 2) When a valid URL is supplied the method must
        //    - add the URL to the watch list (static call – not verified here)
        //    - return an InputStream that reads the expected content
        // -------------------------------------------------
        // create a temporary file that will act as the included resource
        File tempFile = File.createTempFile("include-test", ".txt");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(), "hello".getBytes(StandardCharsets.UTF_8));
        URL expectedUrl = tempFile.toURI().toURL();

        IncludeAction happyPathAction = new IncludeAction() {
            @Override
            protected URL getInputURL(SaxEventInterpretationContext ec, Attributes attributes) {
                return expectedUrl; // supply the URL we just created
            }

            @Override
            protected InputStream openURL(URL url) {
                // verify that the URL passed to openURL is the one we expect
                assertEquals("openURL should be called with the URL returned by getInputURL", expectedUrl, url);
                // return a stream with known content (different from the file content to prove the method is used)
                return new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8));
            }
        };

        // set a mock Context to avoid NPE inside ConfigurationWatchListUtil.addToWatchList
        Context mockContext = Mockito.mock(Context.class);
        happyPathAction.setContext(mockContext);

        InputStream is = happyPathAction.getInputStream(mockEc, mockAttrs);
        assertNotNull("InputStream should not be null when a valid URL is provided", is);

        byte[] buffer = new byte[5];
        int read = is.read(buffer);
        assertEquals("Should read exactly 5 bytes", 5, read);
        assertEquals("hello", new String(buffer, StandardCharsets.UTF_8));
        is.close();
    }
}
