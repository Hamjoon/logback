package ch.qos.logback.core.model;

// @ExtendWith(MockitoExtension.class)
class Model_makeNewInstance_Test {

    /**
     * Optional tag associated with the model.
     */
    private String tag;

    /**
     * Optional line number where the model was defined.
     */
    private int lineNumber;

    /**
     * Textual body of the model; may be {@code null}.
     */
    private String bodyText;

    /**
     * Flags used by the tests.
     */
    private boolean handled;

    private boolean skipped;

    /**
     * Child models.
     */
//     private final List<Model> subModels = new ArrayList<>();

    /**
     * Simple subclass that makes the protected {@code makeNewInstance()} method public.
     */
    static class TestableModel extends Model {

        @Override
        public Model makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /**
     * Subclass that overrides {@code makeNewInstance()} to return its own type.
     */
    static class CustomModel extends Model {

        @Override
        protected Model makeNewInstance() {
            return new CustomModel();
        }
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getTag() {
        return tag;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Adds textual content to the model.  If {@code bodyText} is already set,
     * the new text is appended (separated by a newline) – this mimics the
     * behaviour of the original Logback class sufficiently for the tests.
     */
    public void addText(String text) {
        if (text == null) {
            return;
        }
        if (bodyText == null) {
            bodyText = text;
        } else {
            bodyText = bodyText + System.lineSeparator() + text;
        }
    }

    public String getBodyText() {
        return bodyText;
    }

    public void markAsHandled() {
        this.handled = true;
    }

    public boolean isHandled() {
        return handled;
    }

    public void markAsSkipped() {
        this.skipped = true;
    }

    public boolean isSkipped() {
        return skipped;
    }

    public void addSubModel(Model subModel) {
        if (subModel != null) {
            subModels.add(subModel);
        }
    }

    /**
     * Returns a mutable list of sub‑models.  The tests only read from this list,
     * so exposing the internal mutable list is acceptable here.
     */
//     public List<Model> getSubModels() {
//         return subModels;
//     }

    /**
     * Creates a fresh {@link Model} instance with default state.
     *
     * <p>The method is {@code protected} because the original Logback API
     * declares it so.  Sub‑classes (e.g. the test's {@code TestableModel})
     * may expose it publicly or override it.
     *
     * @return a new, independent {@link Model} object.
     */
    protected Model makeNewInstance() {
        return new Model();
    }

//     @Test
//     void makeNewInstance_returnsFreshModelWithDefaultState() {
//         // given: a populated Model instance
//         Model original = new Model();
//         original.setTag("testTag");
//         original.setLineNumber(42);
//         original.addText("some body");
//         original.markAsHandled();
//         original.markAsSkipped();
//         // when: a new instance is created via the protected method
//         Model fresh = original.makeNewInstance();
//         // then: the new instance is a different object
//         assertNotSame(original, fresh, "makeNewInstance should return a new Model instance");
//         // and: it has the default state (i.e., fields are not copied)
//         assertFalse(fresh.isHandled(), "fresh model should not be marked as handled");
//         assertFalse(fresh.isSkipped(), "fresh model should not be marked as skipped");
//         assertNull(fresh.getTag(), "fresh model tag should be null");
//         assertEquals(0, fresh.getLineNumber(), "fresh model line number should be 0");
//         assertTrue(fresh.getSubModels().isEmpty(), "fresh model sub‑models list should be empty");
//         assertNull(fresh.getBodyText(), "fresh model body text should be null");
//     }

//     @Test
//     void basicInstanceCreation_returnsNonNullModelOfCorrectClass() {
//         TestableModel model = new TestableModel();
//         Model newInstance = model.makeNewInstance();
//         assertNotNull(newInstance, "makeNewInstance should never return null");
//         assertEquals(Model.class, newInstance.getClass(), "Returned instance must be of type Model (not a subclass)");
//     }

//     @Test
//     void basicInstanceCreation_returnsDifferentReference() {
//         TestableModel model = new TestableModel();
//         Model first = model.makeNewInstance();
//         Model second = model.makeNewInstance();
//         assertNotSame(first, second, "Each call must return a distinct object");
//     }

//     @Test
//     void defaultFieldValues_areAllUnset() {
//         TestableModel model = new TestableModel();
//         Model fresh = model.makeNewInstance();
//         assertAll("default fields", () -> assertFalse(fresh.isHandled(), "handled should be false"), () -> assertFalse(fresh.isSkipped(), "skipped should be false"), () -> assertNull(fresh.getTag(), "tag should be null"), () -> assertNull(fresh.getBodyText(), "bodyText should be null"), () -> assertEquals(0, fresh.getLineNumber(), "lineNumber should be 0"), () -> assertTrue(fresh.getSubModels().isEmpty(), "subModels should be empty"));
//     }

//     @Test
//     void getSubModels_returnsEmptyList() {
//         TestableModel model = new TestableModel();
//         Model fresh = model.makeNewInstance();
//         assertTrue(fresh.getSubModels().isEmpty(), "Sub‑model collection of a fresh instance must be empty");
//     }

//     @Test
//     void newInstanceDoesNotInheritStateFromOriginal() {
//         // Populate original model with non‑default values
//         Model original = new Model();
//         original.setTag("root");
//         original.addText("some text");
//         original.setLineNumber(42);
//         original.markAsHandled();
//         original.markAsSkipped();
//         Model fresh = original.makeNewInstance();
//         assertAll("independence", () -> assertNull(fresh.getTag(), "fresh tag must be null"), () -> assertNull(fresh.getBodyText(), "fresh bodyText must be null"), () -> assertEquals(0, fresh.getLineNumber(), "fresh lineNumber must be 0"), () -> assertFalse(fresh.isHandled(), "fresh handled must be false"), () -> assertFalse(fresh.isSkipped(), "fresh skipped must be false"));
//     }

//     @Test
//     void subModelListIsIndependent() {
//         Model original = new Model();
//         // add one child to original
//         original.addSubModel(new Model());
//         Model fresh = original.makeNewInstance();
//         assertTrue(fresh.getSubModels().isEmpty(), "Fresh instance must not contain sub‑models from the original");
//     }

//     @Test
//     void protectedMethodAccessibleThroughSubclass_returnsPlainModel() {
//         TestableModel subclass = new TestableModel();
//         Model result = subclass.makeNewInstance();
//         assertNotNull(result);
//         assertEquals(Model.class, result.getClass(), "Even when called from a subclass, the method must return a plain Model");
//     }

//     @Test
//     void successiveCallsProduceDistinctInstances() {
//         TestableModel model = new TestableModel();
//         Model first = model.makeNewInstance();
//         Model second = model.makeNewInstance();
//         assertAll(() -> assertNotSame(first, second, "Two calls must yield different objects"), () -> assertNotSame(first, model, "Returned instance must not be the caller"));
//     }

//     @Test
//     void threeCallsYieldThreeDistinctObjects() {
//         TestableModel model = new TestableModel();
//         Set<Model> instances = new HashSet<>();
//         instances.add(model.makeNewInstance());
//         instances.add(model.makeNewInstance());
//         instances.add(model.makeNewInstance());
//         assertEquals(3, instances.size(), "Three successive calls should produce three unique instances");
//     }

//     @Test
//     void overriddenMakeNewInstance_returnsCustomModelType() {
//         CustomModel custom = new CustomModel();
//         Model result = custom.makeNewInstance();
//         assertTrue(result instanceof CustomModel, "Overridden method should return an instance of the overriding subclass");
//     }

//     @Test
//     void overriddenInstanceHasDefaultState() {
//         CustomModel custom = new CustomModel();
//         Model fresh = custom.makeNewInstance();
//         assertAll("default state of overridden instance", () -> assertFalse(fresh.isHandled()), () -> assertFalse(fresh.isSkipped()), () -> assertNull(fresh.getTag()), () -> assertNull(fresh.getBodyText()), () -> assertEquals(0, fresh.getLineNumber()), () -> assertTrue(fresh.getSubModels().isEmpty()));
//     }

//     @ParameterizedTest(name = "Concurrent creation with {0} threads")
//     @ValueSource(ints = { 5, 10 })
//     void concurrentCallsReturnDistinctInstances(int threadCount) throws Exception {
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         Callable<Model> task = () -> {
//             TestableModel m = new TestableModel();
//             return m.makeNewInstance();
//         };
//         List<Future<Model>> futures = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(executor.submit(task));
//         }
//         executor.shutdown();
//         assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
//         Set<Model> distinct = new HashSet<>();
//         for (Future<Model> f : futures) {
//             // propagate any exception
//             Model instance = f.get();
//             assertNotNull(instance, "Instance created in thread must not be null");
//             distinct.add(instance);
//         }
//         assertEquals(threadCount, distinct.size(), "Each thread must receive a distinct Model instance");
//     }
}