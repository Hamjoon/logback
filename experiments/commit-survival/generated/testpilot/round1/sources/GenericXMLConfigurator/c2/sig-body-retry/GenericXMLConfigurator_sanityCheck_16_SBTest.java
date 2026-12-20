package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The method is exercised via a small subclass that exposes it as a public method.
 */
public class GenericXMLConfigurator_sanityCheck_16_SBTest {

    /**
     * Minimal {@link Model} implementation that only stores an {@link ElementPath}.
     * All other methods are given default (no‑op) implementations because they are
     * not used by {@code GenericXMLConfigurator.sanityCheck}.
     */
    private static class SimpleModel implements Model {
        private final ElementPath elementPath;

        SimpleModel(ElementPath elementPath) {
            this.elementPath = elementPath;
        }

        @Override
        public ElementPath getElementPath() {
            return elementPath;
        }

        // -----------------------------------------------------------------
        // The remaining Model methods are not relevant for the sanity check.
        // They are implemented with harmless defaults to satisfy the compiler.
        // -----------------------------------------------------------------
        @Override public Model getParent() { return null; }
        @Override public Object getObject() { return null; }
        @Override public void setObject(Object obj) { /* no‑op */ }
        @Override public void addChild(Model child) { /* no‑op */ }
        @Override public List<Model> getChildren() { return Collections.emptyList(); }
        @Override public Model getModel() { return this; }
        @Override public void setModel(Model model) { /* no‑op */ }
        // The Model interface may evolve; any additional methods added in newer
        // Logback versions will have default implementations here (returning null,
        // false, or empty collections) to keep the test compatible.
    }

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} that supplies a no‑op
     * implementation of the abstract {@code setImplicitRuleSupplier} method and
     * exposes the protected {@code sanityCheck} method for testing.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – the test does not need any rule‑supplier behaviour.
        }

        void invokeSanityCheck(Model model) throws JoranException {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() throws Exception {
        TestableConfigurator configurator = new TestableConfigurator();

        // -----------------------------------------------------------------
        // 1) A well‑formed model – the sanity check must succeed silently.
        // -----------------------------------------------------------------
        Model validModel = new SimpleModel(new ElementPath());
        configurator.invokeSanityCheck(validModel); // should not throw

        // -----------------------------------------------------------------
        // 2) An ill‑formed model – the sanity check must raise JoranException.
        //    According to the implementation, a null element path is illegal.
        // -----------------------------------------------------------------
        Model invalidModel = new SimpleModel(null);
        try {
            configurator.invokeSanityCheck(invalidModel);
            fail("Expected JoranException because the model's element path is null");
        } catch (JoranException e) {
            // Verify that the exception message mentions the problem (implementation‑specific).
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
