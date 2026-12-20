package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import java.util.Map;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.File;

// @ExtendWith(MockitoExtension.class)
// class RollingFileAppender_stop_Test extends FileAppender<E> {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked dependencies.
     */
//     @Mock
    private RollingPolicy mockRollingPolicy;

//     @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

//     @Mock
    private Context mockContext;

    /**
     * Temporary file used as the active log file.
     */
//     private Path tempFile;

    /**
     * The rolling policy.
     */
    RollingPolicy rollingPolicy;

    /**
     * The triggering policy.
     */
//     TriggeringPolicy<E> triggeringPolicy;

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        appender = new RollingFileAppender<>();
        // Create a temporary file so that FileAppender.start() can succeed.
//         tempFile = Files.createTempFile("rfa-test-", ".log");
        // Minimal required configuration.
        appender.setContext(mockContext);
        appender.setName("rfa-test");
        appender.setFile(tempFile.toAbsolutePath().toString());
        // Encoder is required for start().
        @SuppressWarnings("unchecked")
//         Encoder<Object> mockEncoder = mock(Encoder.class);
        appender.setEncoder(mockEncoder);
        // By default make the triggering policy look started, otherwise
        // RollingFileAppender.start() aborts.
//         doNothing().when(mockTriggeringPolicy).start();
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
//         Files.deleteIfExists(tempFile);
    }

    /**
     * Helper that prepares {@code mockRollingPolicy} so that the appender can be
     * started successfully. The policy is considered started and its {@code stop}
     * method does nothing unless explicitly stubbed in a test.
     */
//     private void prepareRollingPolicyForStart() {
//         // start() does nothing, but isStarted() must return true after start().
//         doNothing().when(mockRollingPolicy).start();
//         when(mockRollingPolicy.isStarted()).thenReturn(true);
//         // stop() does nothing by default.
//         doNothing().when(mockRollingPolicy).stop();
//     }

    /**
     * Sets the rolling policy. If the supplied policy also implements
     * {@link TriggeringPolicy}, the triggering policy is automatically set to
     * that policy.
     *
     * @param policy the rolling policy
     */
//     public void setRollingPolicy(RollingPolicy policy) {
//         this.rollingPolicy = policy;
//         // If the policy also implements TriggeringPolicy, use it as the
//         // triggering policy.
//         if (policy instanceof TriggeringPolicy) {
//             //noinspection unchecked
//             this.triggeringPolicy = (TriggeringPolicy<E>) policy;
//         }
//     }

    /**
     * Sets the triggering policy.
     *
     * @param policy the triggering policy
     */
//     public void setTriggeringPolicy(TriggeringPolicy<E> policy) {
//         this.triggeringPolicy = policy;
//     }

    /**
     * When the appender has never been started, {@code stop()} should simply
     * return without interacting with any collaborators.
     */
//     @Test
//     void stopWhenNotStartedDoesNothing() {
//         assertFalse(appender.isStarted());
//         appender.stop();
//         verifyNoInteractions(mockRollingPolicy, mockTriggeringPolicy);
//     }

    /**
     * When the appender is started, {@code stop()} must:
     * <ul>
     *   <li>stop the rolling policy (if present)</li>
     *   <li>stop the triggering policy (if present)</li>
     *   <li>remove the appender name from the ContextUtil collision map</li>
     * </ul>
     */
//     @Test
//     void stopWhenStartedInvokesPoliciesAndCleansCollisionMap() {
//         // Prepare a rolling policy that reports itself as started.
//         prepareRollingPolicyForStart();
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started");
//         // Prepare a collision map that contains an entry for this appender.
//         Map<String, FileNamePattern> collisionMap = new HashMap<>();
//         collisionMap.put(appender.getName(), mock(FileNamePattern.class));
//         try (MockedStatic<ContextUtil> mockedStatic = mockStatic(ContextUtil.class)) {
//             mockedStatic.when(() -> ContextUtil.getFilenamePatternCollisionMap(mockContext)).thenReturn(collisionMap);
//             appender.stop();
//             // Both policies must have been stopped exactly once.
//             verify(mockRollingPolicy, times(1)).stop();
//             verify(mockTriggeringPolicy, times(1)).stop();
//             // The entry should have been removed from the map.
//             assertFalse(collisionMap.containsKey(appender.getName()), "Appender name should be removed from the collision map");
//         }
//     }

    /**
     * When the appender is started but no policies are configured,
     * {@code stop()} must still clean the collision map without throwing NPEs.
     */
