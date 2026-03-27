package test.java;

import main.java.Company;
import main.java.CompanyServiceImpl;
import main.java.ICompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompanyServiceImplTest {

    private ICompanyService companyService;

    @BeforeEach
    void setUp() {
        companyService = new CompanyServiceImpl();
    }

    @Test
    void testGetTopLevelParent_NullChild_ReturnsNull() {
        assertNull(companyService.getTopLevelParent(null));
    }

    @Test
    void testGetTopLevelParent_CompanyWithoutParent_ReturnsSameCompany() {
        Company company = new Company(null, 10);

        Company result = companyService.getTopLevelParent(company);

        assertSame(company, result);
    }

    @Test
    void testGetTopLevelParent_OneLevel_ReturnsParent() {
        Company parent = new Company(null, 100);
        Company child = new Company(parent, 20);

        Company result = companyService.getTopLevelParent(child);

        assertSame(parent, result);
    }

    @Test
    void testGetTopLevelParent_TwoLevels_ReturnsTopParent() {
        Company top = new Company(null, 200);
        Company middle = new Company(top, 50);
        Company child = new Company(middle, 10);

        Company result = companyService.getTopLevelParent(child);

        assertSame(top, result);
    }

    @Test
    void testGetTopLevelParent_ThreeLevels_ReturnsTopParent() {
        Company top = new Company(null, 300);
        Company level2 = new Company(top, 100);
        Company level3 = new Company(level2, 50);
        Company child = new Company(level3, 5);

        Company result = companyService.getTopLevelParent(child);

        assertSame(top, result);
    }

    @Test
    void testGetTopLevelParent_TopParentOfTopParent_IsSameObject() {
        Company top = new Company(null, 1000);

        Company result = companyService.getTopLevelParent(top);

        assertSame(top, result);
    }

    @Test
    void testGetTopLevelParent_DifferentBranches_FirstBranch() {
        Company top = new Company(null, 500);
        Company child1 = new Company(top, 50);
        Company child2 = new Company(top, 60);

        Company result = companyService.getTopLevelParent(child1);

        assertSame(top, result);
    }

    @Test
    void testGetTopLevelParent_DifferentBranches_SecondBranch() {
        Company top = new Company(null, 500);
        Company child1 = new Company(top, 50);
        Company child2 = new Company(top, 60);

        Company result = companyService.getTopLevelParent(child2);

        assertSame(top, result);
    }

    @Test
    void testGetTopLevelParent_LongChain_ReturnsRoot() {
        Company root = new Company(null, 100);
        Company a = new Company(root, 10);
        Company b = new Company(a, 10);
        Company c = new Company(b, 10);
        Company d = new Company(c, 10);
        Company e = new Company(d, 10);

        Company result = companyService.getTopLevelParent(e);

        assertSame(root, result);
    }

    @Test
    void testGetTopLevelParent_ParentWithZeroEmployees_StillReturnsTopParent() {
        Company top = new Company(null, 0);
        Company child = new Company(top, 15);

        Company result = companyService.getTopLevelParent(child);

        assertSame(top, result);
    }

    // -----------------------------------------------
    // Tests for getEmployeeCountForCompanyAndChildren
    // -----------------------------------------------

    @Test
    void testGetEmployeeCount_NullCompany_ReturnsZero() {
        long result = companyService.getEmployeeCountForCompanyAndChildren(null, new ArrayList<>());

        assertEquals(0, result);
    }

    @Test
    void testGetEmployeeCount_SingleCompanyOnly_ReturnsOwnEmployees() {
        Company company = new Company(null, 10);
        List<Company> companies = Collections.singletonList(company);

        long result = companyService.getEmployeeCountForCompanyAndChildren(company, companies);

        assertEquals(10, result);
    }

    @Test
    void testGetEmployeeCount_CompanyWithoutChildren_IgnoreOtherIndependentCompanies() {
        Company company = new Company(null, 10);
        Company another = new Company(null, 30);
        List<Company> companies = Arrays.asList(company, another);

        long result = companyService.getEmployeeCountForCompanyAndChildren(company, companies);

        assertEquals(10, result);
    }

    @Test
    void testGetEmployeeCount_OneChild_ReturnsSum() {
        Company parent = new Company(null, 10);
        Company child = new Company(parent, 5);
        List<Company> companies = Arrays.asList(parent, child);

        long result = companyService.getEmployeeCountForCompanyAndChildren(parent, companies);

        assertEquals(15, result);
    }

    @Test
    void testGetEmployeeCount_TwoChildren_ReturnsSum() {
        Company parent = new Company(null, 10);
        Company child1 = new Company(parent, 5);
        Company child2 = new Company(parent, 7);
        List<Company> companies = Arrays.asList(parent, child1, child2);

        long result = companyService.getEmployeeCountForCompanyAndChildren(parent, companies);

        assertEquals(22, result);
    }

    @Test
    void testGetEmployeeCount_ChildrenAndGrandChild_ReturnsRecursiveSum() {
        Company parent = new Company(null, 10);
        Company child1 = new Company(parent, 5);
        Company child2 = new Company(parent, 7);
        Company grandChild = new Company(child1, 3);
        List<Company> companies = Arrays.asList(parent, child1, child2, grandChild);

        long result = companyService.getEmployeeCountForCompanyAndChildren(parent, companies);

        assertEquals(25, result);
    }

    @Test
    void testGetEmployeeCount_ForChildWithGrandChild_ReturnsOwnBranchOnly() {
        Company parent = new Company(null, 10);
        Company child1 = new Company(parent, 5);
        Company child2 = new Company(parent, 7);
        Company grandChild = new Company(child1, 3);
        List<Company> companies = Arrays.asList(parent, child1, child2, grandChild);

        long result = companyService.getEmployeeCountForCompanyAndChildren(child1, companies);

        assertEquals(8, result);
    }

    @Test
    void testGetEmployeeCount_DeepHierarchy_ReturnsCorrectSum() {
        Company root = new Company(null, 100);
        Company a = new Company(root, 20);
        Company b = new Company(a, 30);
        Company c = new Company(b, 40);

        List<Company> companies = Arrays.asList(root, a, b, c);

        long result = companyService.getEmployeeCountForCompanyAndChildren(root, companies);

        assertEquals(190, result);
    }

    @Test
    void testGetEmployeeCount_ZeroEmployeesInAllCompanies_ReturnsZero() {
        Company parent = new Company(null, 0);
        Company child = new Company(parent, 0);
        Company grandChild = new Company(child, 0);

        List<Company> companies = Arrays.asList(parent, child, grandChild);

        long result = companyService.getEmployeeCountForCompanyAndChildren(parent, companies);

        assertEquals(0, result);
    }

    @Test
    void testGetEmployeeCount_NullCompaniesList_ReturnsOwnEmployees() {
        Company company = new Company(null, 55);

        long result = companyService.getEmployeeCountForCompanyAndChildren(company, null);

        assertEquals(55, result);
    }
}
