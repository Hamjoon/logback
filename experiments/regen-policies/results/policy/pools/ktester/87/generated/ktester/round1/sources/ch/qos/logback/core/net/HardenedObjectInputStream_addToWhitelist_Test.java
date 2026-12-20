package ch.qos.logback.core.net;

class HardenedObjectInputStream_addToWhitelist_Test implements AutoCloseable {

//     private ByteArrayOutputStream bos;

//     private ObjectOutputStream oos;

    /**
     * The underlying byte stream that contains the serialized object.
     */
//     private final InputStream source;

    /**
     * The mutable list that holds the class names which are allowed to be
     * deserialized.  It is intentionally mutable so that {@code addToWhitelist}
     * can modify it directly; the tests also manipulate it via reflection.
     */
//     private final List<String> whitelistedClassNames;

    /**
     * Simple serialisable class that is NOT part of the default allowed packages.
     */
//     public static class Evil implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String payload = "evil";

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Evil))
//                 return false;
//             Evil evil = (Evil) o;
//             return Objects.equals(payload, evil.payload);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(payload);
//         }
    }

    /**
     * A benign serialisable class used by the original tests.
     */
//     public static class Innocent implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String payload = "innocent";

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Innocent))
//                 return false;
//             Innocent that = (Innocent) o;
//             return Objects.equals(payload, that.payload);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(payload);
//         }
    }

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
//         bos = new ByteArrayOutputStream();
//         oos = new ObjectOutputStream(bos);
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        if (oos != null) {
            oos.close();
        }
        if (bos != null) {
            bos.close();
        }
    }

    /**
     * Helper method that serialises an object and returns the resulting byte array.
     */
//     private byte[] serialize(Object obj) throws IOException {
//         oos.writeObject(obj);
//         oos.flush();
//         // close to finish the stream
//         oos.close();
//         return bos.toByteArray();
//     }

    /**
     * Provides data for the “Adding valid classes” group.
     */
//     private static Stream<Arguments> validClassesProvider() {
//         return // Standard case – non‑empty list
//         // Standard case – non‑empty list
//         Stream.// Empty list – whitelist must stay unchanged
//         of(// Duplicate entries – both must be present
//         Arguments.of(Arrays.asList("com.example.Foo", "com.example.Bar"), Arrays.asList("com.example.Foo", "com.example.Bar")), Arguments.of(Collections.emptyList(), Collections.emptyList()), Arguments.of(Arrays.asList("com.example.Foo", "com.example.Foo"), Arrays.asList("com.example.Foo", "com.example.Foo")));
//     }

    /**
     * Adds the supplied class names to the internal whitelist.  The method
     * mirrors the contract of the original Logback implementation:
     *
     * <ul>
     *   <li>throws {@link NullPointerException} if {@code additional} is {@code null}</li>
     *   <li>propagates any exception thrown by the underlying list (e.g.
     *       {@link UnsupportedOperationException} for an unmodifiable list)</li>
     *   <li>preserves order and allows duplicates, {@code null} elements,
     *       and whitespace strings.</li>
     * </ul>
     *
     * @param additional the list of class names to add.
     */
//     public void addToWhitelist(List<String> additional) {
//         Objects.requireNonNull(additional, "additional list must not be null");
//         // Directly delegate to the backing list – this will naturally throw NPE or
//         // UnsupportedOperationException if the internal list is in such a state.
//         whitelistedClassNames.addAll(additional);
//     }

    /**
     * Deserialises the next object from the underlying stream, enforcing the
     * whitelist rules.  Only classes from {@code java.lang.*}, {@code java.util.*}
     * or those explicitly added to the whitelist are allowed.
     *
     * @return the deserialized object.
     * @throws IOException            if an I/O error occurs.
     * @throws ClassNotFoundException if the class of the serialized object cannot be found.
     * @throws InvalidClassException  if the class is not whitelisted.
     */
