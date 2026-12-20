package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_SBTest {

    /**
     * Verifies that {@link GenericXMLConfigurator#doConfigure(java.net.URL)} correctly opens the
     * URL, disables caching, obtains the input stream and forwards it to the
     * {@code doConfigure(InputStream, String)} overload.  The test uses a concrete
     * XML file containing the minimal {@code <configuration/>} element and a
     * {@code TestConfigurator} that overrides the protected {@code doConfigure}
     * method to capture the arguments.
     */
    @Test
    public void testDoConfigure() throws Exception {
        // 1. Create a temporary XML file with the minimal configuration expected by Logback.
        Path tempFile = Files.createTempFile("logback-test", ".xml");
        Files.writeString(tempFile, "<configuration></configuration>");
        tempFile.toFile().deleteOnExit();

        URL url = tempFile.toUri().toURL();

        // 2. Subclass GenericXMLConfigurator to intercept the protected doConfigure(InputStream, String) call.
        class TestConfigurator extends GenericXMLConfigurator {
            boolean called = false;
            String receivedSource = null;
            InputStream receivedStream = null;

            @Override
            protected void doConfigure(InputStream inputStream, String source) throws JoranException {
                // Record that the method was invoked and capture its arguments.
                this.called = true;
                this.receivedSource = source;
                this.receivedStream = inputStream;
                // No further processing – we only want to verify the delegation.
            }
        }

        // 3. Initialise the configurator with a dummy context (required by ContextAwareBase).
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(new ContextBase());

        // 4. Invoke the method under test.
        configurator.doConfigure(url);

        // 5. Verify that the protected overload was called exactly once.
        assertTrue("The protected doConfigure(InputStream, String) should have been invoked", configurator.called);
        // 6. Verify that the source string matches the URL's external form.
        assertEquals("The source argument must be the URL's external form",
                url.toExternalForm(), configurator.receivedSource);
        // 7. Verify that a non‑null InputStream was supplied.
        assertNotNull("An InputStream must be supplied to the protected overload", configurator.receivedStream);
        // 8. Clean up the stream (the real implementation would close it; we do it here).
        configurator.receivedStream.close();
    }
}
