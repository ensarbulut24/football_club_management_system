import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("--- Starting JUnit 5 Suite Execution ---");
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
            .selectors(
                selectPackage("application"),
                selectPackage("domain.entity"),
                selectPackage("shared")
            )
            .build();

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        System.out.println("----------------------------------------");
        System.out.println("Result Summary:");
        System.out.println("  Tests Found:     " + summary.getTestsFoundCount());
        System.out.println("  Tests Succeeded: " + summary.getTestsSucceededCount());
        System.out.println("  Tests Failed:    " + summary.getTestsFailedCount());
        System.out.println("----------------------------------------");

        if (summary.getTestsFailedCount() > 0) {
            summary.getFailures().forEach(failure -> {
                System.err.println("FAIL: " + failure.getTestIdentifier().getDisplayName());
                System.err.println("Error: " + failure.getException().getMessage());
                failure.getException().printStackTrace();
            });
            System.exit(1);
        } else {
            System.out.println("ALL TESTS PASSED SUCCESSFULLY!");
            System.exit(0);
        }
    }
}