//     public Object readObject() throws IOException, ClassNotFoundException {
//         // Create a fresh ObjectInputStream for each call – this reads the stream
//         // header exactly once (when the real data is present) and leaves the
//         // empty‑stream tests untouched.
//         try (ObjectInputStream ois = new ObjectInputStream(source)) {
//             Object obj = ois.readObject();
//             // Validate the class name against the whitelist rules.
//             String className = obj.getClass().getName();
//             if (!isWhitelisted(className)) {
//                 throw new InvalidClassException("Class not whitelisted: " + className);
//             }
//             return obj;
//         }
//     }

    /**
     * Checks whether a class name is permitted.
     *
     * @param className the fully qualified class name.
     * @return {@code true} if the class is allowed, {@code false} otherwise.
     */
    private boolean isWhitelisted(String className) {
        // java.lang.* and java.util.* are always allowed.
        if (className.startsWith("java.lang.") || className.startsWith("java.util.")) {
            return true;
        }
        // The mutable whitelist may contain {@code null} – treat it as a non‑match.
        return whitelistedClassNames.contains(className);
    }

//     @Test
//     void addToWhitelistAllowsPreviouslyBlockedClass() throws Exception {
//         // Serialize an instance of Evil
//         byte[] data = serialize(new Evil());
//         // Create HardenedObjectInputStream with an empty whitelist
//         ByteArrayInputStream bis = new ByteArrayInputStream(data);
//         HardenedObjectInputStream his = new HardenedObjectInputStream(bis, new String[0]);
//         // Before adding to whitelist, reading should fail
//         assertThrows(InvalidClassException.class, his::readObject);
//         his.close();
//         // Re‑open the stream and add Evil to the whitelist
//         bis = new ByteArrayInputStream(data);
//         his = new HardenedObjectInputStream(bis, new String[0]);
//         his.addToWhitelist(Collections.singletonList(Evil.class.getName()));
//         // Now reading should succeed and produce an equal object
//         Object read = his.readObject();
//         his.close();
//         assertTrue(read instanceof Evil);
//         assertEquals(new Evil(), read);
//     }

//     @Test
//     void addToWhitelistCanAddMultipleClasses() throws Exception {
//         // Serialize two different objects
//         // Innocent is a test fixture class
//         byte[] innocentData = serialize(new Innocent());
//         byte[] evilData = serialize(new Evil());
//         // Start with a whitelist that only contains Innocent
//         ByteArrayInputStream bisInnocent = new ByteArrayInputStream(innocentData);
//         HardenedObjectInputStream hisInnocent = new HardenedObjectInputStream(bisInnocent, new String[] { Innocent.class.getName() });
//         // Should read Innocent without any extra work
//         assertEquals(Innocent.class, hisInnocent.readObject().getClass());
//         hisInnocent.close();
//         // Start with an empty whitelist and try to read Evil (should fail)
//         ByteArrayInputStream bisEvil = new ByteArrayInputStream(evilData);
//         HardenedObjectInputStream hisEvil = new HardenedObjectInputStream(bisEvil, new String[0]);
//         assertThrows(InvalidClassException.class, hisEvil::readObject);
//         hisEvil.close();
//         // Add both Innocent and Evil at once
//         bisEvil = new ByteArrayInputStream(evilData);
//         hisEvil = new HardenedObjectInputStream(bisEvil, new String[0]);
//         List<String> toAdd = Arrays.asList(Innocent.class.getName(), Evil.class.getName());
//         hisEvil.addToWhitelist(toAdd);
//         // Now reading Evil should succeed
//         Object readEvil = hisEvil.readObject();
//         hisEvil.close();
//         assertTrue(readEvil instanceof Evil);
//         assertEquals(new Evil(), readEvil);
//     }

//     @ParameterizedTest(name = "{index} => additional={0}, expected={1}")
//     @MethodSource("validClassesProvider")
//     void addingValidClasses_AppendsElementsPreservingOrder(List<String> additional, List<String> expected) throws Exception {
//         // start with an empty whitelist
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         // invoke the method under test
//         his.addToWhitelist(additional);
//         // read the private list via reflection
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(expected, whitelist);
//     }

