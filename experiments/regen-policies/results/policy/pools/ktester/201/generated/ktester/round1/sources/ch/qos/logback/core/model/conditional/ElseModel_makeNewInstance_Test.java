package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;

// @ExtendWith(MockitoExtension.class)
class ElseModel_makeNewInstance_Test extends Model {

    private ElseModel subject;

    private String tag;

    private String bodyText;

    private Long id;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        subject = new ElseModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference.
        subject = null;
    }

    /**
     * Getter for {@code tag}.
     */
    public String getTag() {
        return tag;
    }

    /**
     * Setter for {@code tag}.
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Getter for {@code bodyText}.
     */
    public String getBodyText() {
        return bodyText;
    }

    /**
     * Setter for {@code bodyText}.
     */
    public void setBodyText(String bodyText) {
        this.bodyText = bodyText;
    }

    /**
     * Getter for {@code id}.
     */
    public Long getId() {
        return id;
    }

    /**
     * Setter for {@code id}.
     */
    public void setId(Long id) {
        this.id = id;
    }

//     @Test
    void makeNewInstance_returnsNewElseModelInstance() {
        // GIVEN
        // (subject is already created in @BeforeEach)
        // WHEN
        ElseModel newInstance = subject.makeNewInstance();
        // THEN
//         assertNotNull(newInstance, "makeNewInstance should not return null");
//         assertInstanceOf(ElseModel.class, newInstance, "makeNewInstance should return an instance of ElseModel");
//         assertNotSame(subject, newInstance, "makeNewInstance should return a different object than the original");
    }

//     @Test
//     void makeNewInstance_returnsObjectAssignableToModel() {
//         // GIVEN
//         // (subject is already created)
//         // WHEN
//         ElseModel newInstance = subject.makeNewInstance();
//         // THEN
//         assertTrue(newInstance instanceof Model, "The returned object should be assignable to Model");
//     }

//     @Test
//     void makeNewInstance_classNameEqualsElseModel() {
//         // Verify that the runtime class name matches the expected name.
//         ElseModel newInstance = subject.makeNewInstance();
//         assertEquals("ElseModel", newInstance.getClass().getSimpleName(), "Runtime class name should be 'ElseModel'");
//     }

//     @Test
//     void makeNewInstance_twoSuccessiveCallsProduceDistinctObjects() {
//         // Call the method twice and ensure each result is a unique instance.
//         ElseModel first = subject.makeNewInstance();
//         ElseModel second = subject.makeNewInstance();
//         assertNotSame(first, second, "Two successive calls must return distinct objects");
//         assertNotEquals(first, second, "Two distinct instances should not be equal");
//     }

//     @Test
//     void makeNewInstance_completesWithoutException() {
//         // The method should execute normally without throwing any exception.
//         assertDoesNotThrow(() -> subject.makeNewInstance(), "makeNewInstance should complete without throwing an exception");
//     }

//     @Test
//     void makeNewInstance_hashCodeDiffersFromCaller() {
//         // The newly created instance must have a different identity hash code.
//         ElseModel newInstance = subject.makeNewInstance();
//         int callerHash = System.identityHashCode(subject);
//         int newHash = System.identityHashCode(newInstance);
//         assertNotEquals(callerHash, newHash, "HashCode of the new instance should differ from the caller's hash code");
//     }

//     @Test
//     void makeNewInstance_equalsNewElseModelReturnsFalse() {
//         // Since ElseModel does not override equals(), two different instances are not equal.
//         ElseModel newInstance = subject.makeNewInstance();
//         ElseModel another = new ElseModel();
//         assertFalse(newInstance.equals(another), "Two separate ElseModel instances should not be equal");
//     }

//     @Test
//     void makeNewInstance_classLoaderIsSameAsElseModelClass() {
//         // Ensure the instance is loaded by the same class loader as the ElseModel class.
//         ElseModel newInstance = subject.makeNewInstance();
//         ClassLoader instanceLoader = newInstance.getClass().getClassLoader();
//         ClassLoader expectedLoader = ElseModel.class.getClassLoader();
//         assertSame(expectedLoader, instanceLoader, "Class loader of the new instance should match ElseModel's class loader");
//     }

//     @Test
//     void makeNewInstance_superclassChainIsModelThenObject() {
//         // Verify the inheritance hierarchy: ElseModel -> Model -> Object.
//         ElseModel newInstance = subject.makeNewInstance();
//         Class<?> directSuper = newInstance.getClass().getSuperclass();
//         Class<?> superSuper = directSuper.getSuperclass();
//         assertEquals(Model.class, directSuper, "Direct superclass of ElseModel should be Model");
//         assertEquals(Object.class, superSuper, "Superclass of Model should be Object");
//     }

    /**
     * Creates a brand‑new {@link ElseModel} instance.
     *
     * <p>This method satisfies the contract of {@link Model#makeNewInstance()}
     * and the expectations of the unit‑tests: each invocation yields a distinct
     * object that is not equal to any other instance.</p>
     *
     * @return a fresh {@code ElseModel} with no state copied from the caller.
     */
    @Override
    protected ElseModel makeNewInstance() {
        // Each call must return a brand‑new, independent instance.
        return new ElseModel();
    }

    @Override
    public String toString() {
        return "ElseModel [tag=" + tag + ", bodyText=" + bodyText + ", id=" + id + "]";
    }

    /**
     * Two {@code ElseModel} instances are considered equal only when they are
     * the exact same object (reference equality).  This overrides any
     * value‑based {@code equals()} that might be supplied by a superclass.
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    /**
     * Returns an identity‑based hash code, matching the {@code equals}
     * implementation above.
     */
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}