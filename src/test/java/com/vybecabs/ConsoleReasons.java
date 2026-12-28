package com.vybecabs;

import java.util.*;
import org.testng.*;

/** Console diagnostics for both individual Eclipse launches and nested TestNG suites. */
public final class ConsoleReasons implements ITestListener, IConfigurationListener {
    private static final String REASON = ConsoleReasons.class.getName() + ".reason";

    @Override public void onTestFailure(ITestResult r) { print("FAILED", r); }
    @Override public void onTestSkipped(ITestResult r) { print("SKIPPED", r); }
    @Override public void onConfigurationFailure(ITestResult r) { print("SETUP/TEARDOWN FAILED", r); }

    private static String clean(String message) {
        String text = message.replaceAll("(?i)(password|otp|token|authorization)\\s*[:=]\\s*\\S+", "$1=[hidden]")
            .replaceAll("\\b\\d{10,}\\b", "[number]").replaceAll("\\s+", " ").strip();
        return text.length() > 450 ? text.substring(0, 450) + "..." : text;
    }

    public static String describe(Throwable error) {
        if (error == null) return "TestNG supplied no exception. Check the setup and dependencies above.";
        String message = Objects.toString(error.getMessage(), "").split("\\R(?:Build info|System info|Driver info|Session ID|Capabilities|Command):", 2)[0];
        String reason = error.getClass().getSimpleName() + " - " + clean(message);
        Throwable cause = error.getCause();
        if (cause != null && cause != error && cause.getMessage() != null && !message.contains(cause.getMessage()))
            reason += " | Caused by " + cause.getClass().getSimpleName() + " - " + clean(cause.getMessage().lines().findFirst().orElse(""));
        return reason;
    }

    private static String reason(ITestResult r) {
        if (r.getStatus() == ITestResult.SKIP) {
            ITestContext context = r.getTestContext();
            // TestNG may omit method dependencies from getSkipCausedBy().
            Set<ITestNGMethod> causes = new LinkedHashSet<>(r.getSkipCausedBy());
            if (causes.isEmpty() && !(r.getThrowable() instanceof SkipException)) {
                List<String> dependencies = Arrays.asList(r.getMethod().getMethodsDependedUpon());
                for (ITestNGMethod method : context.getAllTestMethods()) {
                    if (dependencies.contains(method.getQualifiedName()) ||
                        (method.getRealClass() == r.getMethod().getRealClass() &&
                         dependencies.contains(method.getMethodName()))) causes.add(method);
                }
            }
            for (ITestNGMethod cause : causes) {
                for (IResultMap results : List.of(context.getFailedTests(), context.getSkippedTests(),
                        context.getFailedConfigurations(), context.getSkippedConfigurations())) {
                    for (ITestResult earlier : results.getResults(cause)) {
                        if (earlier == r) continue;
                        String why = (String) earlier.getAttribute(REASON);
                        return "Blocked by " + cause.getMethodName() + " - " +
                            (why == null ? describe(earlier.getThrowable()) : why);
                    }
                }
            }
        }
        return describe(r.getThrowable());
    }

    private static void print(String status, ITestResult r) {
        Class<?> type = r.getTestClass().getRealClass();
        String portal = switch (type.getPackageName().replaceFirst("^com\\.vybecabs\\.", "").split("\\.")[0]) {
            case "b2cops" -> "B2C Ops";
            case "b2bops" -> "B2B Ops";
            case "b2badmin" -> "B2B Admin";
            case "workflow" -> "Company to trip";
            default -> r.getTestContext().getName();
        };
        String why = reason(r);
        r.setAttribute(REASON, why);
        Throwable error = r.getThrowable();
        String where = error == null ? "" : Arrays.stream(error.getStackTrace())
            .filter(f -> f.getClassName().startsWith("com.vybecabs.") && !f.getClassName().contains("AllApplications"))
            .findFirst().map(f -> " | " + f.getFileName() + ":" + f.getLineNumber()).orElse("");
        System.out.printf("[%s] [%s] %s.%s%n  Reason - %s%s%n",
            status, portal, type.getSimpleName(), r.getName(), why, where);
    }

    public static void check(String result, String page, String control, String option, String detail) {
        if (Set.of("FAIL", "BLOCKED", "REVIEW", "UNCONFIRMED").contains(result))
            System.out.printf("[CHECK %s] %s | %s | %s | %s%n", result, page, control, option, clean(detail));
    }
}

