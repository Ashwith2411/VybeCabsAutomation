package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class EmployeesTest extends PortalSession {
    @Test(priority=2050, groups="read")
    public void TC_EMPLOYEES_001_show() {
        page.open("employees","Employees");
        page.show("employees-add-button");
        page.showPrefix("employee-reveal-");
    }
    @Test(priority=2060, groups="read")
    public void TC_EMPLOYEES_002_show() {
        page.open("employees","Employees");
        page.show("employees-upload-button");
    }
    @Test(priority=2070, groups="read")
    public void TC_EMPLOYEES_003_options() {
        page.open("employees","Employees");
        page.options("employees-sort-select","");
    }
    @Test(priority=2080, groups="read")
    public void TC_EMPLOYEES_004_search() {
        page.open("employees","Employees");
        page.search("employees-search-input");
    }
    @Test(priority=2044, groups="read")
    public void TC_EMPLOYEES_visibleControls() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Employees");
    }
    @Test(priority=2045, groups="read")
    public void TC_EMPLOYEES_cancelNewEmployee() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("employees-add-button","add-employee-code-input","add-employee-cancel-button","b2badmin-NewEmployee");
    }
    @Test(priority=2046, groups="read")
    public void TC_EMPLOYEES_uploadTemplate() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("employees-upload-button","employee-upload-template-link","employee-upload-modal-close","b2badmin-EmployeeUpload");
    }
    @Test(priority=2047, groups="read")
    public void TC_EMPLOYEES_nextAndPrevious() {
        page.open("employees","Employees");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("employees-pagination-prev","employees-pagination-next");
    }
    @Test(priority=2048, groups="read")
    public void TC_EMPLOYEES_blankFields() {
        page.open("employees","Employees");
        new com.vybecabs.Controls(driver).blankForm("employees-add-button","add-employee-submit-button","add-employee-cancel-button",
            "Enter the employee code","Enter the employee name","Enter a valid email address",
            "Phone Number must be exactly 10 digits","Gender must be Male, Female, or Other");
    }
    @Test(priority=2049, groups="read")
    public void TC_Employees_help() {
        page.open("employees","Employees");
        new com.vybecabs.Controls(driver).expandAndRestore(com.vybecabs.TestIds.exact("how-it-works-toggle"));
    }
}

