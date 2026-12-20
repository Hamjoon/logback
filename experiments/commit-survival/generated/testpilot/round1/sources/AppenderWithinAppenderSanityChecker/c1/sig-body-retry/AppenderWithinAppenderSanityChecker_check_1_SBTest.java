package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderWithinAppenderSanityChecker_check_1_SBTest {

    /**
     * Verifies that {@link AppenderWithinAppenderSanityChecker#check(Model)} emits a
     * generic warning followed by a detailed warning when an {@link AppenderModel}
     * contains another {@link AppenderModel} that is **not** a sifting appender.
     */
    @Test
    public void testCheck() {
        // ----- build a model tree -------------------------------------------------
        // root model (could be any concrete Model)
        Model root = new Model();
        root.setLineNumber(1);

        // outer appender (line 10)
        AppenderModel outerAppender = new AppenderModel();
        outerAppender.setLineNumber(10);

        // inner appender (line 20) – nested inside the outer appender
        AppenderModel innerAppender = new AppenderModel();
        innerAppender.setLineNumber(20);

        // nest the inner appender inside the outer appender
        // The Model API exposes the underlying children list via getChildren()
        outerAppender.getChildren().add(innerAppender);
        // attach the outer appender to the root model
        root.getChildren().add(outerAppender);

        // ----- create a checker that records warnings ----------------------------
        class RecordingChecker extends AppenderWithinAppenderSanityChecker {
            final List<String> warnings = new ArrayList<>();

            @Override
            public void addWarn(String msg) {
                warnings.add(msg);
            }
        }

        RecordingChecker checker = new RecordingChecker();

        // ----- invoke the method under test ---------------------------------------
        checker.check(root);

        // ----- assertions ---------------------------------------------------------
        // Expect two warnings: the generic one and the detailed line‑number message
        assertThat("Exactly two warnings should be recorded", checker.warnings, hasSize(2));

        // The first warning must be the constant defined in the checker
        String genericWarning = checker.warnings.get(0);
        assertThat(genericWarning, containsString("nested appender")); // sanity check on content

        // The second warning must contain the line numbers of both appenders
        String detailedWarning = checker.warnings.get(1);
        assertThat(detailedWarning,
                allOf(containsString("line 10"), containsString("line 20")));

        // No additional warnings should be present
        assertThat(checker.warnings, not(hasItem(startsWith("Unexpected"))));
    }
}
