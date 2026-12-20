package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test creates a minimal concrete {@link Model} implementation and invokes the
 * method via a public wrapper in a subclass. The expectation is that no exception is
 * thrown for a well‑formed model.
 */
public class JoranConfiguratorBase_sanityCheck_2_STest {

    /**
     * Minimal concrete {@link Model} implementation used for the test.
     */
    private static class DummyModel extends Model {
        public String getElementTag() {
            return "dummy";
        }

        public void addChild(Model child) {
            // no‑op for this dummy implementation
        }

        public List<Model> getChildren() {
            return Collections.emptyList();
        }
    }

    /**
     * Subclass of {@link JoranConfiguratorBase} exposing the protected {@code sanityCheck}
     * method as a public method so it can be invoked from the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        TestConfigurator() {
            setContext(new ContextBase());
        }

        /** Public wrapper for the protected sanityCheck method. */
        void publicSanityCheck(Model model) {
            sanityCheck(model);
        }

        /** Required abstract method – no rules are needed for this test. */
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // No rules to add for the sanity‑check test.
        }
    }

    @Test
    public void testSanityCheck() {
        TestConfigurator configurator = new TestConfigurator();
        DummyModel model = new DummyModel();

        try {
            configurator.publicSanityCheck(model);
        } catch (Exception e) {
            fail("sanityCheck threw an unexpected exception: " + e);
        }
        // If we reach this point, the sanityCheck completed without error.
        assertTrue(true);
    }
}
