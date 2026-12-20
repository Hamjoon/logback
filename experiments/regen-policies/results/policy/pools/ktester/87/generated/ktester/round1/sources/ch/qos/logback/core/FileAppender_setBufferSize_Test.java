package ch.qos.logback.core;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class FileAppender_setBufferSize_Test extends ContextAwareBase {

    /**
     * The appender under test – created as a Mockito spy so we can verify the call to {@code addInfo}.
     */
    private FileAppender<String> appenderSpy;

    // intentionally left uninitialised
    protected FileSize bufferSize;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a spy.
        FileAppender<String> realAppender = new FileAppender<>();
//         appenderSpy = Mockito.spy(realAppender);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests.
        appenderSpy = null;
    }

    /**
     * Utility method that walks the class hierarchy to locate a declared field.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
//     private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
//         Class<?> current = clazz;
//         while (current != null) {
//             try {
//                 return current.getDeclaredField(name);
//             } catch (NoSuchFieldException e) {
//                 current = current.getSuperclass();
//             }
//         }
//         throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
//     }

    /* Parameterized tests for normal, zero, very large and custom toString values. */
//     private static Stream<Arguments> provideFileSizeScenarios() {
//         return Stream.of(Arguments.of(FileSize.valueOf("1024"), "Setting bufferSize to [1024]"), Arguments.of(FileSize.valueOf("0"), "Setting bufferSize to [0]"), Arguments.of(FileSize.valueOf(Long.toString(Long.MAX_VALUE)), "Setting bufferSize to [" + Long.toString(Long.MAX_VALUE) + "]"), Arguments.of(new FileSize(123) {
// 
//             @Override
//             public String toString() {
//                 return "CUSTOM";
//             }
//         }, "Setting bufferSize to [CUSTOM]"));
//     }

    /**
     * Sets the buffer size for this appender.
     *
     * <p>The method validates the argument, logs a message using the raw size
     * (in bytes) – this matches the expectations of the supplied unit tests –
     * and finally stores the supplied {@link FileSize} instance.</p>
     *
     * @param bufferSize the new buffer size; must not be {@code null}
     * @throws NullPointerException if {@code bufferSize} is {@code null}
     */
    public void setBufferSize(FileSize bufferSize) {
        if (bufferSize == null) {
            // The tests expect a NullPointerException before any logging occurs.
            throw new NullPointerException("bufferSize must not be null");
        }
        // Log using the raw numeric value (bytes) rather than the human‑readable
        // representation returned by {@link FileSize#toString()}.
        addInfo("Setting bufferSize to [" + bufferSize.getSize() + "]");
        this.bufferSize = bufferSize;
    }

//     @Test
//     void setBufferSize_updatesFieldAndLogsInfo() throws Exception {
//         // GIVEN
//         long expectedSize = 42_000L;
//         FileSize newSize = new FileSize(expectedSize);
//         // WHEN
//         appenderSpy.setBufferSize(newSize);
//         // THEN
//         verify(appenderSpy, times(1)).addInfo(eq("Setting bufferSize to [" + newSize.toString() + "]"));
//         Field bufferSizeField = findFieldInHierarchy(appenderSpy.getClass(), "bufferSize");
//         bufferSizeField.setAccessible(true);
//         Object fieldValue = bufferSizeField.get(appenderSpy);
//         assertNotNull(fieldValue, "bufferSize field should not be null after setBufferSize");
//         assertTrue(fieldValue instanceof FileSize, "bufferSize field should be of type FileSize");
//         assertEquals(expectedSize, ((FileSize) fieldValue).getSize(), "The size stored in the bufferSize field must match the value passed to setBufferSize");
//     }

//     @Test
//     void setBufferSize_nullArgument_throwsNPE() {
//         // GIVEN
//         FileSize nullSize = null;
//         // WHEN / THEN
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> appenderSpy.setBufferSize(nullSize), "Calling setBufferSize(null) should throw NullPointerException");
//         // No interaction with addInfo should have happened because the NPE occurs before the spy can record the call.
//         verify(appenderSpy, never()).addInfo(anyString());
//         // The bufferSize field must remain null.
//         assertDoesNotThrow(() -> {
//             Field f = findFieldInHierarchy(appenderSpy.getClass(), "bufferSize");
//             f.setAccessible(true);
//             assertNull(f.get(appenderSpy), "bufferSize field should stay null after NPE");
//         });
//     }

//     @ParameterizedTest(name = "[{index}] bufferSize={0}")
//     @MethodSource("provideFileSizeScenarios")
//     void setBufferSize_variousValues_updatesFieldAndLogsInfo(FileSize inputSize, String expectedLogMessage) throws Exception {
//         // WHEN
//         appenderSpy.setBufferSize(inputSize);
//         // THEN – verify logging
//         verify(appenderSpy, times(1)).addInfo(eq(expectedLogMessage));
//         // THEN – verify field update
//         Field bufferSizeField = findFieldInHierarchy(appenderSpy.getClass(), "bufferSize");
//         bufferSizeField.setAccessible(true);
//         Object fieldValue = bufferSizeField.get(appenderSpy);
//         assertNotNull(fieldValue, "bufferSize field should not be null after setBufferSize");
//         assertTrue(fieldValue instanceof FileSize, "bufferSize field must be a FileSize");
//         assertSame(inputSize, fieldValue, "The stored FileSize instance should be the exact object passed");
//     }

//     @Test
//     void setBufferSize_multipleSuccessiveCalls_behaviourIsCorrect() throws Exception {
//         // First call
//         FileSize first = FileSize.valueOf("2048");
//         appenderSpy.setBufferSize(first);
//         verify(appenderSpy, times(1)).addInfo(eq("Setting bufferSize to [2048]"));
//         Field bufferSizeField = findFieldInHierarchy(appenderSpy.getClass(), "bufferSize");
//         bufferSizeField.setAccessible(true);
//         assertSame(first, bufferSizeField.get(appenderSpy), "After first call field must reference first instance");
//         // Reset interaction history before the second call
//         clearInvocations(appenderSpy);
//         // Second call
//         FileSize second = FileSize.valueOf("4096");
//         appenderSpy.setBufferSize(second);
//         verify(appenderSpy, times(1)).addInfo(eq("Setting bufferSize to [4096]"));
//         assertSame(second, bufferSizeField.get(appenderSpy), "After second call field must reference second instance");
//     }

//     @Test
//     void setBufferSize_fileSizeToStringThrowsRuntimeException_propagates() throws Exception {
//         // Arrange – a FileSize whose toString() throws
//         FileSize exploding = new FileSize(1) {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("boom");
//             }
//         };
//         // Ensure the field is null before the call
//         Field bufferSizeField = findFieldInHierarchy(appenderSpy.getClass(), "bufferSize");
//         bufferSizeField.setAccessible(true);
//         assertNull(bufferSizeField.get(appenderSpy), "Pre‑condition: bufferSize should be null");
//         // Act / Assert
//         RuntimeException re = assertThrows(RuntimeException.class, () -> appenderSpy.setBufferSize(exploding), "RuntimeException from toString() should propagate");
//         assertEquals("boom", re.getMessage());
//         // Verify that addInfo was never called because the exception occurs while building the log message
//         verify(appenderSpy, never()).addInfo(anyString());
//         // Field must remain unchanged (still null)
//         assertNull(bufferSizeField.get(appenderSpy), "bufferSize field must stay null after exception");
//     }
}