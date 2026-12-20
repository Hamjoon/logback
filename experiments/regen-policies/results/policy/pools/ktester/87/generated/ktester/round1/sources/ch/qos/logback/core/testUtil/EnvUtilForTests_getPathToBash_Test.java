package ch.qos.logback.core.testUtil;

import java.net.InetAddress;

// @ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getPathToBash_Test {

    /**
     * Mocked static context for {@link EnvUtilForTests}.
     */
//     private MockedStatic<EnvUtilForTests> envUtilMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Open a new static mock for each test to keep stubbing isolated.
//         envUtilMock = Mockito.mockStatic(EnvUtilForTests.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to restore original behaviour.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    /**
     * Returns {@code true} if the current OS appears to be Linux.
     */
    public static boolean isLinux() {
        String os = System.getProperty("os.name");
        return os != null && os.toLowerCase().contains("linux");
    }

    /**
     * Checks whether the local host name contains any of the supplied strings.
     *
     * @param hostNameList array of substrings to look for in the host name
     * @return {@code true} if the host name contains at least one of the strings
     */
    public static boolean isLocalHostNameInList(String[] hostNameList) {
        try {
            String hostName = InetAddress.getLocalHost().getHostName();
            if (hostName == null) {
                return false;
            }
            for (String s : hostNameList) {
                if (s != null && hostName.contains(s)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            // Propagate any runtime exception – the tests expect it to be thrown.
            // Checked exceptions are wrapped in a RuntimeException.
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the appropriate path to a Bash executable for the test environment.
     *
     * <ul>
     *   <li>If the OS is detected as Linux, {@link CoreTestConstants#BASH_PATH_ON_LINUX}
     *       is returned.</li>
     *   <li>Otherwise, if the host name matches one of the known Cygwin host
     *       identifiers, {@link CoreTestConstants#BASH_PATH_ON_CYGWIN} is returned.</li>
     *   <li>If neither condition holds, {@code null} is returned.</li>
     * </ul>
     *
     * <p>The method deliberately does **not** catch any {@link RuntimeException}
     * thrown by {@code isLinux()} or {@code isLocalHostNameInList(..)} – the
     * callers (the unit tests) expect those exceptions to propagate.</p>
     *
     * @return the Bash path appropriate for the current environment, or {@code null}
     */
    public static String getPathToBash() {
        // Short‑circuit: Linux detection takes precedence.
        if (isLinux()) {
            return CoreTestConstants.BASH_PATH_ON_LINUX;
        }
        // If not Linux, check for a known Cygwin host name.
        if (isLocalHostNameInList(new String[] { "hetz", "het" })) {
            return CoreTestConstants.BASH_PATH_ON_CYGWIN;
        }
        // Neither condition satisfied.
        return null;
    }

//     @Test
//     void whenRunningOnLinux_thenReturnLinuxBashPath() {
//         // given
//         envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
//         envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
//         // when
//         String result = EnvUtilForTests.getPathToBash();
//         // then
//         assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Expected Linux bash path when the environment is detected as Linux");
//         // verify that the hostname check was never evaluated (short‑circuit)
//         envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(any()), never());
//     }

//     @Test
//     void whenNotLinuxButHostInList_thenReturnCygwinBashPath() {
//         // given
//         envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
//         envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(true);
//         // when
//         String result = EnvUtilForTests.getPathToBash();
//         // then
//         assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result, "Expected Cygwin bash path when not Linux but host name matches the list");
//         // ensure isLinux was called once and the host‑list check was called once
//         envUtilMock.verify(EnvUtilForTests::isLinux, times(1));
//         envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" })), times(1));
//     }

//     @Test
//     void whenNeitherLinuxNorHostInList_thenReturnNull() {
//         // given
//         envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
//         envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(false);
//         // when
//         String result = EnvUtilForTests.getPathToBash();
//         // then
//         assertNull(result, "Expected null when environment is neither Linux nor a known host");
//         // verify both static checks were performed once
//         envUtilMock.verify(EnvUtilForTests::isLinux, times(1));
//         envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" })), times(1));
//     }

//     @Test
//     void whenBothLinuxAndHostInListTrue_thenReturnLinuxBashPath() {
//         // given: Linux detection true, hostname list also true (but should be short‑circuited)
//         envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
//         envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(// this stub will never be hit
//         true);
//         // when
//         String result = EnvUtilForTests.getPathToBash();
//         // then
//         assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Linux check must short‑circuit the hostname logic");
//         // verify that isLocalHostNameInList was never invoked
//         envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(any()), never());
//     }

//     @Test
//     void whenIsLinuxThrowsRuntimeException_thenPropagate() {
//         // given: make isLinux throw a RuntimeException
//         RuntimeException thrown = new RuntimeException("simulated failure");
//         envUtilMock.when(EnvUtilForTests::isLinux).thenThrow(thrown);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "The RuntimeException from isLinux should be propagated");
//         assertSame(thrown, ex, "The same exception instance should be propagated");
//     }

//     @Test
//     void whenIsLocalHostNameInListThrowsRuntimeException_thenPropagate() {
//         // given: isLinux returns false, hostname check throws
//         envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
//         RuntimeException thrown = new RuntimeException("hostname resolution failed");
//         envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenThrow(thrown);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "Exception from isLocalHostNameInList should be propagated");
//         assertSame(thrown, ex, "The same exception instance should be propagated");
//     }
}