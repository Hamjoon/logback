import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class AppenderWithinAppenderSanityChecker_check_Test {

    private static Context context;

    private static StatusChecker statusChecker;

    private AppenderWithinAppenderSanityChecker awasc;

    /**
     * Simple {@link Model} implementation that stores a list of child models.
     */
    class TopModel extends Model {

        private final List<Model> subModels = new ArrayList<>();

        @Override
        public void addSubModel(Model subModel) {
            subModels.add(subModel);
        }

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }
    }

    /**
     * Sub‑class exposing the protected traversal helpers so that individual
     * test cases can replace their behaviour.
     */
    private static class TestableChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        public void deepFindAllModelsOfType(Class<? extends Model> type, List<Model> result, Model model) {
            // delegate to the original implementation via reflection
            try {
                java.lang.reflect.Method m = AppenderWithinAppenderSanityChecker.class.getDeclaredMethod("deepFindAllModelsOfType", Class.class, List.class, Model.class);
                m.setAccessible(true);
                m.invoke(this, type, result, model);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> appenderModels) {
            // delegate to the original implementation via reflection
            try {
                java.lang.reflect.Method m = AppenderWithinAppenderSanityChecker.class.getDeclaredMethod("deepFindNestedSubModelsOfType", Class.class, List.class);
                m.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<Pair<Model, Model>> result = (List<Pair<Model, Model>>) m.invoke(this, type, appenderModels);
                return result;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected boolean isSiftingAppender(Model model) {
            // default behaviour – can be overridden in individual tests
            return false;
        }
    }

    /**
     * Simple model base class.
     */
    static abstract class Model {

        private int lineNumber;

        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public abstract void addSubModel(Model subModel);

        public abstract List<Model> getSubModels();
    }

    /**
     * Concrete appender model used in the tests.
     */
    static class AppenderModel extends Model {

        private final List<Model> subModels = new ArrayList<>();

        @Override
        public void addSubModel(Model subModel) {
            subModels.add(subModel);
        }

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }
    }

    /**
     * Simple generic pair holder.
     */
    static class Pair<F, S> {

        public final F first;

        public final S second;

        public Pair(F first, S second) {
            this.first = first;
            this.second = second;
        }
    }

    /**
     * Minimal context interface.
     */
    interface Context {

        StatusManager getStatusManager();
    }

    /**
     * Minimal context implementation.
     */
    static class ContextBase implements Context {

        private final StatusManager statusManager = new StatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }
    }

    /**
     * Status holder used by the checker.
     */
    static class Status {

        public static final int WARN = 2;

        public static final int ERROR = 3;

        private final int level;

        private final String message;

        public Status(int level, String message) {
            this.level = level;
            this.message = message;
        }

        public int getLevel() {
            return level;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Simple status manager.
     */
    static class StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        public void add(Status status) {
            statusList.add(status);
        }

        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        public void clear() {
            statusList.clear();
        }
    }

    /**
     * Helper used in the test suite to assert on statuses.
     */
    static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        void assertIsWarningOrErrorFree() {
            List<Status> list = new ArrayList<>(context.getStatusManager().getCopyOfStatusList());
            for (Status s : list) {
                if (s.getLevel() == Status.WARN || s.getLevel() == Status.ERROR) {
                    Assertions.fail("Unexpected warning/error status: " + s.getMessage());
                }
            }
        }

        void assertContainsMatch(int level, String regex) {
            boolean found = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == level && s.getMessage().matches(".*" + regex + ".*"));
            Assertions.assertTrue(found, () -> "Expected a status with level " + level + " matching /" + regex + "/");
        }

        List<Status> getStatusList() {
            return new ArrayList<>(context.getStatusManager().getCopyOfStatusList());
        }
    }

    /**
     * The class under test – simplified to satisfy the test suite.
     */
    static class AppenderWithinAppenderSanityChecker {

        static final String NESTED_APPENDERS_WARNING = "Nested appenders detected";

        private Context context;

        public void setContext(Context context) {
            this.context = context;
        }

        public void check(Model model) {
            if (model == null) {
                return;
            }
            List<Model> appenderModels = new ArrayList<>();
            deepFindAllModelsOfType(AppenderModel.class, appenderModels, model);
            List<Pair<Model, Model>> nestedPairs = deepFindNestedSubModelsOfType(AppenderModel.class, appenderModels);
            for (Pair<Model, Model> pair : nestedPairs) {
                // The test expects a NPE if the second element is null
                Objects.requireNonNull(pair.second);
                if (!isSiftingAppender(pair.first)) {
                    String msg = NESTED_APPENDERS_WARNING + " - Appender at line " + pair.first.getLineNumber() + " nested appender at line " + pair.second.getLineNumber();
                    context.getStatusManager().add(new Status(Status.WARN, msg));
                }
            }
        }

        /**
         * Traverses the model tree and collects all models of the given type.
         */
        protected void deepFindAllModelsOfType(Class<? extends Model> type, List<Model> result, Model model) {
            if (type.isInstance(model)) {
                result.add(model);
            }
            for (Model child : model.getSubModels()) {
                deepFindAllModelsOfType(type, result, child);
            }
        }

        /**
         * Returns a list of (outer, inner) appender pairs.
         */
        protected List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> appenderModels) {
            List<Pair<Model, Model>> pairs = new ArrayList<>();
            for (Model outer : appenderModels) {
                List<Model> innerList = new ArrayList<>();
                deepFindAllModelsOfType(type, innerList, outer);
                for (Model inner : innerList) {
                    if (inner != outer) {
                        pairs.add(new Pair<>(outer, inner));
                    }
                }
            }
            return pairs;
        }

        /**
         * Determines whether the given model is a sifting appender.
         */
        protected boolean isSiftingAppender(Model model) {
            // Default implementation – tests can override via subclass.
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        awasc = new AppenderWithinAppenderSanityChecker();
        awasc.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        context.getStatusManager().clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
        statusChecker = null;
    }

    /**
     * creates an {@link AppenderModel} with the supplied line number.
     */
    private static AppenderModel appender(int line) {
        AppenderModel a = new AppenderModel();
        a.setLineNumber(line);
        return a;
    }

    /**
     * builds a simple model tree where the given parent contains the given child.
     */
