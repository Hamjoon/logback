package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getTopModel_Test {

    @Mock
    Context // mocked dependency required by the MIC constructor
    mockContext;

    // instance under test
    private ModelInterpretationContext mic;

    /* -------------------------------------------------------------
     *  Helper – a tiny concrete Model implementation used in tests.
     * ------------------------------------------------------------- */
    private static class DummyModel extends Model {

        private String name;

        DummyModel(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        void setName(String name) {
            this.name = name;
        }

        /* -----------------------------------------------------------------
         *  The real {@code Model} class in Logback is abstract.  To keep this
         *  test independent of its internal API we provide no‑op implementations
         *  for the abstract members.  If additional abstract methods are added
         *  in the future they can be safely stubbed out here.
         * ----------------------------------------------------------------- */
        public void addChild(Model child) {
            // no‑op for test purposes
        }

        public List<Model> getChildren() {
            return Collections.emptyList();
        }

        public Model getParent() {
            return null;
        }

        public void setParent(Model parent) {
            // no‑op for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        // 1. freshly created MIC – topModel is null
        Arguments case1 = Arguments.of("When a new ModelInterpretationContext is created, getTopModel() returns null", null, null, (Consumer<Model>) result -> assertNull(result, "Expected null because no top model has been set"));
        // 2. set a real DummyModel and retrieve it
        DummyModel dummyFirst = new DummyModel("first");
        Arguments case2 = Arguments.of("After setTopModel(DummyModel('first')), getTopModel() returns the same instance", dummyFirst, null, (Consumer<Model>) result -> assertSame(dummyFirst, result, "Expected the exact DummyModel instance that was set"));
        // 3. set a Mockito mock Model and retrieve it
        Model mockModel = mock(Model.class);
        Arguments case3 = Arguments.of("After setTopModel(mock(Model)), getTopModel() returns the same mock instance", mockModel, null, (Consumer<Model>) result -> assertSame(mockModel, result, "Expected the same mock reference"));
        // 4. set top model, then perform unrelated stack operations
        DummyModel dummySecond = new DummyModel("second");
        Consumer<ModelInterpretationContext> stackOps = mic -> {
            mic.pushObject(new Object());
            mic.pushModel(new DummyModel("temp"));
            mic.popModel();
            mic.popObject();
        };
        Arguments case4 = Arguments.of("After setting topModel and performing unrelated stack ops, getTopModel() still returns the original model", dummySecond, stackOps, (Consumer<Model>) result -> assertSame(dummySecond, result, "Top model must remain unchanged after stack manipulation"));
        return Stream.of(case1, case2, case3, case4);
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // 1. reset topModel to null after having set a non‑null model
        DummyModel alpha = new DummyModel("alpha");
        Consumer<ModelInterpretationContext> setup1 = mic -> {
            mic.setTopModel(alpha);
            // explicit reset
            mic.setTopModel(null);
        };
        Arguments e1 = Arguments.of("Resetting a previously set topModel to null makes getTopModel() return null", setup1, null, (Consumer<Model>) result -> assertNull(result, "Expected null after explicit reset"));
        // 2. overwrite topModel by calling setTopModel twice
        DummyModel first = new DummyModel("first");
        DummyModel second = new DummyModel("second");
        Consumer<ModelInterpretationContext> setup2 = mic -> {
            mic.setTopModel(first);
            // overwrite
            mic.setTopModel(second);
        };
        Arguments e2 = Arguments.of("Calling setTopModel() twice overwrites the previous value; the second model is returned", setup2, null, (Consumer<Model>) result -> assertSame(second, result, "Expected the most recently set model"));
        // 3. idempotent getTopModel() – two successive calls return the same reference
        DummyModel mutable = new DummyModel("mutable");
        Consumer<ModelInterpretationContext> setup3 = mic -> mic.setTopModel(mutable);
        Consumer<ModelInterpretationContext> extraOps3 = mic -> {
            // invoke getTopModel() twice; the second call is the one we assert on
            // first call – ignored
            mic.getTopModel();
        };
        Arguments e3 = Arguments.of("Repeated invocations of getTopModel() without state changes return the identical reference", setup3, extraOps3, (Consumer<Model>) result -> assertSame(mutable, result, "Both calls must return the same instance"));
        // 4. mutate the model after it has been set as topModel
        DummyModel mutableModel = new DummyModel("mutable");
        Consumer<ModelInterpretationContext> setup4 = mic -> mic.setTopModel(mutableModel);
        Consumer<ModelInterpretationContext> extraOps4 = mic -> mutableModel.setName("changed");
        Arguments e4 = Arguments.of("Mutating the model after setTopModel() is observable via getTopModel()", setup4, extraOps4, (Consumer<Model>) result -> {
            assertSame(mutableModel, result, "Reference must be unchanged");
            assertEquals("changed", ((DummyModel) result).getName(), "The name change should be visible");
        });
        // 5. manipulate modelStack while topModel is a mock – topModel must stay unchanged
        Model mockTop = mock(Model.class);
        Consumer<ModelInterpretationContext> setup5 = mic -> mic.setTopModel(mockTop);
        Consumer<ModelInterpretationContext> extraOps5 = mic -> {
            mic.pushModel(new DummyModel("temp"));
            mic.popModel();
        };
        Arguments e5 = Arguments.of("Even when modelStack is pushed/popped, the topModel mock reference remains unchanged", setup5, extraOps5, (Consumer<Model>) result -> assertSame(mockTop, result, "Top model mock must stay the same"));
        return Stream.of(e1, e2, e3, e4, e5);
    }

    @Test
    void getTopModel_returnsNull_whenNotSet() {
        // The MIC is freshly created; topModel should be null.
        assertNull(mic.getTopModel(), "Expected getTopModel() to return null before any value is set");
    }

    @Test
    void setTopModel_thenGetTopModel_returnsSameInstance() {
        // Arrange
        Model mockModel = mock(Model.class);
        // Act
        mic.setTopModel(mockModel);
        Model retrieved = mic.getTopModel();
        // Assert
        assertSame(mockModel, retrieved, "getTopModel() should return the exact instance supplied to setTopModel()");
    }

    @Test
    void copyConstructor_doesNotCopyTopModel() {
        // Arrange: original MIC with a top model set
        Model originalModel = mock(Model.class);
        ModelInterpretationContext original = new ModelInterpretationContext(mockContext);
        original.setTopModel(originalModel);
        // Act: create a new MIC via the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // Assert: the copy's topModel must be null (copy‑constructor does not copy it)
        assertNull(copy.getTopModel(), "Copy constructor should not copy the topModel field; expected null");
    }

    /* -------------------------------------------------------------
     *  Basic behaviour group (as described in the JSON “basic behavior”)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("basicBehaviorProvider")
    void getTopModel_basicBehavior(String description, Model modelToSet, Consumer<ModelInterpretationContext> extraOps, Consumer<Model> verification) {
        // Arrange – set the top model (may be null)
        mic.setTopModel(modelToSet);
        // Perform any unrelated stack operations if required
        if (extraOps != null) {
            extraOps.accept(mic);
        }
        // Act
        Model result = mic.getTopModel();
        // Assert
        verification.accept(result);
    }

    /* -------------------------------------------------------------
     *  Edge‑case group (as described in the JSON “edge cases”)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("edgeCaseProvider")
    void getTopModel_edgeCases(String description, Consumer<ModelInterpretationContext> setup, Consumer<ModelInterpretationContext> extraOps, Consumer<Model> verification) {
        // Arrange – perform the scenario‑specific setup
        if (setup != null) {
            setup.accept(mic);
        }
        // Perform any extra operations (e.g., additional stack work)
        if (extraOps != null) {
            extraOps.accept(mic);
        }
        // Act
        Model result = mic.getTopModel();
        // Assert
        verification.accept(result);
    }
}
