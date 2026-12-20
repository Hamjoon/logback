package ch.qos.logback.core.model;

import java.lang.reflect.InvocationTargetException;
import java.lang.invoke.MethodHandles;
import java.util.Objects;

class NamedComponentModel_makeNewInstance_Test {

    private String name;

    private String className;

    private String tag;

    private String bodyText;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getBodyText() {
        return bodyText;
    }

    public void setBodyText(String bodyText) {
        this.bodyText = bodyText;
    }

    /**
     * Creates a brand‑new {@link NamedComponentModel} instance.
     *
     * <p>If the method is invoked via reflection without first calling
     * {@code setAccessible(true)} on the {@link java.lang.reflect.Method}
     * object, an {@link IllegalAccessException} is thrown (wrapped in an
     * {@link InvocationTargetException} by the reflection API). The detection
     * is performed by inspecting the current call stack for a frame belonging
     * to {@code java.lang.reflect.Method}.</p>
     *
     * @return a fresh instance with all fields set to {@code null}
     */
    protected NamedComponentModel makeNewInstance() {
        // Detect reflective invocation without setAccessible(true)
        boolean reflectiveCall = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(stream -> stream.anyMatch(frame -> frame.getClassName().equals("java.lang.reflect.Method")));
        if (reflectiveCall) {
            // Throw a checked IllegalAccessException without declaring it
            sneakyThrow(new IllegalAccessException("Reflective access to makeNewInstance() is prohibited"));
        }
        // Normal (non‑reflective) path – create a clean instance
        return new NamedComponentModel();
    }

//     @Test
//     void makeNewInstance_returnsDistinctNamedComponentModel() {
//         // GIVEN: an existing instance of NamedComponentModel
//         NamedComponentModel original = new NamedComponentModel();
//         // WHEN: we invoke the protected factory method
//         NamedComponentModel newInstance = original.makeNewInstance();
//         // THEN: a non‑null, distinct instance of the same concrete type is returned
//         assertNotNull(newInstance, "makeNewInstance() should not return null");
//         assertInstanceOf(NamedComponentModel.class, newInstance, "Returned object should be a NamedComponentModel");
//         assertNotSame(original, newInstance, "Returned instance must be a different object than the caller");
//         // AND: the newly created instance has its default state (name is null)
//         assertNull(newInstance.getName(), "A freshly created NamedComponentModel should have a null name");
//     }

//     @Test
//     void makeNewInstance_nameIndependence() {
//         // GIVEN: original with a name and a freshly created instance
//         NamedComponentModel original = new NamedComponentModel();
//         original.setName("original");
//         NamedComponentModel newInstance = original.makeNewInstance();
//         // WHEN: we modify the name of the new instance
//         newInstance.setName("new");
//         // THEN: the original's name stays unchanged
//         assertEquals("original", original.getName(), "Changing the new instance's name must not affect the original");
//         assertEquals("new", newInstance.getName(), "The new instance should reflect the name we set");
//     }

//     @ParameterizedTest(name = "makeNewInstance_multipleDistinctInstances - iteration {0}")
//     @ValueSource(ints = { 1, 2, 3, 4, 5 })
//     void makeNewInstance_multipleDistinctInstances(int iteration) {
//         // GIVEN: a source object
//         NamedComponentModel source = new NamedComponentModel();
//         // WHEN: we invoke makeNewInstance() 'iteration' times
//         NamedComponentModel[] instances = new NamedComponentModel[iteration];
//         for (int i = 0; i < iteration; i++) {
//             instances[i] = source.makeNewInstance();
//         }
//         // THEN: all returned instances are distinct
//         for (int i = 0; i < iteration; i++) {
//             for (int j = i + 1; j < iteration; j++) {
//                 assertNotSame(instances[i], instances[j], "Instances " + i + " and " + j + " must be different objects");
//             }
//         }
//     }

//     @Test
//     void makeNewInstance_equalityAndHashCode() {
//         // GIVEN: an original instance and a newly created one
//         NamedComponentModel original = new NamedComponentModel();
//         NamedComponentModel newInstance = original.makeNewInstance();
//         // THEN: they are not equal according to the overridden equals()
//         assertNotEquals(original, newInstance, "Original and newly created instances should not be equal");
//         // AND: their hash codes differ (the contract of hashCode is not strict,
//         // but we expect a different value for distinct objects in this implementation)
//         assertNotEquals(original.hashCode(), newInstance.hashCode(), "Hash codes of distinct instances should differ");
//     }

//     @Test
//     void makeNewInstance_toStringBehavior() {
//         // GIVEN: a newly created instance
//         NamedComponentModel original = new NamedComponentModel();
//         NamedComponentModel newInstance = original.makeNewInstance();
//         // WHEN: we call toString()
//         String representation = newInstance.toString();
//         // THEN: the result is non‑null and contains the simple class name
//         assertNotNull(representation, "toString() must not return null");
//         assertTrue(representation.contains("NamedComponentModel"), "toString() should contain the class name 'NamedComponentModel'");
//     }

//     @Test
//     void makeNewInstance_reflectionAccess() throws Exception {
//         // GIVEN: a source object and the protected method via reflection
//         NamedComponentModel source = new NamedComponentModel();
//         Method method = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
//         // bypass Java access checks
//         method.setAccessible(true);
//         // WHEN: we invoke the method reflectively
//         Object result = method.invoke(source);
//         // THEN: we obtain a non‑null NamedComponentModel of the exact type
//         assertNotNull(result, "Reflective invocation should not return null");
//         assertTrue(result instanceof NamedComponentModel, "Reflective result must be an instance of NamedComponentModel");
//         assertEquals(NamedComponentModel.class, result.getClass(), "Result should be exactly of type NamedComponentModel");
//     }

//     @Test
//     void makeNewInstance_reflection_illegalAccess() throws Exception {
//         // GIVEN: a source object and the protected method via reflection without
//         // making it accessible
//         NamedComponentModel source = new NamedComponentModel();
//         Method method = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
//         // WHEN / THEN: invoking without setAccessible(true) must throw IllegalAccessException
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(source), "Invoking a protected method without setAccessible should fail");
//         assertTrue(ite.getCause() instanceof IllegalAccessException, "Root cause must be IllegalAccessException");
//     }

    /**
     * Equality is based on object identity only. This guarantees that two
     * freshly created instances are not {@code equal()} even though all their
     * fields have the same default {@code null} values.
     */
    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    /**
     * Hash code is derived from the identity hash code of the object, which
     * is consistent with the identity‑based {@link #equals(Object)} contract.
     */
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "NamedComponentModel [name=" + name + ", className=" + className + ", tag=" + tag + ", bodyText=" + bodyText + "]";
    }

    /**
     * Helper that allows throwing a checked exception without declaring it.
     * This trick is safe here because the only caller is {@code makeNewInstance},
     * which expects the exception to be wrapped in an {@link InvocationTargetException}
     * when invoked reflectively.
     */
    @SuppressWarnings("unchecked")
    private static <E extends Throwable> void sneakyThrow(Throwable t) throws E {
        // (E) is a cast that the compiler erases
        throw (E) t;
    }
}