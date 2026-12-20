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

    @Test
    public void testSanityCheck() throws Exception {
        // Arrange ------------------------------------------------------------
        TestableJoranConfigurator configurator = new TestableJoranConfigurator();

        // Create a mock SanityChecker that we can verify later
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        // Replace the internal sanity‑checker list with a list containing our mock
        Field listField = JoranConfiguratorBase.class.getDeclaredField("sanityCheckList");
        listField.setAccessible(true);
        List<SanityChecker> mockList = new ArrayList<>();
        mockList.add(mockChecker);
        listField.set(configurator, mockList);

        // Create a dummy Model instance (the concrete type is irrelevant for this test)
        Model dummyModel = Mockito.mock(Model.class);

        // Act ----------------------------------------------------------------
        configurator.callSanityCheck(dummyModel);

        // Assert -------------------------------------------------------------
        // Verify that the mock checker was called exactly once with the supplied model
        Mockito.verify(mockChecker, Mockito.times(1)).check(dummyModel);
    }
}
