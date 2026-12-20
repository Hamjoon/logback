package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link AppenderWithinAppenderSanityChecker#check(Model)} method.
 * The test builds a simple model hierarchy where an {@link AppenderModel}
 * contains another {@link AppenderModel} (i.e. a nested appender). The
 * checker is spied so that the {@code addWarn} calls can be captured and
 * inspected.
 */
public class AppenderWithinAppenderSanityChecker_check_1_SBTest {

    @Test
    public void testCheck() {
        // -----------------------------------------------------------------
        // Build a model tree:
        // root
        //  └─ parentAppender (line 5)
        //        └─ childAppender  (line 15)
        // -----------------------------------------------------------------
        Model root = Mockito.mock(Model.class);
        AppenderModel parentAppender = Mockito.mock(AppenderModel.class);
        AppenderModel childAppender = Mockito.mock(AppenderModel.class);

        // line numbers
        Mockito.when(root.getLineNumber()).thenReturn(1);
        Mockito.when(parentAppender.getLineNumber()).thenReturn(5);
        Mockito.when(childAppender.getLineNumber()).thenReturn(15);

        // sub‑model relationships
        Mockito.when(root.getSubModels()).thenReturn(Collections.singletonList(parentAppender));
        Mockito.when(parentAppender.getSubModels()).thenReturn(Collections.singletonList(childAppender));
        Mockito.when(childAppender.getSubModels()).thenReturn(Collections.emptyList());

        // -----------------------------------------------------------------
        // Spy on the checker to capture warning messages
        // -----------------------------------------------------------------
        AppenderWithinAppenderSanityChecker checker =
                Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // Execute the method under test
        checker.check(root);

        // -----------------------------------------------------------------
        // Verify that two warnings were emitted:
        //   1) the generic NESTED_APPENDERS_WARNING
        //   2) a detailed message containing the line numbers of both
        //      the outer and the nested appender.
        // -----------------------------------------------------------------
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(checker, Mockito.times(2)).addWarn(captor.capture());

        List<String> warnings = captor.getAllValues();
        assertThat("Two warnings should be emitted", warnings, hasSize(2));

        // first warning – generic message (contains the constant text)
        String genericWarning = warnings.get(0);
        assertTrue("First warning should contain the generic nested‑appender text",
                genericWarning.toLowerCase().contains("nested"));

        // second warning – detailed line‑number message
        String detailedWarning = warnings.get(1);
        assertThat("Detailed warning should mention the outer appender line number",
                detailedWarning, containsString("line 5"));
        assertThat("Detailed warning should mention the nested appender line number",
                detailedWarning, containsString("line 15"));
    }
}
