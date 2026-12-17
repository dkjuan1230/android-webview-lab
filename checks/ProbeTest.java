import dev.sample.webviewlab.Probe;

public class ProbeTest {
    private static void check(String expected, String actual) {
        if (!actual.startsWith(expected)) throw new AssertionError(actual);
    }
    public static void main(String[] args) {
        check("Check", Probe.diagnose(false, 100, 100, true, true));
        check("Check", Probe.diagnose(true, 0, 100, true, true));
        check("Check", Probe.diagnose(true, 100, 0, false, false));
        check("Waiting for main", Probe.diagnose(true, 100, 100, false, false));
        check("Waiting for visual", Probe.diagnose(true, 100, 100, true, false));
        check("Frame ready", Probe.diagnose(true, 100, 100, true, true));
        System.out.println("6 checks passed");
    }
}
