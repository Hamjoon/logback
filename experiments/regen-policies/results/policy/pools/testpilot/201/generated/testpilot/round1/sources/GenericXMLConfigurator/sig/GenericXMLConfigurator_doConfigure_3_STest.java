package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

/**
 * Tests for {@link GenericXMLConfigurator#doConfigure(String)}.
 *
 * The test verifies that invoking {@code doConfigure} with a non‑existent
 * configuration file results in a {@link JoranException}. This is the
 * documented behaviour of {@code GenericXMLConfigurator} when it cannot
 * locate the supplied XML file.
 */
public class GenericXMLConfigurator_doConfigure_3_STest {

    @Test(expected = JoranException.class)
    public void testDoConfigure_fileNotFound_throwsJoranException() throws Exception {
        // Arrange: create a configurator with a fresh context.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(new ContextBase());

        // Act: attempt to configure using a filename that does not exist.
        // The method is expected to throw JoranException.
        configurator.doConfigure("this_file_does_not_exist_12345.xml");
    }
}
