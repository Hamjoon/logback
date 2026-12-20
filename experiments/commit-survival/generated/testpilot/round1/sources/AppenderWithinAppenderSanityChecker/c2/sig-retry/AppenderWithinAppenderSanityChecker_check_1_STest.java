package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;

/**
 * Tests for {@link AppenderWithinAppenderSanityChecker#check(Model)}.
 *
 * The test builds two tiny model trees:
 * <ul>
 *   <li>A tree where an {@link AppenderModel} contains another {@link AppenderModel}
 *       – the checker must report an error.</li>
 *   <li>A tree where an {@link AppenderModel} has no nested appender – the checker must
 *       not report any error.</li>
 * </ul>
 *
 * The {@link AppenderWithinAppenderSanityChecker} is spied so that we can verify
 * calls to {@code addError(String)} (inherited from {@link ch.qos.logback.core.spi.ContextAwareBase}).
 */
public class AppenderWithinAppenderSanityChecker_check_1_STest {

    @Test
    public void testCheck() {
        // -------------------------------------------------
        // 1) Model with an appender inside another appender
        // -------------------------------------------------
        Model rootWithNested = Mockito.mock(Model.class);
        AppenderModel outerAppender = Mockito.mock(AppenderModel.class);
        AppenderModel innerAppender = Mockito.mock(AppenderModel.class);

        // root -> outerAppender -> innerAppender
        Mockito.when(rootWithNested.getModelChildren())
               .thenReturn(Collections.singletonList(outerAppender));
        Mockito.when(outerAppender.getModelChildren())
               .thenReturn(Collections.singletonList(innerAppender));
        // innerAppender has no children (irrelevant for this test)
        Mockito.when(innerAppender.getModelChildren())
               .thenReturn(Collections.emptyList());

        // Spy the checker to capture calls to addError(...)
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // Execute the sanity check
        checker.check(rootWithNested);

        // Verify that an error was reported because an appender was found within another appender
        Mockito.verify(checker, Mockito.times(1)).addError(anyString());

        // -------------------------------------------------
        // 2) Model without a nested appender
        // -------------------------------------------------
        // Reset interactions on the spy before the second scenario
        Mockito.reset(checker);

        Model rootWithoutNested = Mockito.mock(Model.class);
        AppenderModel loneAppender = Mockito.mock(AppenderModel.class);

        // root -> loneAppender (no children)
        Mockito.when(rootWithoutNested.getModelChildren())
               .thenReturn(Collections.singletonList(loneAppender));
        Mockito.when(loneAppender.getModelChildren())
               .thenReturn(Collections.emptyList());

        // Execute the sanity check again
        checker.check(rootWithoutNested);

        // Verify that no error was reported for the clean model
        Mockito.verify(checker, Mockito.never()).addError(anyString());
    }
}
