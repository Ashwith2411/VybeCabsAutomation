package com.vybecabs;

import java.util.*;
import org.openqa.selenium.*;

/** The only locator factory. No fallback to DOM position, text, or style. */
public final class TestIds {
    private TestIds() {}
    private static String checked(String id) {
        if (id == null || !id.matches("[a-zA-Z0-9_.:-]+"))
            throw new IllegalArgumentException("Invalid data-testid: " + id);
        return id;
    }
    public static By exact(String id) {
        return By.cssSelector("[data-testid='" + checked(id) + "']");
    }
    public static By prefix(String id) {
        return By.cssSelector("[data-testid^='" + checked(id) + "']");
    }
    public static List<WebElement> tagged(WebDriver driver, String tag) {
        @SuppressWarnings("unchecked")
        var elements=(List<WebElement>)((JavascriptExecutor)driver).executeScript("""
            return Array.from(document.querySelectorAll('[data-testid]'))
                .filter(e => e.localName === arguments[0] && e.getClientRects().length);
            """,tag);
        return elements;
    }
    // Read the rendered page for assertions. Never return or click an element by text.
    public static String text(WebDriver driver) {
        return (String)((JavascriptExecutor)driver).executeScript("return document.body.innerText");
    }
    public static boolean settled(WebDriver driver) {
        String text=text(driver);
        return !text.isBlank() && !text.contains("Loading") && !text.contains("Refreshing");
    }
    // A selected filter can render before its server response replaces the old rows.
    public static void awaitStableResults(WebDriver driver) {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(25))
            .until(new java.util.function.Function<WebDriver, Boolean>() {
                String previous;
                long changed;
                public Boolean apply(WebDriver d) {
                    String current = (String)((JavascriptExecutor)d).executeScript("""
                        return JSON.stringify(Array.from(document.querySelectorAll('[data-testid]'))
                            .filter(e => e.localName === 'tr' && e.getClientRects().length)
                            .map(e => [e.dataset.testid, e.innerText]));
                        """);
                    long now = System.nanoTime();
                    if (!current.equals(previous) || !settled(d)) {
                        changed = now;
                        previous = current;
                        return false;
                    }
                    return now - changed >= 1_500_000_000L;
                }
            });
    }
    public static List<WebElement> rows(WebDriver driver) {
        var rows=tagged(driver,"tr").stream().filter(r -> !cells(r).isEmpty()).toList();
        if (rows.isEmpty() && text(driver).lines().filter(line -> line.contains("\t")).limit(2).count() > 1)
            throw new IllegalStateException("Visible table data without data-testid on result rows at "
                + java.net.URI.create(driver.getCurrentUrl()).getPath());
        return rows;
    }
    @SuppressWarnings("unchecked")
    public static List<String> cells(WebElement row) {
        // Read native table data from an already identified row, without locating any cells.
        return (List<String>)((JavascriptExecutor)((WrapsDriver)row).getWrappedDriver()).executeScript("""
            const cells = Array.from(arguments[0].cells);
            return cells.length > 1 && cells.some(c => c.tagName === 'TD')
                ? cells.map(c => c.innerText.trim()) : [];
            """,row);
    }
    public static List<String> headers(WebDriver driver) {
        return tagged(driver, "th").stream().map(e -> e.getText().strip().toUpperCase(Locale.ROOT)).toList();
    }
    public static List<String> column(WebDriver driver,String header) {
        var names=headers(driver);
        int index=names.indexOf(header);
        if(index<0) throw new IllegalStateException("Missing data-testid on table header: "+header);
        return rows(driver).stream().map(TestIds::cells).filter(c -> c.size()==names.size())
            .map(c -> c.get(index)).toList();
    }
}
