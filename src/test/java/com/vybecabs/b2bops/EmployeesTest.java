package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class EmployeesTest extends PortalSession {
    @Test(priority=1240, groups="read")
    public void TC_EMPLOYEES_001_options() {
        page.open("employees","Employees");
        page.options("employees-select-sort-employees","");
    }
    @Test(priority=1250, groups="read")
    public void TC_EMPLOYEES_002_search() {
        page.open("employees","Employees");
        page.search("employees-input-search-employees-by-name-code-phone-or-e");
    }
    @Test(priority=1234, groups="read")
    public void TC_EMPLOYEES_visibleControls() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Employees");
    }
    @Test(priority=1235, groups="read")
    public void TC_EMPLOYEES_nextAndPrevious() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("employees-pagination-l151-prev","employees-pagination-l151-next");
    }
}

