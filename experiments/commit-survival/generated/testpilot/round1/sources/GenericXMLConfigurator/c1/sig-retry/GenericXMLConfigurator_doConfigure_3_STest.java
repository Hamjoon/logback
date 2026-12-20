package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(String)}.
 * The test verifies that a non‑existent configuration file causes a {@link JoranException}
 * to be thrown and that the exception message contains the supplied file name.
 */
public class GenericXMLConfigurator_doConfigure_3_STest {

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} that supplies the
     * required abstract method. The implementation is a no‑op because the
     * test exercises only {@code doConfigure(String)} with a bogus file name.
     */
    private static class ConcreteXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected String getConfigurationFileName() {
            // Not used in this test – return null to keep it simple.
            return null;
        }
    }

    @Test
    public void testDoConfigure_nonexistentFile_throwsJoranException() {
        // Arrange: create configurator and inject a mock Context
        GenericXMLConfigurator configurator = new ConcreteXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Use a file name that is very unlikely to exist
        String bogusPath = "nonexistent_file_12345.xml";

        // Act & Assert: doConfigure should throw JoranException
        try {
            configurator.doConfigure(bogusPath);
            fail("Expected JoranException to be thrown for a missing configuration file");
        } catch (JoranException e) {
            // Verify that the exception message mentions the missing file name
            assertThat(e.getMessage(), Matchers.containsString(bogusPath));
        }
    }
}
