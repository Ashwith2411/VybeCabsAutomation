package com.vybecabs.b2cops;

import com.vybecabs.TestIds;

import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FilterFollowupTest extends BrowserSession {
    private static final String[][] CASES = {
        {"/rides", "rides-rides-page-select-01", "Cancelled"},
        {"/ets", "ets-ets-page-select-02", "Cancelling (rider cancelled, still running)"},
        {"/ets", "ets-ets-page-select-02", "Active"}
    };

    @Test(groups = "filter-followup", priority=470)
    public void recheckStatusLabels() throws IOException {
        Path output = Path.of("target", "filter-followup.csv");
        Files.createDirectories(output.getParent());
        Files.writeString(output, "Module,Option,Result,Displayed statuses\n");
        int failures = 0;
        for (String[] test : CASES) {
            ops.visit(test[0]);
            By selector = TestIds.exact(test[1]);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
            WebElement control = wait.until(d -> d.findElement(selector));
            String original = new Select(control).getFirstSelectedOption().getText();
            String result;
            List<String> statuses = List.of();
            try {
                new Select(control).selectByVisibleText(test[2]);
                long earliest = System.nanoTime() + Duration.ofMillis(1000).toNanos();
                try {
                    wait.until(d -> {
                        if (System.nanoTime() < earliest) return false;
                        if (!TestIds.settled(d)) return false;
                        List<String> values = statuses();
                        return values.isEmpty() || values.stream().allMatch(v -> matches(v, test[2]));
                    });
                } catch (TimeoutException ignored) {}
                statuses = statuses();
                result = statuses.isEmpty() ? "NO_DATA" :
                    statuses.stream().allMatch(v -> matches(v, test[2])) ? "PASS" : "UNCONFIRMED";
            } catch (RuntimeException e) {
                result = "BLOCKED";
                com.vybecabs.ConsoleReasons.check(result, test[0], test[1], test[2], com.vybecabs.ConsoleReasons.describe(e));
            } finally {
                try { new Select(driver.findElement(selector)).selectByVisibleText(original); }
                catch (RuntimeException ignored) {}
            }
            Files.writeString(output, csv(test[0]) + "," + csv(test[2]) + "," + csv(result) + "," +
                csv(String.join(" | ", new LinkedHashSet<>(statuses))) + System.lineSeparator(),
                StandardOpenOption.APPEND);
            if (result.equals("UNCONFIRMED")) {
                com.vybecabs.ConsoleReasons.check(result, test[0], test[1], test[2],
                    "Displayed statuses - " + String.join(" | ", new LinkedHashSet<>(statuses)));
                failures++;
            }
        }
        Assert.assertEquals(failures, 0, "Review target/filter-followup.csv");
    }

    private boolean matches(String displayed, String option) {
        String expected = option.replaceAll("\\s*\\([^)]*\\)$", "").strip().toLowerCase(Locale.ROOT);
        String actual = displayed.strip().toLowerCase(Locale.ROOT);
        return actual.equals(expected) || actual.startsWith(expected + "\n") || actual.startsWith(expected + " ");
    }

    private List<String> statuses() {
        return TestIds.column(driver,"STATUS");
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"").replace("\n", " ") + "\"";
    }
}
