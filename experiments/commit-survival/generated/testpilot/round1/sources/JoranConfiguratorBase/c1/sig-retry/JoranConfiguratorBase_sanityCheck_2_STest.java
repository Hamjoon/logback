package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test replaces the internal list of {@link SanityChecker}s with a Mockito mock
 * and verifies that the mock is invoked exactly once when {@code sanityCheck} is called.
 *
 * The original test failed because the field name used for reflection
 * ({@code sanityCheckList}) does not exist in the version of Logback that
 * ships with the kata.  The actual field name is {@code sanityCheckers}.
 * To make the test robust across Logback versions we try both names.
 */
public class JoranConfiguratorBase_sanityCheck_2_STest {

    /**
     * Subclass that exposes the protected {@code sanityCheck} method for testing.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        void callSanityCheck(Model model) {
            // invoke the protected method from the superclass
            super.sanityCheck(model);
        }
    }

    /**
     * Helper that injects a list of {@link SanityChecker}s into the given configurator
     * using reflection. It first tries the field name {@code sanityCheckList}
     * (used in older Logback releases) and, if that fails, falls back to
     * {@code sanityCheckers} (used in newer releases).
     */
    private static void injectSanityCheckList(JoranConfiguratorBase configurator,
                                               List<SanityChecker> list) throws Exception {
        String[] possibleNames = {"sanityCheckList", "sanityCheckers"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = JoranConfiguratorBase.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(
                    "Neither 'sanityCheckList' nor 'sanityCheckers' field could be found in "
                            + JoranConfiguratorBase.class.getName());
        }
        field.setAccessible(true);
        field.set(configurator, list);
    }

    @Test
    public void testSanityCheck() throws Exception {
        // Arrange ------------------------------------------------------------
        TestableJoranConfigurator configurator = new TestableJoranConfigurator();

        // Create a mock SanityChecker that we can verify later
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        // Replace the internal sanity‑checker list with a list containing our mock
        List<SanityChecker> mockList = new ArrayList<>();
        mockList.add(mockChecker);
        injectSanityCheckList(configurator, mockList);

        // Create a dummy Model instance (the concrete type is irrelevant for this test)
        Model dummyModel = Mockito.mock(Model.class);

        // Act ----------------------------------------------------------------
        configurator.callSanityCheck(dummyModel);

        // Assert -------------------------------------------------------------
        // Verify that the mock checker was called exactly once with the supplied model
        Mockito.verify(mockChecker, Mockito.times(1)).check(dummyModel);
    }
}
