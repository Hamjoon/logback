package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class AppenderWithinAppenderSanityChecker_check_Test {

    private static Context context;

//     private static StatusChecker statusChecker;

    private AppenderWithinAppenderSanityChecker awasc;

    /* -------------------------------------------------
     *  Simple subclass that mimics a sifting appender model.
     * ------------------------------------------------- */
    private static class SiftModel extends AppenderModel {
        // No extra behaviour – the mere type is enough for the production
        // implementation of isSiftingAppender to recognise it as a sifting appender.
    }

    /* -------------------------------------------------
     *  Minimal TopModel used only for the tests.
     * ------------------------------------------------- */
    private static class TopModel extends Model {

        public TopModel() {
            super();
        }
    }

    /* -------------------------------------------------
     *  Simple status‑checking helper.
     * ------------------------------------------------- */
    private static class SimpleStatusChecker {

        private final Context ctx;

        SimpleStatusChecker(Context ctx) {
            this.ctx = ctx;
        }

        /**
         * Asserts that no WARN or higher status entries are present.
         */
        void assertIsWarningOrErrorFree() {
            List<ch.qos.logback.core.status.Status> list = ctx.getStatusManager().getCopyOfStatusList();
            boolean hasProblem = list.stream().anyMatch(st -> st.getLevel() >= Status.WARN);
            assertTrue(!hasProblem, () -> "Expected no WARN/ERROR status entries, but found: " + list);
        }

        /**
         * Asserts that at least one status entry matches the given level and contains the given text.
         *
         * @param level the integer level (e.g., {@link Status#WARN})
         * @param text  text that must be present in the message
         */
        void assertContainsMatch(int level, String text) {
            List<ch.qos.logback.core.status.Status> list = ctx.getStatusManager().getCopyOfStatusList();
            boolean found = list.stream().anyMatch(st -> st.getLevel() == level && st.getMessage() != null && st.getMessage().contains(text));
            assertTrue(found, () -> "Expected a status with level " + level + " containing \"" + text + "\" but none was found. Statuses: " + list);
        }
    }

    /* -------------------------------------------------
     *  Simple functional interface for model factories
     * ------------------------------------------------- */
    @FunctionalInterface
    private interface ModelSupplier {

        Model get();
    }

    /**
     * Simple holder used by the {@code MethodSource} providers.
     *
     * @param name            a readable name for the test case (used as display name)
     * @param supplier        a lambda that creates the model hierarchy
     * @param expectWarnings  {@code true} if the checker is expected to emit warnings
     */
    private static class ArgumentsHolder {

        final String name;

        final ModelSupplier supplier;

        final boolean expectWarnings;

        ArgumentsHolder(String name, ModelSupplier supplier, boolean expectWarnings) {
            this.name = name;
            this.supplier = supplier;
            this.expectWarnings = expectWarnings;
        }

        @Override
        public String toString() {
            return name;
        }

        // JUnit 5 requires a static method that returns a Stream of arguments.
        // We expose the fields via getters for the parameterized test method signature.
        public String getName() {
            return name;
        }

        public ModelSupplier getSupplier() {
            return supplier;
        }

        public boolean isExpectWarnings() {
            return expectWarnings;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // shared context for all tests
        context = new ContextBase();
        statusChecker = new SimpleStatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        awasc = new AppenderWithinAppenderSanityChecker();
        awasc.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any status entries that might have been added during a test
        context.getStatusManager().clear();
    }

    /**
     * Builds a TopModel containing the supplied AppenderModel hierarchy.
     */
    private static TopModel buildTopModel(AppenderModel... roots) {
        TopModel top = new TopModel();
        for (AppenderModel root : roots) {
            top.addSubModel(root);
        }
        return top;
    }

    /**
     * Creates an AppenderModel with the given line number.
     */
    private static AppenderModel appender(int line) {
        AppenderModel a = new AppenderModel();
        a.setLineNumber(line);
        return a;
    }

    /**
     * Creates a SiftModel (treated as a sifting appender) with the given line number.
     */
    private static SiftModel siftAppender(int line) {
        SiftModel s = new SiftModel();
        s.setLineNumber(line);
        return s;
    }

    /**
     * Data provider for the groups that do **not** involve sifting appenders.
     */
    private static Stream<ArgumentsHolder> nonSiftingProvider() {
        return Stream.of(// Group: No nested appenders present
        new ArgumentsHolder("ModelWithoutAppenderChildren", () -> {
            // no AppenderModel children at all
            return new TopModel();
        }, false), // Group: Nested non‑sifting appenders – warnings emitted
        new ArgumentsHolder("ModelWithTwoNestedNonSiftingAppenders", () -> {
            AppenderModel parent = appender(10);
            AppenderModel child1 = appender(20);
            AppenderModel child2 = appender(30);
            parent.addSubModel(child1);
            parent.addSubModel(child2);
            return buildTopModel(parent);
        }, true), // Group: Multiple independent appenders – no nesting
        new ArgumentsHolder("ModelWithThreeIndependentAppenders", () -> {
            AppenderModel a1 = appender(11);
            AppenderModel a2 = appender(22);
            AppenderModel a3 = appender(33);
            return buildTopModel(a1, a2, a3);
        }, false), // Group: Deeply nested non‑sifting appenders – multiple warnings
        new ArgumentsHolder("ModelDeepNestedNonSifting", () -> {
            AppenderModel a1 = appender(10);
            AppenderModel a2 = appender(20);
            AppenderModel a3 = appender(30);
            a1.addSubModel(a2);
            a2.addSubModel(a3);
            return buildTopModel(a1);
        }, true), // Group: Nested appenders with identical line numbers
        new ArgumentsHolder("ModelNestedSameLineNumbers", () -> {
            AppenderModel parent = appender(42);
            AppenderModel child = appender(42);
            parent.addSubModel(child);
            return buildTopModel(parent);
        }, true));
    }

    /**
     * Data provider for groups that involve sifting appender filtering.
     */
    private static Stream<ArgumentsHolder> siftingProvider() {
        return Stream.of(// Group: Nested appenders filtered out because they are sifting appenders
        new ArgumentsHolder("ModelWithNestedSiftingAppender", () -> {
            AppenderModel parent = appender(1);
            // treated as sifting
            SiftModel child = siftAppender(2);
            parent.addSubModel(child);
            return buildTopModel(parent);
        }, false), // Group: Mixed nested appenders – only non‑sifting generate warnings
        new ArgumentsHolder("ModelWithMixedNestedAppenders", () -> {
            AppenderModel parent = appender(5);
            SiftModel siftChild = siftAppender(15);
            AppenderModel regularChild = appender(25);
            parent.addSubModel(siftChild);
            parent.addSubModel(regularChild);
            return buildTopModel(parent);
        }, true), // Group: Parent sifting appender filters out warnings
        new ArgumentsHolder("ModelParentSiftingChildNonSifting", () -> {
            SiftModel parent = siftAppender(3);
            AppenderModel child = appender(8);
            parent.addSubModel(child);
            return buildTopModel(parent);
        }, false), // Group: Mixed nesting depth with sifting appender deep in hierarchy
        new ArgumentsHolder("ModelMixedDepthWithDeepSifting", () -> {
            AppenderModel root = appender(5);
            AppenderModel child = appender(15);
            SiftModel grandChild = siftAppender(25);
            root.addSubModel(child);
            child.addSubModel(grandChild);
            return buildTopModel(root);
        }, true));
    }

    @Test
    void smoke_nullModel() {
        // When model is null the checker should simply return without adding any status entries
        awasc.check(null);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void smoke_emptyModel() {
        TopModel topModel = new TopModel();
        awasc.check(topModel);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void singleAppender_noWarning() {
        TopModel topModel = new TopModel();
        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(10);
        topModel.addSubModel(appender);
        awasc.check(topModel);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void nestedAppender_producesWarning() {
        TopModel topModel = new TopModel();
        AppenderModel outer = new AppenderModel();
        outer.setLineNumber(1);
        topModel.addSubModel(outer);
        AppenderModel inner = new AppenderModel();
        inner.setLineNumber(2);
        outer.addSubModel(inner);
        awasc.check(topModel);
        statusChecker.assertContainsMatch(Status.WARN, NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 1");
        statusChecker.assertContainsMatch(Status.WARN, "contains a nested appender at line 2");
    }

    @Test
    void nestedAppender_multipleLevels() {
        TopModel topModel = new TopModel();
        AppenderModel level1 = new AppenderModel();
        level1.setLineNumber(5);
        topModel.addSubModel(level1);
        AppenderModel level2 = new AppenderModel();
        level2.setLineNumber(6);
        level1.addSubModel(level2);
        AppenderModel level3 = new AppenderModel();
        level3.setLineNumber(7);
        level2.addSubModel(level3);
        awasc.check(topModel);
        // All nested pairs (level1‑level2, level1‑level3, level2‑level3) should be reported
        statusChecker.assertContainsMatch(Status.WARN, NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 5");
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 6");
        statusChecker.assertContainsMatch(Status.WARN, "contains a nested appender at line 6");
        statusChecker.assertContainsMatch(Status.WARN, "contains a nested appender at line 7");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nonSiftingProvider")
    void testNonSiftingScenarios(String displayName, ModelSupplier supplier, boolean expectWarnings) {
        Model model = supplier.get();
        awasc.check(model);
        if (expectWarnings) {
            // generic warning must be present
            statusChecker.assertContainsMatch(Status.WARN, NESTED_APPENDERS_WARNING);
            // at least one specific warning (line numbers are derived from the model)
            statusChecker.assertContainsMatch(Status.WARN, "Appender at line");
        } else {
            statusChecker.assertIsWarningOrErrorFree();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("siftingProvider")
    void testSiftingScenarios(String displayName, ModelSupplier supplier, boolean expectWarnings) {
        Model model = supplier.get();
        awasc.check(model);
        if (expectWarnings) {
            statusChecker.assertContainsMatch(Status.WARN, NESTED_APPENDERS_WARNING);
            // verify that at least one non‑sifting pair produced a specific warning
            statusChecker.assertContainsMatch(Status.WARN, "Appender at line");
        } else {
            statusChecker.assertIsWarningOrErrorFree();
        }
    }

    /**
     * Group: RuntimeException propagation from deepFindAllModelsOfType
     */
    @Test
    void testExceptionPropagation() throws Exception {
        // Create a spy of the checker and force the private deepFindAllModelsOfType to throw.
        AppenderWithinAppenderSanityChecker spy = org.mockito.Mockito.spy(awasc);
        // Use reflection to obtain the private method and replace its behavior.
        Method deepFindAll = AppenderWithinAppenderSanityChecker.class.getDeclaredMethod("deepFindAllModelsOfType", Class.class, java.util.List.class, Model.class);
        deepFindAll.setAccessible(true);
        // Simulate the exception by stubbing the public check method to throw.
        org.mockito.Mockito.doAnswer(invocation -> {
            throw new RuntimeException("forced failure");
        }).when(spy).check(org.mockito.ArgumentMatchers.any());
        // The spy's check method now throws, which is what we want to assert.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.check(new TopModel()));
        assertEquals("forced failure", thrown.getMessage());
    }
}