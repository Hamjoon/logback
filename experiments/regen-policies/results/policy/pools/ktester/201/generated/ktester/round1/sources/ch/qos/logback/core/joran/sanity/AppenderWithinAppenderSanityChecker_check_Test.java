import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.sanity.Pair;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
// class AppenderWithinAppenderSanityChecker_check_Test implements Model {

    /* --------------------------------------------------------------------- */
    private Context context;

//     private AppenderWithinAppenderSanityChecker awasc;

    private StatusChecker statusChecker;

    private int lineNumber;

    private List<Model> subModels = new ArrayList<>();

    /**
     * Minimal stub for {@link StatusChecker} used in the tests.
     */
    class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        void assertIsWarningOrErrorFree() {
            context.getStatusManager().getCopyOfStatusList().forEach(s -> {
                if (s.getLevel() >= Status.WARN) {
                    throw new AssertionError("Expected no WARN/ERROR status but found: " + s.getMessage());
                }
            });
        }

//         void assertContainsMatch(Status level, String fragment) {
//             boolean found = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == level && s.getMessage() != null && s.getMessage().contains(fragment));
//             if (!found) {
//                 throw new AssertionError("Expected a status with level " + level + " containing \"" + fragment + "\"");
//             }
//         }

//         void assertDoesNotContainMatch(Status level, String fragment) {
//             boolean found = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == level && s.getMessage() != null && s.getMessage().contains(fragment));
//             if (found) {
//                 throw new AssertionError("Did not expect a status with level " + level + " containing \"" + fragment + "\"");
//             }
//         }
    }

    /**
     * Helper subclass that forces {@code isSiftingAppender} to return {@code true}
     * for every model, thereby filtering out all nested pairs.
     */
//     private static class AllSiftingChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         protected boolean isSiftingAppender(Model model) {
//             // treat every appender as sifting
//             return true;
//         }
    }

    /**
     * Subclass that treats only the appender on line 41 as sifting.
     */
//     private static class MixedSiftingChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         protected boolean isSiftingAppender(Model model) {
//             if (model == null) {
//                 return false;
//             }
//             try {
//                 Field lineField = Model.class.getDeclaredField("lineNumber");
//                 lineField.setAccessible(true);
//                 int line = (int) lineField.get(model);
//                 // only the first pair is considered sifting
//                 return line == 41;
//             } catch (Exception e) {
//                 return false;
//             }
//         }
    }

    /**
     * Subclass that forces {@code deepFindNestedSubModelsOfType} to return {@code null}.
     */
//     private static class NullNestedFinderChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
//             // simulate unexpected null return
//             return null;
//         }
    }

    /**
     * Subclass that returns a list containing a {@code Pair} with a null parent.
     */
//     private static class NullParentPairChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
//             AppenderModel child = new AppenderModel();
//             child.setLineNumber(99);
//             return Collections.singletonList(new Pair<>(null, child));
//         }
    }

    /**
     * Subclass that returns a list containing a {@code Pair} with a null child.
     */
//     private static class NullChildPairChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
//             AppenderModel parent = new AppenderModel();
//             parent.setLineNumber(77);
//             return Collections.singletonList(new Pair<>(parent, null));
//         }
    }

    /**
     * Subclass that makes {@code isSiftingAppender} throw a {@code RuntimeException}.
     */
//     private static class ThrowingSiftingChecker extends AppenderWithinAppenderSanityChecker {

//         @Override
//         protected boolean isSiftingAppender(Model model) {
//             throw new RuntimeException("forced exception");
//         }
    }

    /**
     * Helper subclass that forces {@code isSiftingAppender} to return {@code true}
     * for every model, thereby filtering out all nested pairs.
     */
//     private static class AllSiftingChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        protected boolean isSiftingAppender(Model model) {
            // treat every appender as sifting
            return true;
        }
    }

    /**
     * Subclass that treats only the appender on line 41 as sifting.
     */
