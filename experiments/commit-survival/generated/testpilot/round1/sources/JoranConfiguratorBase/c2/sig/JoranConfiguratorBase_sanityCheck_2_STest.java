package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test creates a concrete subclass of {@code JoranConfiguratorBase}, injects a mock
 * {@link SanityChecker} and verifies that the checker is invoked exactly once with the
 * expected arguments.
 */
public class JoranConfiguratorBase_sanityCheck_2_STest {

    /**
     * Minimal concrete implementation of {@link JoranConfiguratorBase} required for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        TestConfigurator() {
            // No‑arg constructor – context will be set later.
        }

        @Override
        protected void addInstanceRules(RuleStore rs) {
            // No rules needed for this test.
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // No rules needed for this test.
        }
    }

    @Test
    public void testSanityCheck() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create a configurator and assign a context.
        TestConfigurator configurator = new TestConfigurator();
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // 2. Prepare a mock SanityChecker and inject it into the configurator.
        @SuppressWarnings("unchecked")
        SanityChecker mockChecker = mock(SanityChecker.class);
        List<SanityChecker> checkerList = new ArrayList<>();
        checkerList.add(mockChecker);

        // The field holding the sanity checkers is named "sanityCheckers" in the
        // JoranConfiguratorBase source. We replace its contents via reflection.
        java.lang.reflect.Field field = JoranConfiguratorBase.class.getDeclaredField("sanityCheckers");
        field.setAccessible(true);
        field.set(configurator, checkerList);

        // 3. Create a simple top‑level model (ImportModel is a concrete subclass of Model).
        Model topModel = new ImportModel();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        // Invoke the protected method using reflection.
        Method sanityCheckMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("sanityCheck", Model.class);
        sanityCheckMethod.setAccessible(true);
        sanityCheckMethod.invoke(configurator, topModel);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the mock checker was called exactly once with the configurator
        // (as a ContextAware) and the supplied model.
        verify(mockChecker, times(1)).check(configurator, topModel);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockChecker);
    }
}
