
package com.newgen.loan.service;

import com.newgen.loan.dao.CoreBankingDAO;
import java.util.List;

public class CoreBankingService {

    private final CoreBankingDAO coreBankingDAO =
            new CoreBankingDAO();

    public List<String[]> getAllRecords() {
        return coreBankingDAO.getAllRecords();
    }
}
