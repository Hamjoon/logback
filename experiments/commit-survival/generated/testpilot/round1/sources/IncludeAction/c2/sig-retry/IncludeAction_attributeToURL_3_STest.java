package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.IncludeAction;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class IncludeAction_attributeToURL_3_STest {

    @Test
    public void testAttributeToURL() throws Exception {
        // -------------------------------------------------
        // 1) Absolute file path – must be expressed as a file URL
        // -------------------------------------------------
        IncludeAction action = new IncludeAction();
        ContextBase context = new ContextBase();
        action.setContext(context);

        File tempFile = File.createTempFile("includeActionTest", ".txt");
        tempFile.deleteOnExit();
        String absolutePath = tempFile.getAbsolutePath();

        // IncludeAction expects a URL string for file resources, therefore prepend the "file:" scheme
        String fileUrlString = "file:" + absolutePath;
        URL fileUrl = action.attributeToURL(fileUrlString);
        assertNotNull("URL for absolute file path must not be null", fileUrl);
        assertEquals("file", fileUrl.getProtocol());

        // -------------------------------------------------
        // 2) Class‑path resource – should be found via Loader.getResource(...)
        // -------------------------------------------------
        String classpathResource = "ch/qos/logback/core/joran/action/IncludeAction.class";
        URL classpathUrl = action.attributeToURL(classpathResource);
        assertNotNull("URL for class‑path resource must not be null", classpathUrl);
        // Depending on the environment the resource may be inside a JAR or a plain file
        assertThat(classpathUrl.getProtocol(),
                Matchers.anyOf(Matchers.is("jar"), Matchers.is("file")));

        // -------------------------------------------------
        // 3) Variable substitution – ${myPath} should be replaced by the file URL string
        // -------------------------------------------------
        // Store the *file URL* (including the scheme) in the property map
        context.putProperty("myPath", fileUrlString);
        URL substitutedUrl = action.attributeToURL("${myPath}");
        assertNotNull("URL after variable substitution must not be null", substitutedUrl);
        assertEquals("Substituted URL must equal the file URL", fileUrl, substitutedUrl);
    }
}
