package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Tests for {@link AppenderWithinAppenderSanityChecker#check(Model)}.
 */
public class AppenderWithinAppenderSanityChecker_check_1_STest {

    @Test
    public void testCheck() {
        // -------------------------------------------------
        // Scenario 1: nested appender -> an error must be reported
        // -------------------------------------------------
        // Create a spy of the checker so we can verify calls to addError(...)
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // Mock the model hierarchy: root -> outerAppender -> innerAppender
        Model root = mock(Model.class);
        AppenderModel outerAppender = mock(AppenderModel.class);
        AppenderModel innerAppender = mock(AppenderModel.class);

        // Build the tree
        when(root.getChildren()).thenReturn(singletonList(outerAppender));
        when(outerAppender.getChildren()).thenReturn(singletonList(innerAppender));
        when(innerAppender.getChildren()).thenReturn(Collections.emptyList());

        // Parent links
        when(root.getParent()).thenReturn(null);
        when(outerAppender.getParent()).thenReturn(root);
        when(innerAppender.getParent()).thenReturn(outerAppender);

        // Execute the check
        checker.check(root);

        // Verify that an error was added because an appender was found inside another appender
        verify(checker, times(1)).addError(Mockito.matches(".*Appender.*"));

        // -------------------------------------------------
        // Scenario 2: no nested appender -> no error should be reported
        // -------------------------------------------------
        // Reset interactions on the spy
        clearInvocations(checker);

        // New model where the outer appender has no children
        Model root2 = mock(Model.class);
        AppenderModel outerOnly = mock(AppenderModel.class);

        when(root2.getChildren()).thenReturn(singletonList(outerOnly));
        when(outerOnly.getChildren()).thenReturn(Collections.emptyList());

        when(root2.getParent()).thenReturn(null);
        when(outerOnly.getParent()).thenReturn(root2);

        // Execute the check again
        checker.check(root2);

        // Verify that addError was NOT called this time
        verify(checker, never()).addError(Mockito.anyString());
    }

    // Helper to avoid creating a new list each time
    private static List<Model> singletonList(Model m) {
        return Collections.singletonList(m);
    }
}