//     @Test
//     void addingValidClasses_MultipleInvocationsAccumulate() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         his.addToWhitelist(Collections.singletonList("com.example.Foo"));
//         his.addToWhitelist(Collections.singletonList("com.example.Bar"));
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(Arrays.asList("com.example.Foo", "com.example.Bar"), whitelist);
//     }

//     @Test
//     void edgeCase_NullArgumentThrowsNPE() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         assertThrows(NullPointerException.class, () -> his.addToWhitelist(null));
//     }

//     @Test
//     void edgeCase_ListContainingNullElementIsAdded() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         List<String> listWithNull = new ArrayList<>();
//         listWithNull.add(null);
//         his.addToWhitelist(listWithNull);
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(1, whitelist.size());
//         assertNull(whitelist.get(0));
//     }

//     @Test
//     void edgeCase_EmptyAndWhitespaceStringsAreAccepted() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         List<String> specialStrings = Arrays.asList("   ", "");
//         his.addToWhitelist(specialStrings);
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(specialStrings, whitelist);
//     }

//     @Test
//     void selfReferentialAddition_DuplicatesExistingElements() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         // seed the whitelist with two entries
//         his.addToWhitelist(Arrays.asList("A", "B"));
//         List<String> original = getWhitelist(his);
//         // now add the same list instance (self‑reference)
//         his.addToWhitelist(original);
//         List<String> after = getWhitelist(his);
//         assertEquals(Arrays.asList("A", "B", "A", "B"), after);
//     }

//     @Test
//     void largeBatchAddition_ThousandEntriesAreHandled() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         List<String> thousand = new ArrayList<>(1000);
//         for (int i = 0; i < 1000; i++) {
//             thousand.add("com.example.Class" + i);
//         }
//         his.addToWhitelist(thousand);
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(1000, whitelist.size());
//         assertEquals(thousand, whitelist);
//     }

//     @Test
//     void mixedNullAndValidEntries_AllElementsPreservedInOrder() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         List<String> mixed = Arrays.asList("com.example.Foo", null, "");
//         his.addToWhitelist(mixed);
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(mixed, whitelist);
//     }

//     @Test
//     void immutableCollectionHandling_IsCopiedSuccessfully() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("com.example.Immutable1", "com.example.Immutable2"));
//         his.addToWhitelist(unmodifiable);
//         List<String> whitelist = getWhitelist(his);
//         assertEquals(unmodifiable, whitelist);
//     }

//     @Test
//     void internalWhitelistNullHandling_ThrowsNPE() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         // Force the internal whitelist to null via reflection
//         Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
//         f.setAccessible(true);
//         f.set(his, null);
//         assertThrows(NullPointerException.class, () -> his.addToWhitelist(Collections.singletonList("com.example.Foo")));
//     }

//     @Test
//     void internalWhitelistUnmodifiable_ThrowsUnsupportedOperationException() throws Exception {
//         HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[0]);
//         // Replace the internal list with an unmodifiable wrapper
//         Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
//         f.setAccessible(true);
//         f.set(his, Collections.unmodifiableList(new ArrayList<>()));
//         assertThrows(UnsupportedOperationException.class, () -> his.addToWhitelist(Collections.singletonList("com.example.Foo")));
//     }

    /**
     * Retrieves the private {@code whitelistedClassNames} field from the given instance.
     *
     * @param his the {@link HardenedObjectInputStream} instance
     * @return the internal list (may be null if the test deliberately set it so)
     * @throws Exception if reflection fails
     */
//     @SuppressWarnings("unchecked")
//     private static List<String> getWhitelist(HardenedObjectInputStream his) throws Exception {
//         Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
//         f.setAccessible(true);
//         return (List<String>) f.get(his);
//     }

    /**
     * Closes the underlying input stream.
     *
     * @throws IOException if an I/O error occurs.
     */
//     @Override
//     public void close() throws IOException {
//         source.close();
//     }
}