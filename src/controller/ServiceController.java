package controller;

import DAO.ServiceDAO;
import java.math.BigDecimal;
import java.util.List;
import model.ServiceData;

public class ServiceController {

    private final ServiceDAO dao = new ServiceDAO();

    public List<ServiceData> search(String keyword, BigDecimal min, BigDecimal max) {
        return dao.searchAndFilter(keyword, min, max);
    }

    public int countAll() {
        return dao.getActiveServices().size();
    }

    public List<String> getCategories() {
        return dao.getCategoryNames();
    }
}