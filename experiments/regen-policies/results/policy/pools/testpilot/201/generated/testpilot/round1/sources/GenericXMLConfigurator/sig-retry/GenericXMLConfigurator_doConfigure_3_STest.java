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

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator}
     * required because the class is abstract in the version of Logback used
     * for the test suite.  The only abstract method in the current Logback
     * API is {@code getDefaultConfigurationFileName()}, which we simply
     * return {@code null} for – the method is not exercised by this test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected String getDefaultConfigurationFileName() {
            // No default configuration file is needed for this test.
            return null;
        }
    }

    @Test(expected = JoranException.class)
    public void testDoConfigure_fileNotFound_throwsJoranException() throws Exception {
        // Arrange: create a configurator with a fresh context.
        GenericXMLConfigurator configurator = new TestConfigurator();
        configurator.setContext(new ContextBase());

        // Act: attempt to configure using a filename that does not exist.
        // The method is expected to throw JoranException.
        configurator.doConfigure("this_file_does_not_exist_12345.xml");
    }
}
