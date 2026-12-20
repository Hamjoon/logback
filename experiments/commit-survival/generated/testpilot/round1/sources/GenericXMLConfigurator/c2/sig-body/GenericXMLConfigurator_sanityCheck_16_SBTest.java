package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The method is exercised via a small subclass that exposes it as a public method.
 */
public class GenericXMLConfigurator_sanityCheck_16_SBTest {

    @Test
    public void testSanityCheck() throws Exception {
        // -----------------------------------------------------------------
        // Helper subclass that makes the protected method accessible.
        // -----------------------------------------------------------------
        class TestableConfigurator extends GenericXMLConfigurator {
            void invokeSanityCheck(Model model) throws JoranException {
                super.sanityCheck(model);
            }
        }

        TestableConfigurator configurator = new TestableConfigurator();

        // -----------------------------------------------------------------
        // 1) A well‑formed model – the sanity check must succeed silently.
        // -----------------------------------------------------------------
        Model validModel = Mockito.mock(Model.class);
        // The sanity check inspects the element path; provide a non‑null instance.
        Mockito.when(validModel.getElementPath()).thenReturn(new ElementPath());

        // No exception should be thrown for a valid model.
        configurator.invokeSanityCheck(validModel);

        // -----------------------------------------------------------------
        // 2) An ill‑formed model – the sanity check must raise JoranException.
        //    According to the implementation, a null element path is illegal.
        // -----------------------------------------------------------------
        Model invalidModel = Mockito.mock(Model.class);
        Mockito.when(invalidModel.getElementPath()).thenReturn(null);

        try {
            configurator.invokeSanityCheck(invalidModel);
            fail("Expected JoranException because the model's element path is null");
        } catch (JoranException e) {
            // Verify that the exception message mentions the problem (implementation‑specific).
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
