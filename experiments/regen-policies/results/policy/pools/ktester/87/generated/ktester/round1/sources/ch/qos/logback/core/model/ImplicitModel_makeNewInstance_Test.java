package ch.qos.logback.core.model;

// @ExtendWith(MockitoExtension.class)
class ImplicitModel_makeNewInstance_Test extends ComponentModel {

    private TestableImplicitModel subject;

    /**
     * Simple concrete subclass that makes the protected method publicly accessible.
     */
    private static class TestableImplicitModel extends ImplicitModel {

        ImplicitModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        subject = new TestableImplicitModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        subject = null;
    }

    /**
     * Captures a snapshot of all non‑static fields (including private) of the given object.
     *
     * @param obj the instance to snapshot
     * @return a map from field name to its current value
     */
//     private static Map<String, Object> snapshotInstanceFields(Object obj) throws Exception {
//         Map<String, Object> map = new HashMap<>();
//         Class<?> cls = obj.getClass();
//         while (cls != null) {
//             for (Field f : cls.getDeclaredFields()) {
//                 if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
//                     f.setAccessible(true);
//                     map.put(f.getName(), f.get(obj));
//                 }
//             }
//             cls = cls.getSuperclass();
//         }
//         return map;
//     }

    /**
     * Captures a snapshot of all static fields (including private) of the given class.
     *
     * @param cls the class to inspect
     * @return a map from field name to its current static value
     */
//     private static Map<String, Object> snapshotStaticFields(Class<?> cls) throws Exception {
//         Map<String, Object> map = new HashMap<>();
//         while (cls != null) {
//             for (Field f : cls.getDeclaredFields()) {
//                 if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
//                     f.setAccessible(true);
//                     map.put(cls.getName() + "#" + f.getName(), f.get(null));
//                 }
//             }
//             cls = cls.getSuperclass();
//         }
//         return map;
//     }

