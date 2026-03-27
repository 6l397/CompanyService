package main.java;
import java.util.List;

public class CompanyServiceImpl implements ICompanyService {

    @Override
    public Company getTopLevelParent(Company child) {
        if (child == null) {
            return null;
        }

        Company current = child;
        while (current.getParent() != null) {
            current = current.getParent();
        }
        return current;
    }

    @Override
    public long getEmployeeCountForCompanyAndChildren(Company company, List<Company> companies) {
        if (company == null) {
            return 0;
        }
        if (companies == null || companies.isEmpty()) {
            return company.getEmployeeCount();
        }

        long total = company.getEmployeeCount();

        for (Company c : companies) {
            if (c != null && c.getParent() == company) {
                total += getEmployeeCountForCompanyAndChildren(c, companies);
            }
        }

        return total;
    }
}