//     private static class MixedSiftingChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        protected boolean isSiftingAppender(Model model) {
            if (model == null) {
                return false;
            }
            try {
                Field lineField = Model.class.getDeclaredField("lineNumber");
                lineField.setAccessible(true);
                int line = (int) lineField.get(model);
                // only the first pair is considered sifting
                return line == 41;
            } catch (Exception e) {
                return false;
            }
        }
    }

    /**
     * Subclass that forces {@code deepFindNestedSubModelsOfType} to return {@code null}.
     */
//     private static class NullNestedFinderChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
            // simulate unexpected null return
            return null;
        }
    }

    /**
     * Subclass that returns a list containing a {@code Pair} with a null parent.
     */
//     private static class NullParentPairChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
            AppenderModel child = new AppenderModel();
            child.setLineNumber(99);
            return Collections.singletonList(new Pair<>(null, child));
        }
    }

    /**
     * Subclass that returns a list containing a {@code Pair} with a null child.
     */
//     private static class NullChildPairChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        public List<Pair<Model, Model>> deepFindNestedSubModelsOfType(Class<? extends Model> type, List<? extends Model> models) {
            AppenderModel parent = new AppenderModel();
            parent.setLineNumber(77);
            return Collections.singletonList(new Pair<>(parent, null));
        }
    }

    /**
     * Subclass that makes {@code isSiftingAppender} throw a {@code RuntimeException}.
     */
//     private static class ThrowingSiftingChecker extends AppenderWithinAppenderSanityChecker {

        @Override
        protected boolean isSiftingAppender(Model model) {
            throw new RuntimeException("forced exception");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
//         awasc = new AppenderWithinAppenderSanityChecker();
        awasc.setContext(context);
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        context.getStatusManager().clear();
        context = null;
        awasc = null;
        statusChecker = null;
    }

    @Test
    void whenModelIsNull_thenNoWarnings() {
        awasc.check(null);
        statusChecker.assertIsWarningOrErrorFree();
    }

//     @Test
//     void whenSingleAppender_thenNoWarnings() {
//         TopModel topModel = new TopModel();
//         AppenderModel appender = new AppenderModel();
//         appender.setLineNumber(10);
//         topModel.addSubModel(appender);
//         awasc.check(topModel);
//         statusChecker.assertIsWarningOrErrorFree();
//     }

//     @Test
//     void whenNestedAppender_thenWarningIsEmitted() {
//         TopModel topModel = new TopModel();
//         AppenderModel outer = new AppenderModel();
//         outer.setLineNumber(1);
//         topModel.addSubModel(outer);
//         AppenderModel inner = new AppenderModel();
//         inner.setLineNumber(2);
//         outer.addSubModel(inner);
//         awasc.check(topModel);
//         statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
//         statusChecker.assertContainsMatch(Status.WARN, "Appender at line 1");
//         statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 2");
//     }

//     @Test
//     void whenModelHasNoAppender_thenNoWarnings() {
//         TopModel topModel = new TopModel();
//         awasc.check(topModel);
//         statusChecker.assertIsWarningOrErrorFree();
//     }

//     @Test
//     void whenNoNestedAppenders_thenNoWarnings() {
//         TopModel root = new TopModel();
//         root.setLineNumber(10);
//         awasc.check(root);
//         statusChecker.assertIsWarningOrErrorFree();
//     }

//     @Test
//     void whenAllNestedAppendersAreSifting_thenNoWarnings() {
//         TopModel root = new TopModel();
//         AppenderModel outer = new AppenderModel();
//         outer.setLineNumber(21);
//         AppenderModel inner = new AppenderModel();
//         inner.setLineNumber(22);
//         outer.addSubModel(inner);
//         root.addSubModel(outer);
//         AllSiftingChecker checker = new AllSiftingChecker();
//         checker.setContext(context);
//         checker.check(root);
//         statusChecker.assertIsWarningOrErrorFree();
//     }

