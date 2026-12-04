/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Filters;

/**
 *
 * @author Kael
 */
import java.util.ArrayList;
import java.util.List;
import model.Service;

public class PriceFilter extends ServiceFilter {

    private double minPrice;
    private double maxPrice;

    public PriceFilter(double minPrice, double maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    @Override
    public List<Service> apply(List<Service> services) {

        List<Service> filteredServices = new ArrayList<>();

        for (Service service : services) {

            if (service.getPrice() >= minPrice
                    && service.getPrice() <= maxPrice) {

                filteredServices.add(service);
            }
        }

        return filteredServices;
    }
}
