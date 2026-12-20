package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A concrete subclass that records all warnings issued via {@code addWarn}.
     */
    private static class RecordingChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * A concrete {@link AppenderModel} that allows us to set the class name
     * used by {@code isSiftingAppender}.  The real {@code AppenderModel}
     * already defines {@code getClassName()}, but the setter is not part of the
     * public API we are allowed to use, so we expose it through this subclass.
     */
    private static class TestAppenderModel extends AppenderModel {
        private String className;

        void setClassName(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return this.className;
        }
    }

    /**
     * Helper to create a generic {@link Model} with a given line number.
     */
    private static Model modelAtLine(int line) {
        Model m = new Model();
        m.setLineNumber(line);
        return m;
    }

    /**
     * Helper to create an {@link AppenderModel} with a given line number and
     * class name.
     */
    private static TestAppenderModel appenderAtLine(int line, String className) {
        TestAppenderModel a = new TestAppenderModel();
        a.setLineNumber(line);
        a.setClassName(className);
        return a;
    }

    /** -------------------------------------------------------------
     *  Test 1 – check(null) must not produce any warnings.
     * ------------------------------------------------------------- */
    @Test
    public void testCheckWithNullModelProducesNoWarnings() {
        RecordingChecker checker = new RecordingChecker();
        checker.check(null);
        assertThat("No warnings should be emitted for a null model", checker.getWarnings(), is(empty()));
    }

    /** -------------------------------------------------------------
     *  Test 2 – model without any AppenderModel children should be silent.
     * ------------------------------------------------------------- */
    @Test
    public void testCheckWithNoAppenderModelsProducesNoWarnings() {
        Model root = modelAtLine(10);
        Model child = modelAtLine(11);
        root.addSubModel(child);               // plain Model, not an AppenderModel

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);
        assertThat("No warnings should be emitted when there are no AppenderModel instances",
                checker.getWarnings(), is(empty()));
    }

    /** -------------------------------------------------------------
     *  Test 3 – a single AppenderModel (no nesting) must not trigger a warning.
     * ------------------------------------------------------------- */
    @Test
    public void testSingleAppenderNoNestedWarning() {
        Model root = modelAtLine(20);
        TestAppenderModel appender = appenderAtLine(21, "ch.qos.logback.core.AppenderBase");
        root.addSubModel(appender);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);
        assertThat("A solitary appender should not cause a nested‑appender warning",
                checker.getWarnings(), is(empty()));
    }

    /** -------------------------------------------------------------
     *  Test 4 – a nested appender (parent not a SiftingAppender) must raise
     *           the generic warning plus a line‑number specific warning.
     * ------------------------------------------------------------- */
    @Test
    public void testNestedAppenderProducesWarnings() {
        Model root = modelAtLine(30);

        // parent appender at line 31
        TestAppenderModel parent = appenderAtLine(31, "ch.qos.logback.core.AppenderBase");
        // child appender at line 32, nested inside the parent
        TestAppenderModel child = appenderAtLine(32, "ch.qos.logback.core.AppenderBase");
        parent.addSubModel(child);

        root.addSubModel(parent);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertThat("Two warnings should be emitted (generic + specific)", warnings, hasSize(2));
        assertThat(warnings.get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));
        assertThat(warnings.get(1),
                is("Appender at line 31 contains a nested appender at line 32"));
    }

    /** -------------------------------------------------------------
     *  Test 5 – nested appender where the outer appender is a SiftingAppender
     *           must be filtered out (no warnings).
     * ------------------------------------------------------------- */
    @Test
    public void testNestedAppenderInsideSiftingAppenderIsIgnored() {
        Model root = modelAtLine(40);

        // outer appender is a SiftingAppender (line 41)
        TestAppenderModel sifting = appenderAtLine(41, "ch.qos.logback.core.sift.SiftingAppender");
        // inner appender (line 42)
        TestAppenderModel inner = appenderAtLine(42, "ch.qos.logback.core.AppenderBase");
        sifting.addSubModel(inner);

        root.addSubModel(sifting);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        assertThat("Warnings must be suppressed when the outer appender is a SiftingAppender",
                checker.getWarnings(), is(empty()));
    }

    /** -------------------------------------------------------------
     *  Test 6 – multiple nested pairs at different depths.
     * ------------------------------------------------------------- */
    @Test
    public void testMultipleNestedAppendersAllReported() {
        Model root = modelAtLine(50);

        // First pair: parent at 51, child at 52
        TestAppenderModel parent1 = appenderAtLine(51, "A1");
        TestAppenderModel child1  = appenderAtLine(52, "A1");
        parent1.addSubModel(child1);
        root.addSubModel(parent1);

        // Second pair, deeper nesting:
        //   grandParent at 53 -> parent2 at 54 -> child2 at 55
        TestAppenderModel grandParent = appenderAtLine(53, "GP");
        TestAppenderModel parent2     = appenderAtLine(54, "P2");
        TestAppenderModel child2      = appenderAtLine(55, "C2");
        parent2.addSubModel(child2);
        grandParent.addSubModel(parent2);
        root.addSubModel(grandParent);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();

        // Expected: one generic warning + three specific warnings (two pairs, each pair gives one line warning)
        // Actually each nested pair results in ONE specific warning.
        // We have two nested pairs: (parent1, child1) and (parent2, child2)
        // So total warnings = 1 generic + 2 specifics = 3
        assertThat("Three warnings expected (generic + two specifics)", warnings, hasSize(3));
        assertThat(warnings.get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));

        // Verify the specific warnings contain the correct line numbers (order is not guaranteed)
        assertThat(warnings.subList(1, 3), containsInAnyOrder(
                "Appender at line 51 contains a nested appender at line 52",
                "Appender at line 54 contains a nested appender at line 55"
        ));
    }

    /** -------------------------------------------------------------
     *  Test 7 – ensure that an AppenderModel with a null class name is treated
     *           as a non‑sifting appender (i.e., it is *not* filtered out).
     * ------------------------------------------------------------- */
    @Test
    public void testAppenderWithNullClassNameIsNotConsideredSifting() {
        Model root = modelAtLine(60);

        TestAppenderModel outer = appenderAtLine(61, null); // className == null
        TestAppenderModel inner = appenderAtLine(62, "SomeAppender");
        outer.addSubModel(inner);
        root.addSubModel(outer);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertThat(warnings, hasSize(2));
        assertThat(warnings.get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));
        assertThat(warnings.get(1),
                is("Appender at line 61 contains a nested appender at line 62"));
    }
}
