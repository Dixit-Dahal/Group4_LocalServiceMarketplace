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

public class RatingFilter extends ServiceFilter {

    private double minRating;

    public RatingFilter(double minRating) {
        this.minRating = minRating;
    }

    @Override
    public List<Service> apply(List<Service> services) {

        List<Service> filteredServices = new ArrayList<>();

        for (Service service : services) {

            if (service.getRating() >= minRating) {
                filteredServices.add(service);
            }
        }

        return filteredServices;
    }
}

