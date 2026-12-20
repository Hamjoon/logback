package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.InputSource;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_STest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator} that
     * satisfies the abstract contract required for the test.  The {@code buildModel}
     * method simply returns a new empty {@link Model} instance – the behaviour of
     * {@code recallSafeConfiguration} does not depend on the actual model content.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected Model buildModel(InputSource inputSource) {
            // Return a fresh Model; the context will be set later by the configurator.
            return new Model();
        }
    }

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        Model model = configurator.recallSafeConfiguration();

        // Assert: a non‑null Model instance must be returned and it must be associated with the same context
        assertNotNull("recallSafeConfiguration should never return null", model);
        // The Model returned by recallSafeConfiguration should carry the same context that we set.
        // Model implements ContextAware via ContextAwareBase, so we can retrieve the context through that interface.
        assertEquals("The Model should retain the configurator's context",
                context,
                ((ContextAware) model).getContext());
    }
}
