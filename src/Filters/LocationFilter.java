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

public class LocationFilter extends ServiceFilter {

    private String location;

    public LocationFilter(String location) {
        this.location = location;
    }

    @Override
    public List<Service> apply(List<Service> services) {

        List<Service> filteredServices = new ArrayList<>();

        for (Service service : services) {

            if (service.getLocation() != null
                    && service.getLocation().toLowerCase()
                    .contains(location.toLowerCase())) {

                filteredServices.add(service);
            }
        }

        return filteredServices;
    }
}
