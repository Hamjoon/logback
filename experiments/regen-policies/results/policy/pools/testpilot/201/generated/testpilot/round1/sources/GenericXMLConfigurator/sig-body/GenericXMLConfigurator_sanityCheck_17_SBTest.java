package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The test uses a concrete subclass that exposes the method and a Mockito mock for {@link Model}
 * to verify that an invalid top‑level element causes a {@link JoranException}.
 */
public class GenericXMLConfigurator_sanityCheck_17_SBTest {

    /**
     * Simple subclass that makes the protected {@code sanityCheck} method public for testing.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        void callSanityCheck(Model model) throws JoranException {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: a mock Model whose element name is not the expected "configuration"
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.getElementName()).thenReturn("invalidRoot");
        // The top model should have no parent; we return null to satisfy that part of the check
        Mockito.when(mockModel.getParent()).thenReturn(null);

        TestConfigurator configurator = new TestConfigurator();

        // Act & Assert: sanityCheck must throw JoranException for an invalid root element
        try {
            configurator.callSanityCheck(mockModel);
            fail("Expected JoranException because the top model element is not 'configuration'");
        } catch (JoranException e) {
            // Verify that the exception message mentions the required "configuration" element
            assertThat(e.getMessage(), Matchers.containsString("configuration"));
        }
    }
}
