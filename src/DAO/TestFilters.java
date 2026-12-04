/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author Kael
 */
import Filters.PriceFilter;
import Filters.RatingFilter;
import Filters.LocationFilter;
import model.Service;
import java.util.List;

public class TestFilters {

    public static void main(String[] args) {

        ServiceDAO serviceDAO = new ServiceDAO();

        // Retrieve all services
        List<Service> services = serviceDAO.getAllServices();

        // Apply price filter: Rs. 500 to Rs. 2000
        PriceFilter priceFilter =
                new PriceFilter(500, 2000);

        services = priceFilter.apply(services);

        // Apply rating filter: 4.5 or above
        RatingFilter ratingFilter =
                new RatingFilter(4.5);

        services = ratingFilter.apply(services);

        // Apply location filter: Kathmandu
        LocationFilter locationFilter =
                new LocationFilter("Kathmandu");

        services = locationFilter.apply(services);

        // Display filtered results
        System.out.println("===== FILTERED SERVICES =====");

        for (Service service : services) {

            System.out.println("Name: "
                    + service.getServiceName());

            System.out.println("Price: Rs. "
                    + service.getPrice());

            System.out.println("Rating: "
                    + service.getRating());

            System.out.println("Location: "
                    + service.getLocation());

            System.out.println("--------------------------");
        }

        System.out.println("Total results: " + services.size());
    }
}
