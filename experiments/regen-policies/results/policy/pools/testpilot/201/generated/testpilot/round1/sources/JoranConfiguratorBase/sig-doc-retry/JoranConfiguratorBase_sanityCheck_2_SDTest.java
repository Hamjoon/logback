package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test injects a mock {@link SanityChecker} and verifies that its {@code check(Model)}
 * method is invoked when {@code sanityCheck} is executed.
 */
public class JoranConfiguratorBase_sanityCheck_2_SDTest {

    @Test
    public void testSanityCheck() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete instance of the abstract JoranConfiguratorBase.
        // --------------------------------------------------------------------
        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            @Override
            protected void addInstanceRules(RuleStore ruleStore) {
                // No instance‑specific rules are required for this test.
            }
        };

        // --------------------------------------------------------------------
        // 2. Prepare a mock SanityChecker and inject it into the configurator.
        // --------------------------------------------------------------------
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        // The list of sanity checkers is a private field named "sanityCheckers".
        // Use reflection to obtain it and add our mock.
        Field sanityField = JoranConfiguratorBase.class.getDeclaredField("sanityCheckers");
        sanityField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SanityChecker> sanityCheckers = (List<SanityChecker>) sanityField.get(configurator);
        sanityCheckers.add(mockChecker);

        // --------------------------------------------------------------------
        // 3. Create a minimal Model instance.
        // --------------------------------------------------------------------
        Model model = new Model();

        // --------------------------------------------------------------------
        // 4. Invoke the protected sanityCheck method via reflection.
        // --------------------------------------------------------------------
        Method sanityCheckMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("sanityCheck", Model.class);
        sanityCheckMethod.setAccessible(true);
        sanityCheckMethod.invoke(configurator, model);

        // --------------------------------------------------------------------
        // 5. Verify that the mock sanity checker was called exactly once.
        // --------------------------------------------------------------------
        Mockito.verify(mockChecker, Mockito.times(1)).check(model);
    }
}
