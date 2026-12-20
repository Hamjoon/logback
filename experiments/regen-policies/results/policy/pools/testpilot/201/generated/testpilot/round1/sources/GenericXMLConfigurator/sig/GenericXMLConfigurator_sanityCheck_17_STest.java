package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_sanityCheck_17_STest {

    /**
     * Subclass that exposes the protected {@code sanityCheck} method.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void invokeSanityCheck(Model model) {
            // the method we want to test is protected, so we simply delegate to it
            super.sanityCheck(model);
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
        Model root = new Model();
        root.setName("root");                     // any name that is not "configuration"

        Model cfg1 = new Model();
        cfg1.setName(CoreConstants.CONFIGURATION_TAG); // "configuration"

        Model cfg2 = new Model();
        cfg2.setName(CoreConstants.CONFIGURATION_TAG); // second "configuration"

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