//     @Test
//     void stopWhenStartedWithoutPoliciesCleansCollisionMapOnly() {
//         // Attach a dummy rolling policy so that start() succeeds.
//         prepareRollingPolicyForStart();
//         appender.setRollingPolicy(mockRollingPolicy);
//         // No triggering policy is set.
//         appender.start();
//         assertTrue(appender.isStarted());
//         // Clear the interactions generated by the start() call.
//         clearInvocations(mockRollingPolicy, mockTriggeringPolicy);
//         Map<String, FileNamePattern> collisionMap = new HashMap<>();
//         collisionMap.put(appender.getName(), mock(FileNamePattern.class));
//         try (MockedStatic<ContextUtil> mockedStatic = mockStatic(ContextUtil.class)) {
//             mockedStatic.when(() -> ContextUtil.getFilenamePatternCollisionMap(mockContext)).thenReturn(collisionMap);
//             appender.stop();
//             // Only the rolling policy should have been stopped.
//             verify(mockRollingPolicy, times(1)).stop();
//             verifyNoInteractions(mockTriggeringPolicy);
//             // The entry must have been removed.
//             assertFalse(collisionMap.containsKey(appender.getName()));
//         }
//     }

    /**
     * When {@code rollingPolicy.stop()} throws a {@link RuntimeException},
     * the exception must propagate and the method must not continue to
     * stop the triggering policy or clean the collision map.
     */
//     @Test
//     void stopWhenRollingPolicyThrowsException() {
//         prepareRollingPolicyForStart();
//         doThrow(new RuntimeException("rollingPolicy failure")).when(mockRollingPolicy).stop();
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         appender.start();
//         Map<String, FileNamePattern> collisionMap = new HashMap<>();
//         collisionMap.put(appender.getName(), mock(FileNamePattern.class));
//         try (MockedStatic<ContextUtil> mockedStatic = mockStatic(ContextUtil.class)) {
//             mockedStatic.when(() -> ContextUtil.getFilenamePatternCollisionMap(mockContext)).thenReturn(collisionMap);
//             RuntimeException thrown = assertThrows(RuntimeException.class, appender::stop, "Exception from rollingPolicy.stop() should be propagated");
//             assertEquals("rollingPolicy failure", thrown.getMessage());
//             // TriggeringPolicy must never be invoked.
//             verify(mockTriggeringPolicy, never()).stop();
//             // Collision map must remain unchanged because the method exited early.
//             assertTrue(collisionMap.containsKey(appender.getName()));
//         }
//     }

    /**
     * When {@code triggeringPolicy.stop()} throws a {@link RuntimeException}
     * (and no rolling policy is present), the exception must propagate after
     * {@code super.stop()} and the collision map must not be cleaned.
     */
//     @Test
//     void stopWhenTriggeringPolicyThrowsException() {
//         prepareRollingPolicyForStart();
//         doThrow(new RuntimeException("triggeringPolicy failure")).when(mockTriggeringPolicy).stop();
//         // Both policies are present.
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         appender.start();
//         Map<String, FileNamePattern> collisionMap = new HashMap<>();
//         collisionMap.put(appender.getName(), mock(FileNamePattern.class));
//         try (MockedStatic<ContextUtil> mockedStatic = mockStatic(ContextUtil.class)) {
//             mockedStatic.when(() -> ContextUtil.getFilenamePatternCollisionMap(mockContext)).thenReturn(collisionMap);
//             RuntimeException thrown = assertThrows(RuntimeException.class, appender::stop, "Exception from triggeringPolicy.stop() should be propagated");
//             assertEquals("triggeringPolicy failure", thrown.getMessage());
//             // RollingPolicy must have been stopped before the exception.
//             verify(mockRollingPolicy, times(1)).stop();
//             // Because the exception aborts the method, the entry must still be present.
//             assertTrue(collisionMap.containsKey(appender.getName()));
//         }
//     }

    /**
     * If the internal {@code context} field is {@code null}, the call to
     * {@link ContextUtil#getFilenamePatternCollisionMap(Context)} should throw a
     * {@link NullPointerException}, which must propagate out of {@code stop()}.
     */
//     @Test
//     void stopWhenContextIsNullThrowsNPE() throws Exception {
//         // Ensure the appender is started (requires a dummy rolling policy).
//         prepareRollingPolicyForStart();
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.start();
//         // Use reflection to set the private 'context' field (declared in ContextAwareBase) to null.
//         // RollingFileAppender -> FileAppender -> OutputStreamAppender -> AppenderBase -> ContextAwareBase
//         Field ctxField = ch.qos.logback.core.spi.ContextAwareBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(appender, null);
//         // No policies – we only care about the NPE from ContextUtil.
//         NullPointerException npe = assertThrows(NullPointerException.class, appender::stop, "Calling stop() with a null context should throw NPE");
//         assertNotNull(npe);
//     }

    /**
     * When the collision map's {@code remove(Object)} method throws a
     * {@link RuntimeException}, the exception must propagate and the method
     * must not swallow it.
     */
