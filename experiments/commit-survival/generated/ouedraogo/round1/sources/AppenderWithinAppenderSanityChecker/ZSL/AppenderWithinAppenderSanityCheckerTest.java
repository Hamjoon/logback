package ch.qos.logback.core.joran.sanity;

// Required imports
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A small concrete subclass that records every warning added via {@link #addWarn(String)}.
     */
    private static class RecordingChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " (exception: " + ex + ")");
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper subclass of {@link AppenderModel} that allows us to control the value returned by
     * {@code getClassName()}. The production code only cares whether the class name contains the
     * string “SiftingAppender”.
     */
    private static class TestAppenderModel extends AppenderModel {
        private final String className;

        TestAppenderModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /**
     * Utility method to create a generic {@link Model} with a given line number.
     */
    private static Model modelAtLine(int line) {
        Model m = new Model();
        m.setLineNumber(line);
        return m;
    }

    /**
     * Utility method to create an {@link AppenderModel} (or {@link TestAppenderModel}) with a
     * given line number.
     */
    private static AppenderModel appenderAtLine(int line) {
        AppenderModel a = new AppenderModel();
        a.setLineNumber(line);
        return a;
    }

    private static TestAppenderModel testAppenderAtLine(int line, String className) {
        TestAppenderModel a = new TestAppenderModel(className);
        a.setLineNumber(line);
        return a;
    }

    @Test
    public void testCheckWithNullModelDoesNothing() {
        RecordingChecker checker = new RecordingChecker();
        checker.check(null);
        assertTrue("No warnings should be recorded for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheckWhenThereIsNoNestedAppenderProducesNoWarnings() {
        RecordingChecker checker = new RecordingChecker();

        // Build a simple model tree: root -> single appender (no children)
        Model root = modelAtLine(1);
        AppenderModel app = appenderAtLine(2);
        root.addSubModel(app);

        checker.check(root);
        assertTrue("No warnings should be emitted when there is no nesting", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheckDetectsNestedAppenderAndEmitsCorrectWarnings() {
        RecordingChecker checker = new RecordingChecker();

        // Build a model tree:
        // root
        //   └─ outerAppender (line 10)
        //         └─ innerAppender (line 20)
        Model root = modelAtLine(1);
        AppenderModel outer = appenderAtLine(10);
        AppenderModel inner = appenderAtLine(20);
        outer.addSubModel(inner);
        root.addSubModel(outer);

        checker.check(root);
        List<String> warnings = checker.getWarnings();

        // Expect two warnings: the generic message and the detailed line‑number message
        assertThat("Two warning messages should be recorded", warnings, hasSize(2));
        assertThat(warnings.get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));
        assertThat(warnings.get(1), is("Appender at line 10 contains a nested appender at line 20"));
    }

    @Test
    public void testNestedAppenderInsideSiftingAppenderIsFilteredOut() {
        RecordingChecker checker = new RecordingChecker();

        // Build a model tree where the outer appender pretends to be a SiftingAppender.
        // The inner appender should be ignored by the sanity checker.
        Model root = modelAtLine(1);
        TestAppenderModel siftingOuter = testAppenderAtLine(30, "MySiftingAppender");
        AppenderModel inner = appenderAtLine(40);
        siftingOuter.addSubModel(inner);
        root.addSubModel(siftingOuter);

        checker.check(root);
        assertTrue("Warnings must be suppressed for nested appenders inside a SiftingAppender",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testDeepFindAllModelsOfTypeCollectsBothOuterAndInnerAppenderModels() {
        RecordingChecker checker = new RecordingChecker();

        // Build a nested structure similar to the one used in testCheckDetectsNestedAppender...
        Model root = modelAtLine(1);
        AppenderModel outer = appenderAtLine(11);
        AppenderModel inner = appenderAtLine(22);
        outer.addSubModel(inner);
        root.addSubModel(outer);

        // Use the default method from SanityChecker directly to collect all AppenderModel instances.
        List<Model> collected = new ArrayList<>();
        checker.deepFindAllModelsOfType(AppenderModel.class, collected, root);

        // Both outer and inner should be present, and the order should be outer first then inner.
        assertThat(collected, hasSize(2));
        assertThat(collected.get(0), sameInstance((Model) outer));
        assertThat(collected.get(1), sameInstance((Model) inner));
    }

    @Test
    public void testDeepFindNestedSubModelsOfTypeProducesCorrectPairs() {
        RecordingChecker checker = new RecordingChecker();

        // Build a three‑level nesting: outer -> middle -> inner
        Model root = modelAtLine(1);
        AppenderModel outer = appenderAtLine(5);
        AppenderModel middle = appenderAtLine(15);
        AppenderModel inner = appenderAtLine(25);

        middle.addSubModel(inner);
        outer.addSubModel(middle);
        root.addSubModel(outer);

        // First collect all appender models
        List<Model> allAppenders = new ArrayList<>();
        checker.deepFindAllModelsOfType(AppenderModel.class, allAppenders, root);

        // Now find nested pairs
        List<Pair<Model, Model>> pairs = checker.deepFindNestedSubModelsOfType(AppenderModel.class, allAppenders);

        // Expected pairs:
        // (outer, middle), (outer, inner), (middle, inner)
        assertThat(pairs, hasSize(3));

        // Helper to assert a pair exists
        assertTrue(pairs.stream().anyMatch(p ->
                p.first == outer && p.second == middle));
        assertTrue(pairs.stream().anyMatch(p ->
                p.first == outer && p.second == inner));
        assertTrue(pairs.stream().anyMatch(p ->
                p.first == middle && p.second == inner));
    }
}
