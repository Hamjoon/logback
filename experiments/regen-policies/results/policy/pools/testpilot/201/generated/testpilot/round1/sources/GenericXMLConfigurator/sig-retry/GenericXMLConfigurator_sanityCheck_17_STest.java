package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_sanityCheck_17_STest {

    /**
     * Simple {@link Model} implementation that lets us set a name and children
     * without relying on package‑private API of the real {@code Model} class.
     */
    private static class SimpleModel extends Model {
        private final String name;
        private final List<Model> children = new ArrayList<>();

        SimpleModel(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public List<Model> getModelChildren() {
            return children;
        }

        /** Helper used by the test to build the model tree. */
        void addChild(Model child) {
            children.add(child);
        }
    }

    /**
     * Subclass that exposes the protected {@code sanityCheck} method and
     * provides a no‑op implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // 1. Prepare a Context and the configurator under test
        // ------------------------------------------------------------
        Context context = new ContextBase();
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(context);

        // ------------------------------------------------------------
        // 2. Build a Model that contains **two** <configuration> elements
        // ------------------------------------------------------------
        SimpleModel root = new SimpleModel("root"); // any name that is not "configuration"

        SimpleModel cfg1 = new SimpleModel("configuration");
        SimpleModel cfg2 = new SimpleModel("configuration");

        root.addChild(cfg1);
        root.addChild(cfg2);

        // ------------------------------------------------------------
        // 3. Invoke the method under test
        // ------------------------------------------------------------
        configurator.invokeSanityCheck(root);

        // ------------------------------------------------------------
        // 4. Verify that an error status was recorded indicating the
        //    presence of multiple configuration elements.
        // ------------------------------------------------------------
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse("Expected at least one status entry", statuses.isEmpty());

        // there should be an ERROR level status whose message mentions
        // "Multiple configuration elements"
        assertThat(
                "Expected an error about multiple configuration elements",
                statuses,
                hasItem(
                        allOf(
                                hasProperty("level", equalTo(Status.ERROR)),
                                hasProperty("message", containsString("Multiple configuration elements"))
                        )
                )
        );
    }
}
