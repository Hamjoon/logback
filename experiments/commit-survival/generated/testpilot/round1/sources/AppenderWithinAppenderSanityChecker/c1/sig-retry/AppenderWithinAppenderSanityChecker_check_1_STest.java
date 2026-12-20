package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderWithinAppenderSanityChecker_check_1_STest {

    @Test
    public void testCheck() {
        // -----------------------------------------------------------------
        // 1. No nested appender – the checker must NOT report an error.
        // -----------------------------------------------------------------
        AppenderModel topLevelAppender = new AppenderModel(); // a stand‑alone appender
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // invoke the check
        checker.check(topLevelAppender);

        // verify that no error was added
        verify(checker, never()).addError(anyString());

        // -----------------------------------------------------------------
        // 2. Nested appender – the checker MUST report an error.
        // -----------------------------------------------------------------
        // reset previous interactions
        clearInvocations(checker);

        // build a model where an appender contains another appender
        AppenderModel parentAppender = new AppenderModel();
        AppenderModel childAppender = new AppenderModel();

        // The Model class (super‑type of AppenderModel) provides the addChild method.
        // Cast to Model to make the call explicit and avoid compilation issues with
        // versions of Logback where AppenderModel does not expose addChild directly.
        ((Model) parentAppender).addChild(childAppender); // illegal nesting

        // invoke the check again
        checker.check(parentAppender);

        // verify that an error was added exactly once and that the message mentions the problem
        verify(checker, times(1)).addError(argThat(message ->
                message != null && message.toLowerCase().contains("appender within appender")
        ));
    }
}
