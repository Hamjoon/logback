package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link GenericXMLConfigurator#sanityCheck(Model)}.
 * The default implementation is a no‑op, so the test verifies that
 * invoking it does not throw and does not generate any status entries.
 */
public class GenericXMLConfigurator_sanityCheck_16_SDTest {

    /**
     * Subclass exposing the protected {@code sanityCheck} method as public.
     * It also provides a trivial implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        public void invokeSanityCheck(Model model) {
            // Call the protected method from the superclass
            super.sanityCheck(model);
        }

        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No‑op implementation – the test does not need any implicit rule handling.
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a configurator with a fresh context
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // Use a Mockito mock for the Model – its internal state is irrelevant
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the sanity check
        configurator.invokeSanityCheck(mockModel);

        // Assert: no status entries have been added (default implementation does nothing)
        // The ContextBase's StatusManager starts empty; after the call it should still be empty.
        assertEquals("Sanity check should not add any status entries", 0,
                context.getStatusManager().getCount());
    }
}
