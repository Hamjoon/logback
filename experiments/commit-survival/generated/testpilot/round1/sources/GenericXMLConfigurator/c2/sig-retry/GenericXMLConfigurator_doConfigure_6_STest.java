package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(InputStream)}.
 *
 * <p>The original test failed because {@code GenericXMLConfigurator} is abstract.
 * We create an anonymous concrete subclass that supplies the required
 * {@code getDefaultConfigurationFileName()} implementation.</p>
 */
public class GenericXMLConfigurator_doConfigure_6_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // Create a concrete instance of the abstract configurator
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            public String getDefaultConfigurationFileName() {
                // The default file name is irrelevant for this test
                return "default.xml";
            }
        };
        configurator.setContext(new ContextBase());

        // 1. Valid XML – should complete without throwing
        String validXml = "<configuration></configuration>";
        InputStream validStream = new ByteArrayInputStream(validXml.getBytes(StandardCharsets.UTF_8));
        configurator.doConfigure(validStream); // no exception expected

        // 2. Invalid XML – should result in a JoranException
        String invalidXml = "<configuration>"; // missing closing tag
        InputStream invalidStream = new ByteArrayInputStream(invalidXml.getBytes(StandardCharsets.UTF_8));
        try {
            configurator.doConfigure(invalidStream);
            fail("Expected JoranException due to malformed XML");
        } catch (JoranException e) {
            // Verify that the exception message mentions XML parsing problems
            assertThat(e.getMessage(), containsString("XML"));
        }
    }
}