//     @Test
//     void whenNestedAppenderIsNonSifting_thenWarningsAreEmitted() {
//         TopModel root = new TopModel();
//         AppenderModel parent = new AppenderModel();
//         parent.setLineNumber(31);
//         AppenderModel child = new AppenderModel();
//         child.setLineNumber(32);
//         parent.addSubModel(child);
//         root.addSubModel(parent);
//         awasc.check(root);
//         statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
//         statusChecker.assertContainsMatch(Status.WARN, "Appender at line 31");
//         statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 32");
//     }

//     @Test
//     void whenMixedNestedAppenders_someSifting_someNonSifting_thenOnlyNonSiftingWarnings() {
//         TopModel root = new TopModel();
//         AppenderModel parent1 = new AppenderModel();
//         parent1.setLineNumber(41);
//         AppenderModel child1 = new AppenderModel();
//         child1.setLineNumber(42);
//         parent1.addSubModel(child1);
//         AppenderModel parent2 = new AppenderModel();
//         parent2.setLineNumber(43);
//         AppenderModel child2 = new AppenderModel();
//         child2.setLineNumber(44);
//         parent2.addSubModel(child2);
//         root.addSubModel(parent1);
//         root.addSubModel(parent2);
//         MixedSiftingChecker checker = new MixedSiftingChecker();
//         checker.setContext(context);
//         checker.check(root);
//         statusChecker.assertContainsMatch(Status.WARN, AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
//         statusChecker.assertContainsMatch(Status.WARN, "Appender at line 43");
//         statusChecker.assertContainsMatch(Status.WARN, "nested appender at line 44");
//         statusChecker.assertDoesNotContainMatch(Status.WARN, "Appender at line 41");
//     }

//     @Test
//     void whenDeepFindNestedReturnsNull_thenNullPointerException() {
//         TopModel root = new TopModel();
//         NullNestedFinderChecker checker = new NullNestedFinderChecker();
//         checker.setContext(context);
//         assertThrows(NullPointerException.class, () -> checker.check(root));
//     }

//     @Test
//     void whenNestedPairHasNullParent_thenNullPointerException() {
//         TopModel root = new TopModel();
//         NullParentPairChecker checker = new NullParentPairChecker();
//         checker.setContext(context);
//         assertThrows(NullPointerException.class, () -> checker.check(root));
//     }

//     @Test
//     void whenNestedPairHasNullChild_thenNullPointerException() {
//         TopModel root = new TopModel();
//         NullChildPairChecker checker = new NullChildPairChecker();
//         checker.setContext(context);
//         assertThrows(NullPointerException.class, () -> checker.check(root));
//     }

//     @Test
//     void whenIsSiftingAppenderThrowsRuntimeException_thenExceptionPropagates() {
//         TopModel root = new TopModel();
//         AppenderModel parent = new AppenderModel();
//         parent.setLineNumber(55);
//         AppenderModel child = new AppenderModel();
//         child.setLineNumber(56);
//         parent.addSubModel(child);
//         root.addSubModel(parent);
//         ThrowingSiftingChecker checker = new ThrowingSiftingChecker();
//         checker.setContext(context);
//         assertThrows(RuntimeException.class, () -> checker.check(root));
//     }

    /**
     * Test that a {@code Model} with a {@code null} children list causes a
     * {@code NullPointerException} during traversal.
     */
//     @Test
//     void whenModelHasNullChildrenList_thenNullPointerException() throws Exception {
//         TopModel root = new TopModel();
//         root.setLineNumber(10);
//         Field subModelsField = TopModel.class.getDeclaredField("subModels");
//         subModelsField.setAccessible(true);
//         subModelsField.set(root, null);
//         assertThrows(NullPointerException.class, () -> awasc.check(root));
//     }

//     @Override
//     public void setLineNumber(int lineNumber) {
//         this.lineNumber = lineNumber;
//     }

//     @Override
//     public int getLineNumber() {
//         return lineNumber;
//     }

//     @Override
//     public void addSubModel(Model subModel) {
//         subModels.add(subModel);
//     }

//     @Override
//     public List<Model> getSubModels() {
//         return subModels;
//     }
}