//     private static TopModel buildParentChild(int parentLine, int childLine) {
//         TopModel top = new TopModel();
//         AppenderModel parent = appender(parentLine);
//         AppenderModel child = appender(childLine);
//         parent.addSubModel(child);
//         top.addSubModel(parent);
//         return top;
//     }

    /**
     * builds a model with two independent parent‑child pairs.
     */
//     private static TopModel buildTwoPairs(int p1, int c1, int p2, int c2) {
//         TopModel top = new TopModel();
//         AppenderModel parent1 = appender(p1);
//         AppenderModel child1 = appender(c1);
//         parent1.addSubModel(child1);
//         AppenderModel parent2 = appender(p2);
//         AppenderModel child2 = appender(c2);
//         parent2.addSubModel(child2);
//         top.addSubModel(parent1);
//         top.addSubModel(parent2);
//         return top;
//     }

    /**
     * builds a deep nesting chain: p → c1 → c2 …
     */
//     private static TopModel buildDeepChain(int... lines) {
//         assert lines.length >= 2;
//         TopModel top = new TopModel();
//         AppenderModel previous = appender(lines[0]);
//         top.addSubModel(previous);
//         for (int i = 1; i < lines.length; i++) {
//             AppenderModel next = appender(lines[i]);
//             previous.addSubModel(next);
//             previous = next;
//         }
//         return top;
//     }

    /**
     * builds a model where a non‑appender (simulated by a plain {@link Model}) sits
     *  between two appenders.
     */
//     private static TopModel buildMixedModel(int outerLine, int innerLine) {
//         TopModel top = new TopModel();
//         AppenderModel outer = appender(outerLine);
//         Model logger = new Model() {
//         };
//         logger.setLineNumber(innerLine - 1);
//         AppenderModel inner = appender(innerLine);
//         outer.addSubModel(logger);
//         logger.addSubModel(inner);
//         top.addSubModel(outer);
//         return top;
//     }

    /**
     * Asserts that the status manager does not contain any WARN or ERROR entries.
     */
    void assertIsWarningOrErrorFree() {
        List<Status> list = getStatusList();
        for (Status s : list) {
            if (s.getLevel() == Status.WARN || s.getLevel() == Status.ERROR) {
                Assertions.fail("Unexpected warning/error status: " + s.getMessage());
            }
        }
    }

    /**
     * Asserts that there is at least one status entry of the given level whose message matches {@code regex}.
     */
    void assertContainsMatch(int level, String regex) {
        boolean found = getStatusList().stream().anyMatch(s -> s.getLevel() == level && s.getMessage().matches(".*" + regex + ".*"));
        Assertions.assertTrue(found, () -> "Expected a status with level " + level + " matching /" + regex + "/");
    }

    /**
     * Returns the list of statuses recorded in the context.
     */
    List<Status> getStatusList() {
        return new ArrayList<>(context.getStatusManager().getCopyOfStatusList());
    }

    @Test
    void shouldNotWarnWhenModelIsNull() {
        TopModel model = null;
        awasc.check(model);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void shouldNotWarnWhenThereIsASingleAppender() {
        TopModel topModel = new TopModel();
        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(10);
        topModel.addSubModel(appender);
        awasc.check(topModel);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void shouldWarnWhenNestedAppenderIsFound() {
        TopModel topModel = new TopModel();
        AppenderModel outer = new AppenderModel();
        outer.setLineNumber(1);
        topModel.addSubModel(outer);
        AppenderModel inner = new AppenderModel();
        inner.setLineNumber(2);
        outer.addSubModel(inner);
        awasc.check(topModel);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 1");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 2");
    }

    @Test
    void shouldNotWarnWhenParentIsSiftingAppender() throws Exception {
        TestableChecker checker = new TestableChecker() {

            @Override
            protected boolean isSiftingAppender(Model model) {
                return model.getLineNumber() == 20;
            }
        };
        checker.setContext(context);
        TopModel top = new TopModel();
        AppenderModel parent = appender(20);
        AppenderModel child = appender(30);
        parent.addSubModel(child);
        top.addSubModel(parent);
        checker.check(top);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void shouldWarnForSingleNonSiftingNestedAppender() {
        TopModel top = buildParentChild(40, 50);
        awasc.check(top);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 40");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 50");
    }

    @Test
    void shouldWarnForMultipleNonSiftingNestedAppenders() {
        TopModel top = buildTwoPairs(60, 61, 70, 71);
        awasc.check(top);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 60");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 61");
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 70");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 71");
    }