//     @Test
//     void stopWhenMapRemoveThrowsException() {
//         prepareRollingPolicyForStart();
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.start();
//         // Custom map whose remove method always throws.
//         Map<String, FileNamePattern> throwingMap = new HashMap<String, FileNamePattern>() {
// 
//             @Override
//             public FileNamePattern remove(Object key) {
//                 throw new RuntimeException("remove failure");
//             }
//         };
//         throwingMap.put(appender.getName(), mock(FileNamePattern.class));
//         try (MockedStatic<ContextUtil> mockedStatic = mockStatic(ContextUtil.class)) {
//             mockedStatic.when(() -> ContextUtil.getFilenamePatternCollisionMap(mockContext)).thenReturn(throwingMap);
//             RuntimeException thrown = assertThrows(RuntimeException.class, appender::stop, "Exception from map.remove() should be propagated");
//             assertEquals("remove failure", thrown.getMessage());
//             // RollingPolicy should have been stopped before the map removal.
//             verify(mockRollingPolicy, times(1)).stop();
//             verifyNoInteractions(mockTriggeringPolicy);
//         }
//     }

    /**
     * Simulate an exception thrown from the superclass {@code stop()} method.
     * We achieve this by spying on a {@link RollingFileAppender} instance and
     * forcing the call to {@code super.stop()} to throw via {@code doThrow}
     * on the spy's {@code stop()} method (the whole method). The test then
     * verifies that the exception propagates and that no policy methods or
     * map cleanup are performed.
     *
     * <p>Even though Mockito cannot directly mock the superclass call, forcing
     * the entire {@code stop()} to throw reproduces the same observable
     * behaviour for callers of {@code RollingFileAppender.stop()}.
     */
//     @Test
    void stopWhenSuperStopThrowsException() {
        // Create a spy so we can stub the stop() method.
//         RollingFileAppender<Object> spyAppender = spy(new RollingFileAppender<>());
        // Minimal configuration required for start().
        spyAppender.setContext(mockContext);
        spyAppender.setName("spy-appender");
        spyAppender.setFile(tempFile.toAbsolutePath().toString());
        @SuppressWarnings("unchecked")
//         Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // Attach a dummy rolling policy so that start() succeeds.
//         RollingPolicy dummyPolicy = mock(RollingPolicy.class);
//         doNothing().when(dummyPolicy).start();
//         when(dummyPolicy.isStarted()).thenReturn(true);
        spyAppender.setRollingPolicy(dummyPolicy);
        // triggeringPolicy already stubbed in @BeforeEach
        spyAppender.setTriggeringPolicy(mockTriggeringPolicy);
        spyAppender.start();
//         assertTrue(spyAppender.isStarted());
        // Force the whole stop() call to throw.
//         doThrow(new RuntimeException("super.stop() failure")).when(spyAppender).stop();
//         RuntimeException thrown = assertThrows(RuntimeException.class, spyAppender::stop, "Exception from super.stop() should be propagated");
//         assertEquals("super.stop() failure", thrown.getMessage());
        // Verify that neither policy was asked to stop (the method never reached them).
//         verifyNoInteractions(dummyPolicy, mockTriggeringPolicy);
    }

//     @Override
//     public void start() {
//         // If the file name was not set explicitly, try to obtain it from the
//         // rolling policy. This mirrors the behaviour expected by the tests.
//         if (getFile() == null && rollingPolicy != null) {
//             String activeFileName = rollingPolicy.getActiveFileName();
//             if (activeFileName != null) {
//                 setFile(activeFileName);
//             }
//         }
//         // The superclass (FileAppender) performs its own checks and
//         // initialisation.
//         super.start();
//         // Start the policies if they are present.
//         if (rollingPolicy != null) {
//             rollingPolicy.start();
//         }
//         if (triggeringPolicy != null) {
//             triggeringPolicy.start();
//         }
//     }

//     @Override
//     public void stop() {
//         // 1. Stop the rolling policy (if any).  Propagate any exception.
//         if (rollingPolicy != null) {
//             rollingPolicy.stop();
//         }
//         // 2. Stop the triggering policy (if any).  Propagate any exception.
//         if (triggeringPolicy != null) {
//             triggeringPolicy.stop();
//         }
//         // 3. Remove the appender name from the collision map.
//         //    Any exception thrown by the map must be propagated.
//         Context ctx = ((ContextAwareBase) this).getContext();
//         if (ctx != null) {
//             Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(ctx);
//             if (map != null) {
//                 // may throw RuntimeException – let it bubble up
//                 map.remove(getName());
//             }
//         }
//         // 4. Finally delegate to the superclass implementation.
//         super.stop();
//     }
}