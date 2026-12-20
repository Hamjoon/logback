package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class AppenderWithinAppenderSanityChecker_check_1_STest {

    @Test
    public void testCheck() {
        // Create a spy so we can verify calls to addError()
        AppenderWithinAppenderSanityChecker checker = spy(new AppenderWithinAppenderSanityChecker());

        // -------------------------------------------------
        // Scenario 1: an appender defined inside another appender
        // -------------------------------------------------
        Model rootWithNested = new Model();
        AppenderModel outerAppender = new AppenderModel();
        AppenderModel innerAppender = new AppenderModel();

        // Build the hierarchy using the public getChildren() list
        rootWithNested.getChildren().add(outerAppender);
        outerAppender.getChildren().add(innerAppender);

        // Run the sanity check
        checker.check(rootWithNested);

        // Verify that an error was reported
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(checker).addError(errorCaptor.capture());
        String errorMessage = errorCaptor.getValue();

        // The error message should mention an appender being within another appender
        assertThat(errorMessage, Matchers.containsString("Appender"));
        assertThat(errorMessage, Matchers.containsString("within"));

        // Reset interactions before the next scenario
        reset(checker);

        // -------------------------------------------------
        // Scenario 2: a single appender (no nesting)
        // -------------------------------------------------
        Model rootWithoutNested = new Model();
        AppenderModel loneAppender = new AppenderModel();

        // Build the hierarchy (just one appender)
        rootWithoutNested.getChildren().add(loneAppender);

        // Run the sanity check again
        checker.check(rootWithoutNested);

        // Verify that no error was reported this time
        verify(checker, never()).addError(anyString());
    }
}