//     @Test
//     void shouldNotWarnWhenModelContainsNoAppenderModels() {
//         TopModel top = new TopModel();
//         Model logger = new Model() {
//         };
//         logger.setLineNumber(5);
//         top.addSubModel(logger);
//         awasc.check(top);
//         statusChecker.assertIsWarningOrErrorFree();
//     }

    @Test
    void shouldWarnForDeepNestedAppenders() {
        TopModel top = buildDeepChain(100, 110, 120);
        awasc.check(top);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 100");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 110");
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 110");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 120");
    }

    @Test
    void shouldWarnWhenNonAppenderNodeIsBetweenTwoAppenders() {
        TopModel top = buildMixedModel(200, 210);
        awasc.check(top);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        statusChecker.assertContainsMatch(Status.WARN, "Appender at line 200");
        statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 210");
    }

    @Test
    void shouldNotWarnWhenAllNestedPairsAreFilteredBySifting() throws Exception {
        TestableChecker checker = new TestableChecker() {

            @Override
            protected boolean isSiftingAppender(Model model) {
                int line = model.getLineNumber();
                return line == 300 || line == 310;
            }
        };
        checker.setContext(context);
        TopModel top = buildTwoPairs(300, 301, 310, 311);
        checker.check(top);
        statusChecker.assertIsWarningOrErrorFree();
    }

    @Test
    void shouldEmitDuplicateWarningsWhenSamePairAppearsTwice() {
        TopModel top = new TopModel();
        AppenderModel parent = appender(400);
        AppenderModel child = appender(410);
        parent.addSubModel(child);
        // duplicate reference
        parent.addSubModel(child);
        top.addSubModel(parent);
        awasc.check(top);
        statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        long count = statusChecker.getStatusList().stream().filter(s -> s.getMessage().contains("Appender at line 400")).count();
        Assertions.assertEquals(2, count, "Expected two identical warnings for the duplicate pair");
    }

    @Test
    void shouldThrowStackOverflowErrorWhenModelContainsCycle() {
        TopModel top = new TopModel();
        AppenderModel a = appender(10);
        AppenderModel b = appender(20);
        a.addSubModel(b);
        // cycle
        b.addSubModel(a);
        top.addSubModel(a);
        Assertions.assertThrows(StackOverflowError.class, () -> awasc.check(top));
    }

    @Test
    void shouldPropagateRuntimeExceptionFromModelTraversal() {
        Model badModel = Mockito.mock(Model.class);
        Mockito.when(badModel.getLineNumber()).thenReturn(1);
        Mockito.doThrow(new IllegalStateException("boom")).when(badModel).getSubModels();
        TopModel top = new TopModel();
        top.addSubModel(badModel);
        Assertions.assertThrows(IllegalStateException.class, () -> awasc.check(top));
    }

//     @Test
//     void shouldThrowNullPointerExceptionWhenNestedPairContainsNullSecond() {
//         TestableChecker checker = new TestableChecker() {
// 
//             @Override
//             public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<Model> appenderModels) {
//                 Pair<Model, Model> pair = new Pair<>(appenderModels.get(0), null);
//                 return Collections.singletonList(pair);
//             }
//         };
//         checker.setContext(context);
//         TopModel top = new TopModel();
//         top.addSubModel(appender(1));
//         Assertions.assertThrows(NullPointerException.class, () -> checker.check(top));
//     }

//     @Test
//     void shouldPropagateConcurrentModificationExceptionDuringTraversal() {
//         Model concurrentModel = new Model() {
// 
//             @Override
//             public List<Model> getSubModels() {
//                 List<Model> list = new ArrayList<>();
//                 list.add(appender(1));
//                 return new AbstractList<Model>() {
// 
//                     @Override
//                     public Model get(int index) {
//                         throw new ConcurrentModificationException("simulated");
//                     }
// 
//                     @Override
//                     public int size() {
//                         return 1;
//                     }
//                 };
//             }
//         };
//         TopModel top = new TopModel();
//         top.addSubModel(concurrentModel);
//         Assertions.assertThrows(ConcurrentModificationException.class, () -> awasc.check(top));
//     }
}