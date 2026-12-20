package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelBase;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests the {@link AppenderWithinAppenderSanityChecker#check(Model)} method.
 * The test builds a simple model tree that contains an appender with a nested
 * appender (which is not a sifting appender). The checker should emit two
 * warnings: a generic one and a detailed line‑number message.
 */
public class AppenderWithinAppenderSanityChecker_check_1_SBTest {

    @Test
    public void testCheck() {
        // ------------------------------------------------------------
        // Build a minimal model hierarchy:
        // root
        //  └─ outerAppender (line 10)
        //        └─ innerAppender (line 20)
        // ------------------------------------------------------------
        ModelBase root = new ModelBase();
        root.setLineNumber(1);

        AppenderModel outerAppender = new AppenderModel();
        outerAppender.setLineNumber(10);

        AppenderModel innerAppender = new AppenderModel();
        innerAppender.setLineNumber(20);

        // nest the inner appender inside the outer appender
        outerAppender.addChild(innerAppender);
        // attach the outer appender to the root model
        root.addChild(outerAppender);

        // Spy the checker so we can verify calls to addWarn(...)
        AppenderWithinAppenderSanityChecker checker =
                Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // Execute the method under test
        checker.check(root);

        // ------------------------------------------------------------
        // Verify that the expected warnings were added in the correct order
        // ------------------------------------------------------------
        InOrder inOrder = inOrder(checker);
        // 1. generic warning about nested appenders
        inOrder.verify(checker).addWarn(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        // 2. detailed warning containing the line numbers of the outer and inner appenders
        String expectedDetail = "Appender at line 10 contains a nested appender at line 20";
        inOrder.verify(checker).addWarn(expectedDetail);

        // No further warnings should have been issued
        verifyNoMoreInteractions(checker);
    }
}
