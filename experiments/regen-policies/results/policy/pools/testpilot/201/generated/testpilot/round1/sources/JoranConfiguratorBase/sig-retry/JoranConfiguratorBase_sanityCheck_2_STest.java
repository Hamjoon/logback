package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_STest {

    @Test
    public void testSanityCheck() {
        // --------------------------------------------------------------------
        // Arrange – a simple model and a mock context
        // --------------------------------------------------------------------
        Model model = new Model();
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // 1) Verify that the configured SanityChecker is invoked exactly once
        // --------------------------------------------------------------------
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            // JoranConfiguratorBase defines a protected getSanityCheckers()
            // method; we simply provide our own implementation without @Override
            // to avoid compilation issues if the signature changes.
            protected List<SanityChecker> getSanityCheckers() {
                return Collections.singletonList(mockChecker);
            }

            // expose the protected sanityCheck method for the test
            public void invokeSanityCheck(Model m) {
                sanityCheck(m);
            }
        };
        configurator.setContext(mockContext);

        configurator.invokeSanityCheck(model);

        // SanityChecker.check takes only a Model argument in Logback
        Mockito.verify(mockChecker, Mockito.times(1)).check(model);

        // --------------------------------------------------------------------
        // 2) Verify that an exception thrown by a SanityChecker propagates
        // --------------------------------------------------------------------
        SanityChecker throwingChecker = new SanityChecker() {
            @Override
            public void check(Model topModel) {
                throw new IllegalStateException("sanity failure");
            }
        };

        JoranConfiguratorBase failingConfigurator = new JoranConfiguratorBase() {
            protected List<SanityChecker> getSanityCheckers() {
                return Collections.singletonList(throwingChecker);
            }

            public void invokeSanityCheck(Model m) {
                sanityCheck(m);
            }
        };
        failingConfigurator.setContext(mockContext);

        try {
            failingConfigurator.invokeSanityCheck(model);
            fail("Expected IllegalStateException to be propagated from sanityCheck");
        } catch (IllegalStateException e) {
            assertEquals("sanity failure", e.getMessage());
        }
    }
}
