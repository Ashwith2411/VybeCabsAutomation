package com.vybecabs.b2cops;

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
            By selector = By.cssSelector("[data-testid='" + test[1] + "']");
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
                        var refresh = d.findElements(By.xpath("//main//button[normalize-space(.)='Refresh']"));
                        if (!refresh.isEmpty() && !refresh.get(0).isEnabled()) return false;
                        List<String> values = statuses();
                        return values.isEmpty() || values.stream().allMatch(v -> matches(v, test[2]));
                    });
                } catch (TimeoutException ignored) {}
                statuses = statuses();
                result = statuses.isEmpty() ? "NO_DATA" :
                    statuses.stream().allMatch(v -> matches(v, test[2])) ? "PASS" : "UNCONFIRMED";
            } catch (RuntimeException e) {
                result = "BLOCKED";
            } finally {
                try { new Select(driver.findElement(selector)).selectByVisibleText(original); }
                catch (RuntimeException ignored) {}
            }
            Files.writeString(output, csv(test[0]) + "," + csv(test[2]) + "," + csv(result) + "," +
                csv(String.join(" | ", new LinkedHashSet<>(statuses))) + System.lineSeparator(),
                StandardOpenOption.APPEND);
            if (result.equals("UNCONFIRMED")) failures++;
        }
        Assert.assertEquals(failures, 0, "Review target/filter-followup.csv");
    }

    private boolean matches(String displayed, String option) {
        String expected = option.replaceAll("\\s*\\([^)]*\\)$", "").strip().toLowerCase(Locale.ROOT);
        String actual = displayed.strip().toLowerCase(Locale.ROOT);
        return actual.equals(expected) || actual.startsWith(expected + "\n") || actual.startsWith(expected + " ");
    }

    private List<String> statuses() {
        List<String> values = new ArrayList<>();
        for (WebElement table : driver.findElements(By.cssSelector("main table"))) {
            var headers = table.findElements(By.cssSelector("thead th"));
            for (int i = 0; i < headers.size(); i++) {
                if (!headers.get(i).getText().strip().equalsIgnoreCase("STATUS")) continue;
                for (WebElement row : table.findElements(By.cssSelector("tbody tr"))) {
                    var cells = row.findElements(By.tagName("td"));
                    if (row.isDisplayed() && cells.size() == headers.size())
                        values.add(cells.get(i).getText());
                }
            }
        }
        return values;
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"").replace("\n", " ") + "\"";
    }
}
