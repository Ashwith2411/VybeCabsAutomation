package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class CompaniesTest extends PortalSession {
    @Test(priority=1030, groups="read")
    public void TC_COMPANIES_001_show() {
        page.open("clients","Client Management");
        page.show("clients-button-create-company");
    }
    @Test(priority=1040, groups="read")
    public void TC_COMPANIES_002_options() {
        page.open("clients","Client Management");
        page.options("clients-select-sort-companies","");
    }
    @Test(priority=1050, groups="read")
    public void TC_COMPANIES_003_search() {
        page.open("clients","Client Management");
        page.search("clients-input-search-companies");
    }
    @Test(priority=1024, groups="read")
    public void TC_COMPANIES_visibleControls() {
        page.open("clients","Client Management");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Companies");
    }
    @Test(priority=1025, groups="read")
    public void TC_COMPANIES_cancelCreation() {
        page.open("clients","Client Management");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("clients-button-create-company","clients-create-company-modal-input-companyname","clients-create-company-modal-button-cancel","b2bops-CreateCompany");
    }
    @Test(priority=1026, groups="read")
    public void TC_COMPANIES_slabBoundaries() {
        page.open("clients","Client Management");
        new CompanyForm(driver).checkSlabs();
    }
    @Test(priority=1027, groups="read")
    public void TC_COMPANIES_nextAndPrevious() {
        page.open("clients","Client Management");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("clients-pagination-l155-prev","clients-pagination-l155-next");
    }
    @Test(priority=1028, groups="read")
    public void TC_COMPANIES_blankFields() {
        page.open("clients","Client Management");
        new com.vybecabs.Controls(driver).blankForm("clients-button-create-company","clients-create-company-modal-button-create-company",
            "clients-create-company-modal-button-cancel","Enter the company name","Enter the industry",
            "Enter the office address","Enter a latitude between -90 and 90","Enter a longitude between -180 and 180",
            "Enter a valid email address","Enter a 10-digit mobile number","Enter a whole number of slabs");
    }
}

