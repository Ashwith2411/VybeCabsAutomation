package com.vybecabs;

import java.util.*;
import org.testng.*;
import org.testng.annotations.*;
import org.testng.xml.*;

/** Run this class as a TestNG test or as a Java application. */
@Listeners(AllApplications.Standalone.class)
public class AllApplications {
    // A project launch already includes the individual modules.
    public static class Standalone implements IMethodInterceptor {
        public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
            if (methods.stream().noneMatch(m -> m.getInstance() instanceof AllApplications)) return methods;
            if (methods.stream().allMatch(m -> m.getInstance() instanceof AllApplications)) return methods;
            return new ArrayList<>(methods.stream().filter(m -> !(m.getInstance() instanceof AllApplications)).toList());
        }
    }

    public static void main(String[] args) { try { new AllApplications().runAll(); } catch (SkipException partial) { System.out.println(partial.getMessage()); } }

    private boolean workflowSkipped;

    @Test
    public void runAll() {
        List<String> failures = new ArrayList<>();
        run(failures, "B2C-Ops", "b2cops", "b2cops.core", "b2cops.quickride", "b2cops.ets");
        run(failures, "B2B-Ops", "b2bops");
        run(failures, "B2B-Admin", "b2badmin");
        run(failures, "Company-to-trip", "workflow");
        if (workflowSkipped && failures.isEmpty())
            throw new SkipException("Portal runs finished. Company-to-trip incomplete. See target/portals/Company-to-trip.");
        Assert.assertTrue(failures.isEmpty(), "See target/portals for failures in " + failures);
    }

    private void run(List<String> failures, String name, String... packages) {
        XmlSuite suite = new XmlSuite();
        suite.setName(name);
        suite.setParallel(XmlSuite.ParallelMode.NONE);
        XmlTest test = new XmlTest(suite);
        test.setName(name + " modules");
        test.setXmlPackages(Arrays.stream(packages)
            .map(p -> new XmlPackage("com.vybecabs." + p)).toList());
        TestNG engine = new TestNG();
        engine.setXmlSuites(List.of(suite));
        engine.setOutputDirectory("target/portals/" + name);
        TestListenerAdapter results = new TestListenerAdapter();
        engine.addListener(results);
        try {
            engine.run();
            int passed = results.getPassedTests().size(), skipped = results.getSkippedTests().size();
            if (name.equals("Company-to-trip") && skipped > 0) workflowSkipped=true;
            String summary = name + " passed=" + passed + " skipped=" + skipped
                + " failed=" + results.getFailedTests().size();
            Reporter.log(summary, true);
            if (!results.getConfigurationFailures().isEmpty() || engine.hasFailure() || engine.hasFailureWithinSuccessPercentage()
                || (passed == 0 && !(name.equals("Company-to-trip") && skipped > 0))) failures.add(name);
        } catch (RuntimeException | AssertionError e) {
            failures.add(name + " " + e);
            e.printStackTrace();
        }
    }
}
