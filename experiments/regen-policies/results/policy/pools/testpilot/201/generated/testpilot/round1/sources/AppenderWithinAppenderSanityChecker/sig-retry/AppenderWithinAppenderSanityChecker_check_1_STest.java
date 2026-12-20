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

        // Build the tree using the correct Model API (getModelChildren / getModelParent)
        when(root.getModelChildren()).thenReturn(singletonList(outerAppender));
        when(outerAppender.getModelChildren()).thenReturn(singletonList(innerAppender));
        when(innerAppender.getModelChildren()).thenReturn(Collections.emptyList());

        // Parent links
        when(root.getModelParent()).thenReturn(null);
        when(outerAppender.getModelParent()).thenReturn(root);
        when(innerAppender.getModelParent()).thenReturn(outerAppender);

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

        when(root2.getModelChildren()).thenReturn(singletonList(outerOnly));
        when(outerOnly.getModelChildren()).thenReturn(Collections.emptyList());

        when(root2.getModelParent()).thenReturn(null);
        when(outerOnly.getModelParent()).thenReturn(root2);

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
