package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.spi.AppenderModel;
import ch.qos.logback.core.joran.spi.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderWithinAppenderSanityChecker_check_1_SBTest {

    @Test
    public void testCheck() {
        // ----- arrange -------------------------------------------------------
        // mock a root model that contains an appender (parent) which itself
        // contains another appender (child).  This should trigger the nested‑appender
        // warning logic inside AppenderWithinAppenderSanityChecker#check.
        Model root = mock(Model.class);
        AppenderModel parentAppender = mock(AppenderModel.class);
        AppenderModel childAppender = mock(AppenderModel.class);

        // line numbers used in the warning message
        when(parentAppender.getLineNumber()).thenReturn(10);
        when(childAppender.getLineNumber()).thenReturn(20);

        // build the model tree: root -> parentAppender -> childAppender
        when(root.getModelChildren()).thenReturn(Collections.singletonList(parentAppender));
        when(parentAppender.getModelChildren()).thenReturn(Collections.singletonList(childAppender));
        when(childAppender.getModelChildren()).thenReturn(Collections.emptyList());

        // ----- act -----------------------------------------------------------
        // spy on the checker so we can verify calls to the protected addWarn method
        AppenderWithinAppenderSanityChecker checker = spy(new AppenderWithinAppenderSanityChecker());
        checker.check(root);

        // ----- assert --------------------------------------------------------
        // capture the warning strings that were added
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(checker, times(2)).addWarn(captor.capture());

        // verify we got exactly two warnings
        assertEquals("Two warnings should be emitted", 2, captor.getAllValues().size());

        // first warning is the generic one (the constant NESTED_APPENDERS_WARNING)
        String genericWarning = captor.getAllValues().get(0);
        assertTrue("First warning should be the generic nested‑appender warning",
                genericWarning.toLowerCase().contains("nested") && genericWarning.toLowerCase().contains("appender"));

        // second warning should contain the exact line numbers of the parent and child
        String detailedWarning = captor.getAllValues().get(1);
        assertTrue("Detailed warning should contain parent line number",
                detailedWarning.contains("line 10"));
        assertTrue("Detailed warning should contain child line number",
                detailedWarning.contains("line 20"));
        assertTrue("Detailed warning should mention both appender and nested",
                detailedWarning.toLowerCase().contains("appender") && detailedWarning.toLowerCase().contains("nested"));
    }
}
