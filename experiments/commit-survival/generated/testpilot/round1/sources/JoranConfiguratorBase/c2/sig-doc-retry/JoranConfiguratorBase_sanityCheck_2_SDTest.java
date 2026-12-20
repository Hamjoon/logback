package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test installs a mock {@link SanityChecker} and verifies that it is invoked exactly
 * once with the supplied model.
 */
public class JoranConfiguratorBase_sanityCheck_2_SDTest {

    /**
     * A thin concrete subclass that exposes the protected {@code sanityCheck} method
     * as a public method for testing purposes.
     *
     * It also provides a {@code registerSanityChecker} helper that injects a
     * {@link SanityChecker} into the configurator via reflection. This avoids a
     * direct call to {@code addSanityChecker}, which is not present in the version
     * of {@link JoranConfiguratorBase} used for the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // expose the protected method
        public void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        // inject a sanity checker via reflection (compatible with all Logback versions)
        public void registerSanityChecker(SanityChecker checker) {
            try {
                // The field name in Logback is "sanityCheckers"
                java.lang.reflect.Field field = JoranConfiguratorBase.class.getDeclaredField("sanityCheckers");
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<SanityChecker> list = (List<SanityChecker>) field.get(this);
                list.add(checker);
            } catch (Exception e) {
                throw new RuntimeException("Failed to register sanity checker", e);
            }
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // Create a mock sanity checker that will record its invocation
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);
        configurator.registerSanityChecker(mockChecker);

        // Use a minimal concrete Model instance – an anonymous subclass is sufficient
        Model dummyModel = new Model() {
            // No additional behaviour required for this test
        };

        // Act ----------------------------------------------------------------
        configurator.callSanityCheck(dummyModel);

        // Assert -------------------------------------------------------------
        // Verify that the mock sanity checker was called exactly once with the same model
        Mockito.verify(mockChecker, Mockito.times(1)).check(Mockito.same(dummyModel));

        // Also verify that no other interactions occurred
        Mockito.verifyNoMoreInteractions(mockChecker);
    }
}