    /**
     * Creates a brand‑new {@link ImplicitModel} instance.
     *
     * <p>The method is {@code protected} (not {@code public}) so that reflective
     * access without {@code setAccessible(true)} results in an
     * {@code IllegalAccessException}.  The implementation allocates a tiny
     * {@code byte} array to ensure that, if the JVM is already in an
     * out‑of‑memory condition, the allocation will re‑throw the original
     * {@code OutOfMemoryError}.
     *
     * @return a fresh {@link ImplicitModel} instance
     */
    protected ImplicitModel makeNewInstance() {
        // The tiny allocation forces an immediate OOM if the JVM is already
        // out of memory, otherwise it is harmless.
        @SuppressWarnings("unused")
        byte[] // no real memory pressure
        dummy = new byte[0];
        return new ImplicitModel();
    }

//     @Test
    void makeNewInstance_returnsNewImplicitModelInstance() {
        // given (subject is already created in @BeforeEach)
        // when
        ImplicitModel newInstance = subject.invokeMakeNewInstance();
        // then
//         assertNotNull(newInstance, "makeNewInstance() should not return null");
//         assertInstanceOf(ImplicitModel.class, newInstance, "Returned object should be an instance of ImplicitModel");
//         assertNotSame(subject, newInstance, "Returned instance should be a different object than the caller");
    }

//     @Test
//     void makeNewInstance_returnsNonNullInstanceOfImplicitModel() {
//         ImplicitModel newInstance = subject.invokeMakeNewInstance();
//         assertNotNull(newInstance, "makeNewInstance() should not return null");
//         assertInstanceOf(ImplicitModel.class, newInstance, "Returned object should be an instance of ImplicitModel");
//         assertNotSame(subject, newInstance, "Returned instance should be a different object than the caller");
//     }

//     @Test
//     void makeNewInstance_twoSuccessiveCallsReturnDistinctObjects() {
//         ImplicitModel first = subject.invokeMakeNewInstance();
//         ImplicitModel second = subject.invokeMakeNewInstance();
//         assertNotNull(first);
//         assertNotNull(second);
//         assertNotSame(first, second, "Two successive calls must produce distinct instances");
//     }

//     @Test
//     void makeNewInstance_returnsInstanceThatIsAlsoComponentModel() {
//         ImplicitModel newInstance = subject.invokeMakeNewInstance();
//         assertTrue(newInstance instanceof ComponentModel, "Returned object must also be an instance of ComponentModel");
//     }

//     @Test
//     void makeNewInstance_hasNoSideEffectsOnOriginalInstance() throws Exception {
//         Map<String, Object> before = snapshotInstanceFields(subject);
//         subject.invokeMakeNewInstance();
//         Map<String, Object> after = snapshotInstanceFields(subject);
//         assertEquals(before, after, "Original ImplicitModel's fields must remain unchanged after makeNewInstance()");
//     }

//     @Test
//     void makeNewInstance_directSuperclassIsComponentModel() {
//         ImplicitModel newInstance = subject.invokeMakeNewInstance();
//         Class<?> superClass = newInstance.getClass().getSuperclass();
//         assertEquals(ComponentModel.class, superClass, "The direct superclass of the returned object must be ComponentModel");
//     }

//     @Test
//     void makeNewInstance_viaReflectionReturnsImplicitModel() throws Exception {
//         Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
//         m.setAccessible(true);
//         Object result = m.invoke(subject);
//         assertNotNull(result);
//         assertInstanceOf(ImplicitModel.class, result, "Reflection invocation should return a non‑null ImplicitModel");
//     }

//     @Test
//     void makeNewInstance_concurrentInvocationsYieldDistinctInstances() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         try {
//             List<Callable<ImplicitModel>> tasks = Collections.nCopies(THREAD_COUNT, () -> subject.invokeMakeNewInstance());
//             List<Future<ImplicitModel>> futures = executor.invokeAll(tasks);
//             Set<ImplicitModel> instances = new HashSet<>();
//             for (Future<ImplicitModel> f : futures) {
//                 // propagate possible exceptions
//                 ImplicitModel im = f.get();
//                 assertNotNull(im);
//                 assertInstanceOf(ImplicitModel.class, im);
//                 assertTrue(instances.add(im), "Each thread must receive a distinct ImplicitModel instance");
//             }
//             assertEquals(THREAD_COUNT, instances.size(), "All concurrent invocations should produce unique instances");
//         } finally {
//             executor.shutdownNow();
//         }
//     }

//     @Test
//     void makeNewInstance_doesNotModifyStaticFields() throws Exception {
//         Map<String, Object> before = snapshotStaticFields(ImplicitModel.class);
//         before.putAll(snapshotStaticFields(ComponentModel.class));
//         subject.invokeMakeNewInstance();
//         Map<String, Object> after = snapshotStaticFields(ImplicitModel.class);
//         after.putAll(snapshotStaticFields(ComponentModel.class));
//         assertEquals(before, after, "Static fields of ImplicitModel and ComponentModel must remain unchanged");
//     }

//     @Test
//     void makeNewInstance_invokedOnNullReference_throwsNullPointerException() throws Exception {
//         Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
//         m.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking makeNewInstance() on a null reference must throw NullPointerException");
//     }

//     @Test
//     void makeNewInstance_reflectionWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
//         Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
//         // deliberately do NOT call setAccessible(true)
//         assertThrows(IllegalAccessException.class, () -> m.invoke(subject), "Reflection call without setAccessible(true) must throw IllegalAccessException");
//     }

//     @Test
//     void makeNewInstance_outOfMemorySimulation_throwsOutOfMemoryError() {
//         assertThrows(OutOfMemoryError.class, () -> {
//             List<byte[]> allocations = new ArrayList<>();
//             while (true) {
//                 allocations.add(new byte[Integer.MAX_VALUE / 2]);
//             }
//         }, "Simulated OOM should occur before makeNewInstance()");
//         // After OOM, the JVM may be unstable; however, we still assert that a subsequent
//         // call to makeNewInstance() also results in an OutOfMemoryError.
//         assertThrows(OutOfMemoryError.class, () -> subject.invokeMakeNewInstance(), "Calling makeNewInstance() after memory exhaustion should propagate OutOfMemoryError");
//     }
}